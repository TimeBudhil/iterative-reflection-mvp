package iterative_reflection.mvp.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doThrow;

import iterative_reflection.mvp.HttpIntegrationTest;
import iterative_reflection.mvp.counselor.CounselorService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/** The purge job [R41.4, R41.5, R21.4, N9.5, D94, D117, D122]: called directly, with a movable clock for purgeAt. */
class StudentPurgeHttpTest extends HttpIntegrationTest {

	private static final String PASSWORD = "correct horse battery";

	@TestConfiguration
	static class ClockConfig {

		@Bean
		@Primary
		MovableClock purgeClock() {
			return new MovableClock();
		}

	}

	static class MovableClock extends Clock {

		private volatile Instant now = Instant.parse("2031-01-01T12:00:00Z");

		void set(String instant) {
			now = Instant.parse(instant);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}

	}

	@Autowired
	MovableClock clock;

	@Autowired
	StudentPurgeJob job;

	@MockitoSpyBean
	CounselorService counselors;

	record Counselor(long id, String code, Session session) {
	}

	record Student(long id, String email, Session session) {
	}

	@BeforeEach
	@AfterEach
	void reset() {
		clock.set("2031-01-01T12:00:00Z");
		doCallRealMethod().when(counselors).deleteStudentData(anyLong());
	}

	private Counselor counselor() {
		String email = createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		return new Counselor(id, counselors.createProfile(id).joinCode(), signIn(email, PASSWORD));
	}

