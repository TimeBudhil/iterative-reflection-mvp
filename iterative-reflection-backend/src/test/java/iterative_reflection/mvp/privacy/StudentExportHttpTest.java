package iterative_reflection.mvp.privacy;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import iterative_reflection.mvp.counselor.CounselorService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** R40.3, N8.9: a student downloads their own data, and only their own, as one JSON attachment. */
class StudentExportHttpTest extends HttpIntegrationTest {

	@Autowired
	CounselorService counselors;

	record Seeded(Session session, long id, String email, long reflected, long swiped, long abandoned,
			long tagId) {
	}

	/** A student with one reflection (edited once), one swipe, one abandon, an intake and a counselor link. */
	Seeded seededStudent() {
		String email = createUser(uniqueEmail(), "correct horse battery", "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		Session s = signIn(email, "correct horse battery");
		unlock(s);
		List<Long> careers = jdbc.queryForList(
				"select id from careers where active = true order by default_order, id limit 5", Long.class);
		long reflected = careers.get(0);
		reflect(s, reflected, 7);
		reflect(s, careers.get(1), 6);
		reflect(s, careers.get(2), 5);
		http.put().uri("/api/careers/{id}/reflection", reflected).headers(s::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("answers", answers(9), "verdict", "MAYBE"))
				.exchange().expectStatus().isOk();
		long swiped = careers.get(3);
		http.post().uri("/api/explore/{id}/swipe", swiped).headers(s::apply).contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("direction", "INTERESTED")).exchange().expectStatus().isNoContent();
		long abandoned = careers.get(4);
		view(s, abandoned, 1);
		http.post().uri("/api/careers/{id}/abandon", abandoned).headers(s::apply).exchange().expectStatus()
				.isNoContent();
		long tagId = jdbc.queryForObject("select id from tags order by id limit 1", Long.class);
		http.post().uri("/api/intake").headers(s::apply).contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("answers", Map.of("interests", Map.of("tagIds", List.of(tagId)), "goals",
						Map.of("text", "goal of " + email))))
				.exchange().expectStatus().is2xxSuccessful();
		String cEmail = createUser(uniqueEmail(), "correct horse battery", "COUNSELOR", false);
		long cId = jdbc.queryForObject("select id from users where email = ?", Long.class, cEmail);
		counselors.link(id, counselors.createProfile(cId).joinCode());
		return new Seeded(s, id, email, reflected, swiped, abandoned, tagId);
	}

	ResponseSpec export(Session s) {
		return http.get().uri("/api/students/me/export").headers(s::apply).exchange();
	}

	@Test
	void holdsEverySectionAsAnAttachmentWithoutThePasswordHash() {
		Seeded a = seededStudent();
		ResponseSpec r = export(a.session());
		r.expectStatus().isOk();
		assertThat(r.returnResult().getResponseHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
				.startsWith("attachment");
		String hash = jdbc.queryForObject("select password_hash from users where id = ?", String.class, a.id());

		String body = export(a.session()).returnResult(String.class).getResponseBody();
		assertThat(body).doesNotContain(hash).doesNotContainIgnoringCase("password");

		export(a.session()).expectBody()
				.jsonPath("$.profile.email").isEqualTo(a.email())
				.jsonPath("$.profile.id").isEqualTo(a.id())
				.jsonPath("$.counselorLinks.length()").isEqualTo(1)
				.jsonPath("$.counselorLinks[0].counselorName").isEqualTo("Test User")
				.jsonPath("$.reflections.length()").isEqualTo(3)
				.jsonPath("$.reflections[?(@.careerId==%d)].verdict".formatted(a.reflected())).isEqualTo("MAYBE")
				.jsonPath("$.reflections[?(@.careerId==%d)].versions.length()".formatted(a.reflected())).isEqualTo(2)
				.jsonPath("$.reflections[?(@.careerId==%d)].versions[0].versionNumber".formatted(a.reflected())).isEqualTo(1)
				.jsonPath("$.reflections[?(@.careerId==%d)].versions[0].verdict".formatted(a.reflected())).isEqualTo("YES")
				.jsonPath("$.reflections[?(@.careerId==%d)].versions[1].answers.length()".formatted(a.reflected())).isEqualTo(5)
				.jsonPath("$.intake.answers.length()").isEqualTo(2)
				.jsonPath("$.swipes.length()").isEqualTo(1)
				.jsonPath("$.swipes[0].careerId").isEqualTo(a.swiped())
				.jsonPath("$.swipes[0].direction").isEqualTo("INTERESTED")
				.jsonPath("$.abandons.length()").isEqualTo(1)
				.jsonPath("$.abandons[0].careerId").isEqualTo(a.abandoned())
				.jsonPath("$.abandons[0].lastViewedPage").isEqualTo(1)
				.jsonPath("$.pageProgress.length()").isEqualTo(4);
	}

	@Test
	void aStudentWithNothingGetsEmptySections() {
		Session s = signedInStudent();
		export(s).expectStatus().isOk().expectBody()
				.jsonPath("$.reflections.length()").isEqualTo(0)
				.jsonPath("$.swipes.length()").isEqualTo(0)
				.jsonPath("$.abandons.length()").isEqualTo(0)
				.jsonPath("$.pageProgress.length()").isEqualTo(0)
				.jsonPath("$.counselorLinks.length()").isEqualTo(0)
				.jsonPath("$.intake").isEmpty();
	}

	@Test
	void twoStudentsExportsHoldNothingOfTheOther() {
		Seeded a = seededStudent();
		Seeded b = seededStudent();
		String bodyA = export(a.session()).returnResult(String.class).getResponseBody();
		String bodyB = export(b.session()).returnResult(String.class).getResponseBody();

		assertThat(bodyA).contains(a.email()).doesNotContain(b.email()).doesNotContain("goal of " + b.email())
				.doesNotContain(hashOf(b)).doesNotContain(hashOf(a));
		assertThat(bodyB).contains(b.email()).doesNotContain(a.email()).doesNotContain("goal of " + a.email())
				.doesNotContain(hashOf(a)).doesNotContain(hashOf(b));
		export(a.session()).expectBody().jsonPath("$.profile.id").isEqualTo(a.id());
		export(b.session()).expectBody().jsonPath("$.profile.id").isEqualTo(b.id());
		// the other student's reflection, swipe and abandon rows never leak in: only own counts
		export(a.session()).expectBody().jsonPath("$.reflections.length()").isEqualTo(3)
				.jsonPath("$.swipes.length()").isEqualTo(1).jsonPath("$.abandons.length()").isEqualTo(1);
	}

	private String hashOf(Seeded s) {
		return jdbc.queryForObject("select password_hash from users where id = ?", String.class, s.id());
	}

	@Test
	void counselorsAndAnonymousAreRefused() {
		String email = createUser(uniqueEmail(), "correct horse battery", "COUNSELOR", false);
		Session c = signIn(email, "correct horse battery");
		export(c).expectStatus().isForbidden();
		http.get().uri("/api/students/me/export").exchange().expectStatus().isUnauthorized();
	}

}
