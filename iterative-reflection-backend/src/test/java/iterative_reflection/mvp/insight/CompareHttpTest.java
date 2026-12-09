package iterative_reflection.mvp.insight;

import iterative_reflection.mvp.HttpIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** {@code GET /api/students/me/compare?careerIds=} [R38.1, D105]. */
class CompareHttpTest extends HttpIntegrationTest {

	ResponseSpec compare(Session s, String query) {
		return http.get().uri("/api/students/me/compare" + query).headers(s::apply).exchange();
	}

	@Test
	void twoAndThreeCareersComeBackInRequestOrderWithEveryField() {
		Session s = unlockedStudent();
		long alpha = careerId("Fixture Career Alpha");
		long beta = careerId("Fixture Career Beta");
		reflect(s, alpha, 4, "YES");
		reflect(s, beta, 8, "MAYBE");

		compare(s, "?careerIds=" + beta + "," + alpha).expectStatus().isOk().expectBody()
				.jsonPath("$.careers.length()").isEqualTo(2)
				.jsonPath("$.careers[0].careerId").isEqualTo(beta)
				.jsonPath("$.careers[0].title").isEqualTo("Fixture Career Beta")
				.jsonPath("$.careers[0].summary").isNotEmpty()
				.jsonPath("$.careers[0].estimatedMinutes").isNumber()
				.jsonPath("$.careers[0].tags").isArray()
				.jsonPath("$.careers[0].verdict").isEqualTo("MAYBE")
				.jsonPath("$.careers[0].answers.length()").isEqualTo(5)
				.jsonPath("$.careers[0].answers[0].key").isEqualTo("interest")
				.jsonPath("$.careers[0].answers[0].score").isEqualTo(8)
				.jsonPath("$.careers[0].answers[0].prompt").isNotEmpty()
				.jsonPath("$.careers[1].careerId").isEqualTo(alpha)
				.jsonPath("$.careers[1].verdict").isEqualTo("YES")
				.jsonPath("$.careers[1].answers[0].score").isEqualTo(4);

		long gamma = careerIdOtherThan(alpha, beta);
		reflect(s, gamma, 6);
		compare(s, "?careerIds=" + alpha + "&careerIds=" + beta + "&careerIds=" + gamma).expectStatus().isOk()
				.expectBody().jsonPath("$.careers.length()").isEqualTo(3)
				.jsonPath("$.careers[2].careerId").isEqualTo(gamma);
	}

	@Test
	void aRetiredReflectedCareerIsStillCompared() {
		Session s = unlockedStudent();
		long alpha = careerId("Fixture Career Alpha");
		long beta = careerId("Fixture Career Beta");
		reflect(s, alpha, 4);
		reflect(s, beta, 8);
		jdbc.update("update careers set active = false where id = ?", beta);
		try {
			compare(s, "?careerIds=" + alpha + "," + beta).expectStatus().isOk().expectBody()
					.jsonPath("$.careers[1].careerId").isEqualTo(beta);
		}
		finally {
			jdbc.update("update careers set active = true where id = ?", beta);
		}
	}

	@Test
	void badCountsAndNonNumericIdsAre400BeforeAny409() {
		Session s = unlockedStudent();
		long alpha = careerId("Fixture Career Alpha");
		long beta = careerId("Fixture Career Beta");
		long unreflected = 999_999L;
		reflect(s, alpha, 4);
		reflect(s, beta, 8);

		compare(s, "?careerIds=" + alpha).expectStatus().isBadRequest();
		compare(s, "?careerIds=" + alpha + "," + alpha).expectStatus().isBadRequest();
		compare(s, "").expectStatus().isBadRequest();
		compare(s, "?careerIds=").expectStatus().isBadRequest();
		compare(s, "?careerIds=" + alpha + ",x").expectStatus().isBadRequest();
		compare(s, "?careerIds=" + alpha + "," + beta + "," + alpha + "," + unreflected + ",7")
				.expectStatus().isBadRequest();
		compare(s, "?careerIds=1,2,3,4").expectStatus().isBadRequest();
		// non-numeric wins over an unreflected id
		compare(s, "?careerIds=" + unreflected + ",abc").expectStatus().isBadRequest();
	}

	@Test
	void unreflectedOrAnotherStudentsCareerIs409() {
		Session s = unlockedStudent();
		long alpha = careerId("Fixture Career Alpha");
		long beta = careerId("Fixture Career Beta");
		reflect(s, alpha, 4);
		compare(s, "?careerIds=" + alpha + "," + beta).expectStatus().isEqualTo(409);

		Session other = unlockedStudent();
		reflect(other, beta, 5);
		compare(s, "?careerIds=" + alpha + "," + beta).expectStatus().isEqualTo(409);
	}

	@Test
	void counselorIs403AndAnonymousIs401() {
		Session counselor = signIn(createUser(uniqueEmail(), "correct horse battery", "COUNSELOR", false),
				"correct horse battery");
		compare(counselor, "?careerIds=1,2").expectStatus().isForbidden();
		http.get().uri("/api/students/me/compare?careerIds=1,2").exchange().expectStatus().isUnauthorized();
	}

	private long careerIdOtherThan(long a, long b) {
		return jdbc.queryForObject("select min(id) from careers where active = true and id not in (?, ?)", Long.class,
				a, b);
	}

}
