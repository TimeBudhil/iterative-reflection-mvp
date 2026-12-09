package iterative_reflection.mvp.privacy;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import iterative_reflection.mvp.counselor.AuditEntry;
import iterative_reflection.mvp.counselor.CounselorService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** R40.4, N8.9, R26.9, D99, D100: a linked active counselor downloads a student's export, without swipes. */
class CounselorExportHttpTest extends HttpIntegrationTest {

	static final String PASSWORD = "correct horse battery";

	@Autowired
	CounselorService counselors;

	record Counselor(long id, String code, Session session) {
	}

	record Student(long id, String email, Session session) {
	}

	Counselor newCounselor() {
		String email = createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		return new Counselor(id, counselors.createProfile(id).joinCode(), signIn(email, PASSWORD));
	}

	/** A student with three reflections, a swipe and an intake goal naming their email. */
	Student newStudent() {
		String email = createUser(uniqueEmail(), PASSWORD, "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		Session s = signIn(email, PASSWORD);
		unlock(s);
		List<Long> careers = jdbc.queryForList(
				"select id from careers where active = true order by default_order, id limit 5", Long.class);
		reflect(s, careers.get(0), 7);
		reflect(s, careers.get(1), 6);
		reflect(s, careers.get(2), 5);
		http.post().uri("/api/explore/{id}/swipe", careers.get(3)).headers(s::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("direction", "INTERESTED")).exchange()
				.expectStatus().isNoContent();
		long tagId = jdbc.queryForObject("select id from tags order by id limit 1", Long.class);
		http.post().uri("/api/intake").headers(s::apply).contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("answers", Map.of("interests", Map.of("tagIds", List.of(tagId)), "goals",
						Map.of("text", "goal of " + email))))
				.exchange().expectStatus().is2xxSuccessful();
		return new Student(id, email, s);
	}

	ResponseSpec export(Session s, long studentId) {
		return http.get().uri("/api/counselor/students/{id}/export", studentId).headers(s::apply).exchange();
	}

	List<AuditEntry> audit(long studentId) {
		return counselors.auditLog(studentId, PageRequest.of(0, 100)).getContent();
	}

	@Test
	void linkedActiveCounselorGetsTheExportWithoutSwipesAndAnAuditRowIsWritten() {
		Counselor c = newCounselor();
		Student s = newStudent();
		counselors.link(s.id(), c.code());

		ResponseSpec r = export(c.session(), s.id());
		r.expectStatus().isOk();
		assertThat(r.returnResult().getResponseHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
				.startsWith("attachment");
		String body = export(c.session(), s.id()).returnResult(String.class).getResponseBody();
		assertThat(body).doesNotContainIgnoringCase("swipe").doesNotContain("INTERESTED")
				.doesNotContainIgnoringCase("password");
		export(c.session(), s.id()).expectBody().jsonPath("$.profile.email").isEqualTo(s.email())
				.jsonPath("$.reflections.length()").isEqualTo(3).jsonPath("$.intake.answers.length()").isEqualTo(2)
				.jsonPath("$.counselorLinks.length()").isEqualTo(1);

		assertThat(audit(s.id())).hasSize(3).allSatisfy(e -> {
			assertThat(e.outcome()).isEqualTo("ALLOWED");
			assertThat(e.counselorId()).isEqualTo(c.id());
		});
	}

	@Test
	void unlinkedCounselorIs403WithADeniedAuditRow() {
		Counselor stranger = newCounselor();
		Student s = newStudent();
		export(stranger.session(), s.id()).expectStatus().isForbidden();
		assertThat(audit(s.id())).singleElement().satisfies(e -> {
			assertThat(e.outcome()).isEqualTo("DENIED");
			assertThat(e.counselorId()).isEqualTo(stranger.id());
		});
	}

	@Test
	void deactivatedCounselorIs403() {
		Counselor c = newCounselor();
		Student s = newStudent();
		counselors.link(s.id(), c.code());
		jdbc.update("update users set active = false where id = ?", c.id());
		export(c.session(), s.id()).expectStatus().isForbidden();
	}

	@Test
	void adminIs403AndStudentsAndAnonymousAreRefused() {
		Student s = newStudent();
		String email = createUser(uniqueEmail(), PASSWORD, "ADMIN", false);
		export(signIn(email, PASSWORD), s.id()).expectStatus().isForbidden();
		export(s.session(), s.id()).expectStatus().isForbidden();
		http.get().uri("/api/counselor/students/{id}/export", s.id()).exchange().expectStatus().isUnauthorized();
	}

	@Test
	void theExportOfOneStudentHoldsNothingOfAnother() {
		Counselor c = newCounselor();
		Student a = newStudent();
		Student b = newStudent();
		counselors.link(a.id(), c.code());
		counselors.link(b.id(), c.code());
		String bodyA = export(c.session(), a.id()).returnResult(String.class).getResponseBody();
		assertThat(bodyA).contains(a.email()).doesNotContain(b.email()).doesNotContain("goal of " + b.email());
		export(c.session(), a.id()).expectBody().jsonPath("$.profile.id").isEqualTo(a.id())
				.jsonPath("$.reflections.length()").isEqualTo(3);
		String bodyB = export(c.session(), b.id()).returnResult(String.class).getResponseBody();
		assertThat(bodyB).contains(b.email()).doesNotContain(a.email()).doesNotContain("goal of " + a.email());
	}

}
