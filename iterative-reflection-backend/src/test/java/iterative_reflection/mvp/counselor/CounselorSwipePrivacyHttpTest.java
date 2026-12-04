package iterative_reflection.mvp.counselor;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** A linked counselor never sees a student's explore swipes [R12.7, D42]. */
class CounselorSwipePrivacyHttpTest extends CounselorDashboardTestSupport {

	@Test
	void listAndDetailCarryNoSwipeDataAfterTheStudentSwipes() {
		Counselor c = newCounselor();
		Student s = linkedStudent(c);
		String listBefore = body(list(c, ""));
		for (int i = 0; i < 10; i++) {
			http.post().uri("/api/explore/{id}/swipe", career(i)).headers(s.session()::apply)
					.contentType(MediaType.APPLICATION_JSON)
					.body(Map.of("direction", i % 2 == 0 ? "INTERESTED" : "NOT_FOR_ME")).exchange().expectStatus()
					.isNoContent();
		}
		http.get().uri("/api/me").headers(s.session()::apply).exchange().expectBody()
				.jsonPath("$.swipeCount").isEqualTo(10);

		for (String json : new String[] { body(list(c, "")), body(detail(c, s.id())) }) {
			assertThat(json).doesNotContainIgnoringCase("swipe").doesNotContain("INTERESTED")
					.doesNotContain("NOT_FOR_ME").doesNotContainIgnoringCase("explore").doesNotContain("direction");
		}
		assertThat(body(list(c, ""))).isEqualTo(listBefore);
	}

	private String body(org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec r) {
		return new String(r.expectStatus().isOk().expectBody().returnResult().getResponseBody());
	}

}
