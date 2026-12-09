package iterative_reflection.mvp.admin;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import iterative_reflection.mvp.counselor.CounselorService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** POST /api/admin/students/{id}/deactivate [R41.2, R41.5, D94, D86]. */
@TestPropertySource(properties = "pilot.metrics.cache-ttl=PT0S")
class AdminDeactivateStudentHttpTest extends HttpIntegrationTest {

	private static final String PASSWORD = "correct horse battery";

	@Autowired
	private CounselorService counselors;

	@BeforeEach
	@AfterEach
	void clean() {
		jdbc.update("delete from admin_activity");
	}

	private record Student(long id, String email, Session session) {
	}

	private record Counselor(String code, Session session) {
	}

	private Session admin() {
		return signIn(createUser(uniqueEmail(), PASSWORD, "ADMIN", false), PASSWORD);
	}

	private Student student() {
		String email = createUser(uniqueEmail(), PASSWORD, "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		return new Student(id, email, signIn(email, PASSWORD));
	}

	private Counselor counselor() {
		String email = createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		return new Counselor(counselors.createProfile(id).joinCode(), signIn(email, PASSWORD));
	}

	private ResponseSpec deactivate(Session admin, long studentId) {
		return http.post().uri("/api/admin/students/{id}/deactivate", studentId).headers(admin::apply).exchange();
	}

	@Test
	void setsStatusAndPurgeAtThirtyDaysOutEndsSessionsAndSignInGivesTheGeneric401() {
		Student s = student();
		Instant before = Instant.now();
		Instant after;
		deactivate(admin(), s.id()).expectStatus().isOk().expectBody()
				.jsonPath("$.id").isEqualTo((int) s.id())
				.jsonPath("$.status").isEqualTo("PENDING_DELETION")
				.jsonPath("$.purgeAt").isNotEmpty();
		after = Instant.now();

		Session a = admin();
		String purgeAt = http.get().uri("/api/admin/students?q=" + s.email()).headers(a::apply).exchange()
				.expectStatus().isOk().expectBody(Map.class).returnResult().getResponseBody().toString();
		assertThat(purgeAt).contains("PENDING_DELETION");
		Instant stored = jdbc.queryForObject("select purge_at from users where id = ?", java.sql.Timestamp.class,
				s.id()).toInstant();
		assertThat(stored).isBetween(before.plus(Duration.ofDays(30)).minusSeconds(5),
				after.plus(Duration.ofDays(30)).plusSeconds(5));

		http.get().uri("/api/me").headers(s.session()::apply).exchange().expectStatus().isUnauthorized();
		ResponseSpec denied = signin(s.email(), PASSWORD, null);
		denied.expectStatus().isUnauthorized();
		ResponseSpec wrong = signin(s.email(), "not the password at all", null);
		wrong.expectStatus().isUnauthorized();
		assertThat(new String(denied.returnResult().getResponseBodyContent()))
				.isEqualTo(new String(wrong.returnResult().getResponseBodyContent()));
	}

	@Test
	void studentDropsOutOfTheLinkedCounselorListDetailIs403AndPilotMetricsStopCountingThem() {
		Counselor c = counselor();
		Student kept = student();
		Student gone = student();
		counselors.link(kept.id(), c.code());
		counselors.link(gone.id(), c.code());
		String today = Instant.now().toString().substring(0, 10);
		Session a = admin();
		long before = metricsTotal(a, today);

		http.get().uri("/api/counselor/students").headers(c.session()::apply).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.content.length()").isEqualTo(2);
		deactivate(a, gone.id()).expectStatus().isOk();

		http.get().uri("/api/counselor/students").headers(c.session()::apply).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.content.length()").isEqualTo(1)
				.jsonPath("$.content[0].studentId").isEqualTo((int) kept.id())
				.jsonPath("$.page.totalElements").isEqualTo(1);
		http.get().uri("/api/counselor/students/{id}", gone.id()).headers(c.session()::apply).exchange()
				.expectStatus().isForbidden();
		http.get().uri("/api/counselor/students/{id}", kept.id()).headers(c.session()::apply).exchange()
				.expectStatus().isOk();
		assertThat(metricsTotal(a, today)).isEqualTo(before - 1);
	}

	private long metricsTotal(Session a, String day) {
		return ((Number) http.get().uri("/api/admin/pilot-metrics?from=" + day + "&to=" + day).headers(a::apply)
				.exchange().expectStatus().isOk().expectBody(Map.class).returnResult().getResponseBody()
				.get("totalStudents")).longValue();
	}

	@Test
	void logsStudentDeactivatedWithTheStudentIdAndNoNameOrEmail() {
		Student s = student();
		Session a = admin();
		deactivate(a, s.id()).expectStatus().isOk();
		deactivate(a, s.id()).expectStatus().isOk();

		http.get().uri("/api/admin/activity").headers(a::apply).exchange().expectStatus().isOk().expectBody()
				.jsonPath("$.page.totalElements").isEqualTo(1)
				.jsonPath("$.content[0].action").isEqualTo("STUDENT_DEACTIVATED")
				.jsonPath("$.content[0].detail.studentId").isEqualTo(String.valueOf(s.id()))
				.jsonPath("$.content[0].detail.length()").isEqualTo(1);
		List<String> details = jdbc.queryForList("select detail from admin_activity", String.class);
		assertThat(details).singleElement().satisfies(d -> assertThat(d).doesNotContain(s.email())
				.doesNotContain("Test User"));
	}

	@Test
	void unknownOrNonStudentIs404AndNonAdminIs403() {
		Session a = admin();
		deactivate(a, 987654321L).expectStatus().isNotFound();
		long counselorId = jdbc.queryForObject("select id from users where email = ?", Long.class,
				createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false));
		deactivate(a, counselorId).expectStatus().isNotFound();
		Student s = student();
		http.post().uri("/api/admin/students/{id}/deactivate", s.id()).headers(s.session()::apply).exchange()
				.expectStatus().isForbidden();
		http.post().uri("/api/admin/students/{id}/deactivate", s.id()).headers(counselor().session()::apply)
				.exchange().expectStatus().isForbidden();
	}

}
