package iterative_reflection.mvp.counselor;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** R40.2: consent preview by join code; misses count toward the link rate limit. */
class CounselorPreviewHttpTest extends CounselorDashboardTestSupport {

	private ResponseSpec preview(Student s, String code) {
		return http.get().uri("/api/counselors/preview?code={c}", code).headers(s.session()::apply).exchange();
	}

	@Test
	void validCodeReturnsTheCounselorsNameAndLinksNothing() {
		Counselor c = newCounselor();
		Student s = newStudent();
		preview(s, " " + c.code().toLowerCase() + " ").expectStatus().isOk().expectBody()
				.jsonPath("$.displayName").isEqualTo("Test User");
		http.get().uri("/api/students/me/counselors").headers(s.session()::apply).exchange().expectBody()
				.jsonPath("$.content.length()").isEqualTo(0);
	}

	@Test
	void unknownOrDeactivatedCodeIs404() {
		Counselor c = newCounselor();
		Student s = newStudent();
		preview(s, "ZZZZZZZZ").expectStatus().isNotFound();
		jdbc.update("update users set active = false where id = ?", c.id());
		preview(s, c.code()).expectStatus().isNotFound();
	}

	@Test
	void missesCountTowardTheLinkRateLimitUntil429() {
		Student s = newStudent();
		for (int i = 0; i < 10; i++) {
			preview(s, "ZZZZZZZ" + i).expectStatus().isNotFound();
		}
		preview(s, "ZZZZZZZZ").expectStatus().isEqualTo(429);
		preview(s, newCounselor().code()).expectStatus().isEqualTo(429);
		http.post().uri("/api/students/me/counselors").headers(s.session()::apply)
				.contentType(org.springframework.http.MediaType.APPLICATION_JSON)
				.body(java.util.Map.of("code", newCounselor().code())).exchange().expectStatus().isEqualTo(429);
		preview(newStudent(), "ZZZZZZZZ").expectStatus().isNotFound();
	}

	@Test
	void counselorsAndAnonymousAreRefused() {
		Counselor c = newCounselor();
		http.get().uri("/api/counselors/preview?code=X").headers(c.session()::apply).exchange().expectStatus()
				.isForbidden();
		http.get().uri("/api/counselors/preview?code=X").exchange().expectStatus().isUnauthorized();
	}

}
