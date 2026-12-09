package iterative_reflection.mvp.counselor;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** R40.2: consent preview by join code; misses count toward the link rate limit. */
// the client address comes from X-Forwarded-For here, so each anonymous test can use its own address
@org.springframework.test.context.TestPropertySource(properties = "server.forward-headers-strategy=native")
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
	void counselorsAreRefused() {
		Counselor c = newCounselor();
		http.get().uri("/api/counselors/preview?code=X").headers(c.session()::apply).exchange().expectStatus()
				.isForbidden();
	}

	private ResponseSpec anonymousPreview(String clientIp, String code) {
		return http.get().uri("/api/counselors/preview?code={c}", code).headers(h -> h.set("X-Forwarded-For", clientIp))
				.exchange();
	}

	/** R19.2: at signup there is no session yet, so the preview is open to anonymous callers. */
	@Test
	void anonymousValidCodeReturnsTheCounselorsNameOnly() {
		Counselor c = newCounselor();
		anonymousPreview("192.0.2.1", c.code()).expectStatus().isOk().expectBody()
				.jsonPath("$.displayName").isEqualTo("Test User").jsonPath("$.length()").isEqualTo(1);
	}

	@Test
	void anonymousUnknownOrDeactivatedCodeIs404() {
		Counselor c = newCounselor();
		anonymousPreview("192.0.2.2", "ZZZZZZZZ").expectStatus().isNotFound();
		jdbc.update("update users set active = false where id = ?", c.id());
		anonymousPreview("192.0.2.2", c.code()).expectStatus().isNotFound();
	}

	@Test
	void anonymousMissesCountPerClientIpUntil429() {
		for (int i = 0; i < 10; i++) {
			anonymousPreview("192.0.2.3", "ZZZZZZZ" + i).expectStatus().isNotFound();
		}
		anonymousPreview("192.0.2.3", "ZZZZZZZZ").expectStatus().isEqualTo(429);
		anonymousPreview("192.0.2.3", newCounselor().code()).expectStatus().isEqualTo(429);
		anonymousPreview("192.0.2.4", "ZZZZZZZZ").expectStatus().isNotFound();
	}

	@Test
	void anonymousMissesDoNotBlockASignedInStudent() {
		for (int i = 0; i < 10; i++) {
			anonymousPreview("192.0.2.5", "ZZZZZZZ" + i).expectStatus().isNotFound();
		}
		Counselor c = newCounselor();
		preview(newStudent(), c.code()).expectStatus().isOk();
	}

}
