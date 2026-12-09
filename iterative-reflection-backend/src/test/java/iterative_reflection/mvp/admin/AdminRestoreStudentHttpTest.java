package iterative_reflection.mvp.admin;

import static org.assertj.core.api.Assertions.assertThat;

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
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** POST /api/admin/students/{id}/restore [R41.3, R41.5, R21.4, D94, D86]. */
class AdminRestoreStudentHttpTest extends HttpIntegrationTest {

	private static final String PASSWORD = "correct horse battery";

	@TestConfiguration
	static class ClockConfig {

		@Bean
		@Primary
		MovableClock restoreClock() {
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

	@Autowired
	CounselorService counselors;

	record Student(long id, String email, Session session) {
	}

	@BeforeEach
	@AfterEach
	void reset() {
		clock.set("2031-01-01T12:00:00Z");
		jdbc.update("delete from admin_activity");
	}

	private Session admin() {
		return signIn(createUser(uniqueEmail(), PASSWORD, "ADMIN", false), PASSWORD);
	}

	private Student student() {
		String email = createUser(uniqueEmail(), PASSWORD, "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		return new Student(id, email, signIn(email, PASSWORD));
	}

	private ResponseSpec deactivate(Session admin, long id) {
		return http.post().uri("/api/admin/students/{id}/deactivate", id).headers(admin::apply).exchange();
	}

	private ResponseSpec restore(Session admin, long id) {
		return http.post().uri("/api/admin/students/{id}/restore", id).headers(admin::apply).exchange();
	}

	/** A student with reflections, a counselor link and an intake. */
	private Student fullStudent() {
		Student s = student();
		List<Long> careers = jdbc.queryForList(
				"select id from careers where active = true order by default_order, id limit 4", Long.class);
		reflect(s.session(), careers.get(0), 7);
		reflect(s.session(), careers.get(1), 6);
		reflect(s.session(), careers.get(2), 5);
		long tag = jdbc.queryForObject("select id from tags order by id limit 1", Long.class);
		http.post().uri("/api/intake").headers(s.session()::apply).contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("answers", Map.of("interests", Map.of("tagIds", List.of(tag)), "goals",
						Map.of("text", "build things"))))
				.exchange().expectStatus().isCreated();
		String cEmail = createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false);
		long cId = jdbc.queryForObject("select id from users where email = ?", Long.class, cEmail);
		counselors.link(s.id(), counselors.createProfile(cId).joinCode());
		return s;
	}

	private int ownedRows(long id) {
		int n = 0;
		for (String t : new String[] { "reflections", "intake_responses", "counselor_links" }) {
			n += jdbc.queryForObject("select count(*) from " + t + " where student_id = ?", Integer.class, id);
		}
		n += jdbc.queryForObject("""
				select count(*) from reflection_answers a join reflection_versions v on v.id = a.reflection_version_id
				join reflections r on r.id = v.reflection_id where r.student_id = ?""", Integer.class, id);
		return n;
	}

	@Test
	void restoreBeforePurgeAtBringsTheStudentBackActiveWithEveryRowIntactAndTheyCanSignIn() {
		Student s = fullStudent();
		int rows = ownedRows(s.id());
		assertThat(rows).isGreaterThanOrEqualTo(4);
		Session a = admin();
		deactivate(a, s.id()).expectStatus().isOk();
		signin(s.email(), PASSWORD, null).expectStatus().isUnauthorized();

		restore(a, s.id()).expectStatus().isOk().expectBody()
				.jsonPath("$.id").isEqualTo((int) s.id())
				.jsonPath("$.status").isEqualTo("ACTIVE")
				.jsonPath("$.purgeAt").doesNotExist();

		Session back = signIn(s.email(), PASSWORD);
		http.get().uri("/api/me").headers(back::apply).exchange().expectStatus().isOk();
		long firstCareer = jdbc.queryForObject("select career_id from reflections where student_id = ? order by id limit 1",
				Long.class, s.id());
		http.get().uri("/api/careers/{id}/reflection/versions", firstCareer).headers(back::apply).exchange()
				.expectStatus().isOk();
		assertThat(ownedRows(s.id())).isEqualTo(rows);
		assertThat(jdbc.queryForObject("select purge_at from users where id = ?", java.sql.Timestamp.class, s.id()))
				.isNull();

		clock.set("2031-03-01T12:00:00Z");
		job.run();
		assertThat(ownedRows(s.id())).as("a restored student is never purged").isEqualTo(rows);
	}

	@Test
	void restoreAfterThePurgeIs404WithTheAlreadyDeletedMessage() {
		Student s = fullStudent();
		Session a = admin();
		deactivate(a, s.id()).expectStatus().isOk();
		clock.set("2031-02-01T12:00:00Z");
		job.run();

		restore(admin(), s.id()).expectStatus().isNotFound().expectBody().jsonPath("$.detail")
				.isEqualTo("This student has already been deleted.");
	}

	@Test
	void logsStudentRestoredWithTheStudentIdOnly() {
		Student s = student();
		Session a = admin();
		deactivate(a, s.id()).expectStatus().isOk();
		restore(a, s.id()).expectStatus().isOk();
		restore(a, s.id()).expectStatus().isOk();

		http.get().uri("/api/admin/activity").headers(a::apply).exchange().expectStatus().isOk().expectBody()
				.jsonPath("$.page.totalElements").isEqualTo(2)
				.jsonPath("$.content[0].action").isEqualTo("STUDENT_RESTORED")
				.jsonPath("$.content[0].detail.studentId").isEqualTo(String.valueOf(s.id()))
				.jsonPath("$.content[0].detail.length()").isEqualTo(1);
		List<String> details = jdbc.queryForList("select detail from admin_activity where action = 'STUDENT_RESTORED'",
				String.class);
		assertThat(details).singleElement().satisfies(d -> assertThat(d).doesNotContain(s.email())
				.doesNotContain("Test User"));
	}

	@Test
	void nonAdminIs403() {
		Student s = student();
		http.post().uri("/api/admin/students/{id}/restore", s.id()).headers(s.session()::apply).exchange()
				.expectStatus().isForbidden();
	}

}