	private Student student() {
		String email = createUser(uniqueEmail(), PASSWORD, "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		return new Student(id, email, signIn(email, PASSWORD));
	}

	private Session admin() {
		return signIn(createUser(uniqueEmail(), PASSWORD, "ADMIN", false), PASSWORD);
	}

	private List<Long> activeCareers() {
		return jdbc.queryForList("select id from careers where active = true order by default_order, id limit 6",
				Long.class);
	}

	/** A student with a row in every table the purge must clear, linked to the counselor, who has viewed them. */
	private Student fullStudent(Counselor c) {
		Student s = student();
		List<Long> careers = activeCareers();
		reflect(s.session(), careers.get(0), 7);
		reflect(s.session(), careers.get(3), 7);
		reflect(s.session(), careers.get(4), 7);
		http.put().uri("/api/careers/{id}/reflection", careers.get(0)).headers(s.session()::apply)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("answers", answers(9), "verdict", "MAYBE")).exchange().expectStatus().isOk();
		http.post().uri("/api/explore/{id}/swipe", careers.get(1)).headers(s.session()::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("direction", "INTERESTED")).exchange()
				.expectStatus().isNoContent();
		view(s.session(), careers.get(2), 1);
		http.post().uri("/api/careers/{id}/abandon", careers.get(2)).headers(s.session()::apply).exchange()
				.expectStatus().isNoContent();
		long tag = jdbc.queryForObject("select id from tags order by id limit 1", Long.class);
		http.post().uri("/api/intake").headers(s.session()::apply).contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("answers", Map.of("interests", Map.of("tagIds", List.of(tag)), "goals",
						Map.of("text", "build things"))))
				.exchange().expectStatus().isCreated();
		counselors.link(s.id(), c.code());
		http.get().uri("/api/counselor/students/{id}", s.id()).headers(c.session()::apply).exchange()
				.expectStatus().isOk();
		assertThat(rowCount(s.id())).as("fixture has rows everywhere").isGreaterThanOrEqualTo(14);
		return s;
	}

	/** Rows owned by the student across every owning table, counted independently of the API. */
	private int rowCount(long id) {
		String[] byStudent = { "reflections", "page_progress", "affinity_contributions", "explore_swipes",
				"explore_state", "abandons", "intake_responses", "counselor_links", "feed_state" };
		int n = 0;
		for (String t : byStudent) {
			n += jdbc.queryForObject("select count(*) from " + t + " where student_id = ?", Integer.class, id);
		}
		n += jdbc.queryForObject("""
				select count(*) from reflection_versions v join reflections r on r.id = v.reflection_id
				where r.student_id = ?""", Integer.class, id);
		n += jdbc.queryForObject("""
				select count(*) from reflection_answers a join reflection_versions v on v.id = a.reflection_version_id
				join reflections r on r.id = v.reflection_id where r.student_id = ?""", Integer.class, id);
		n += jdbc.queryForObject("select count(*) from users where id = ?", Integer.class, id);
		return n;
	}

	private void deactivate(Session admin, long id) {
		http.post().uri("/api/admin/students/{id}/deactivate", id).headers(admin::apply).exchange().expectStatus()
				.isOk();
	}

	private int auditRows(long studentId) {
		return jdbc.queryForObject("select count(*) from audit_log where student_id = ?", Integer.class, studentId);
	}

	@Test
	void pastPurgeAtEveryOwnedRowIsGoneAndAuditRowsShowThePlaceholder() {
		Counselor c = counselor();
		Student s = fullStudent(c);
		deactivate(admin(), s.id());
		assertThat(auditRows(s.id())).isPositive();

		clock.set("2031-02-01T12:00:00Z");
		assertThat(job.run()).isGreaterThanOrEqualTo(1);

		assertThat(rowCount(s.id())).isZero();
		assertThat(auditRows(s.id())).isZero();
		assertThat(jdbc.queryForObject(
				"select count(*) from audit_log where counselor_id = ? and student_id is null and outcome = 'ALLOWED'",
				Integer.class, c.id())).isEqualTo(1);
		http.get().uri("/api/admin/audit?studentId=" + s.id()).headers(admin()::apply).exchange().expectStatus()
				.isOk().expectBody().jsonPath("$.page.totalElements").isEqualTo(0);
	}

	@Test
	void aStudentBeforePurgeAtAndAnActiveStudentAreUntouched() {
		Counselor c = counselor();
		Student pending = fullStudent(c);
		Student active = fullStudent(c);
		deactivate(admin(), pending.id());
		int pendingRows = rowCount(pending.id());
		int activeRows = rowCount(active.id());

		clock.set("2031-01-30T12:00:00Z");
		job.run();

		assertThat(rowCount(pending.id())).isEqualTo(pendingRows);
		assertThat(rowCount(active.id())).isEqualTo(activeRows);
		assertThat(auditRows(active.id())).isPositive();
	}

	@Test
	void aSecondRunPurgesNothingExtraAndAFailureMidStudentLeavesThemWholeUntilTheNextRun() {
		Counselor c = counselor();
		Student s = fullStudent(c);
		deactivate(admin(), s.id());
		int before = rowCount(s.id());
		clock.set("2031-02-01T12:00:00Z");

		doThrow(new IllegalStateException("boom")).when(counselors).deleteStudentData(s.id());
		job.run();
		assertThat(rowCount(s.id())).as("whole after a failure mid-student").isEqualTo(before);
		assertThat(auditRows(s.id())).isPositive();
		assertThat(purgedActivityFor(s.id())).isZero();

		doCallRealMethod().when(counselors).deleteStudentData(anyLong());
		assertThat(job.run()).isGreaterThanOrEqualTo(1);
		assertThat(rowCount(s.id())).isZero();
		assertThat(job.run()).as("second run").isZero();
		assertThat(purgedActivityFor(s.id())).isEqualTo(1);
	}

	@Test
	void studentPurgedRowIsAttributedToTheSystemAndCarriesOnlyTheStudentId() {
		Student s = fullStudent(counselor());
		deactivate(admin(), s.id());
		clock.set("2031-02-01T12:00:00Z");
		job.run();

		Session a = admin();
		http.get().uri("/api/admin/activity?size=200").headers(a::apply).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.content[?(@.action=='STUDENT_PURGED' && @.detail.studentId=='" + s.id()
						+ "')]").isNotEmpty();
		List<String> details = jdbc.queryForList(
				"select detail from admin_activity where action = 'STUDENT_PURGED' and admin_id is null", String.class);
		assertThat(details).contains("{\"studentId\":\"" + s.id() + "\"}");
		assertThat(details).noneMatch(d -> d.contains(s.email()));
	}

	private int purgedActivityFor(long id) {
		return jdbc.queryForObject("select count(*) from admin_activity where action = 'STUDENT_PURGED' and detail like ?",
				Integer.class, "%\"" + id + "\"%");
	}

}
