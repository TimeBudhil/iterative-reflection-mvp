package iterative_reflection.mvp.feed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** The reflection feed stays locked until Explore unlocks it [R12.6, D40, D52, D54]. */
class FeedLockHttpTest extends FeedTestSupport {

	ResponseSpec swipe(Session s, long career, String direction) {
		return http.post().uri("/api/explore/{id}/swipe", career).headers(s::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("direction", direction)).exchange();
	}

	Map<?, ?> feedBody(Session s) {
		return next(s).expectStatus().isOk().returnResult(Map.class).getResponseBody();
	}

	@Test
	void lockedStudentGetsLockedBodyWithSwipeCountMatchingMe() {
		Session s = signedInStudent();
		List<Long> order = activeOrder();
		swipe(s, order.get(0), "INTERESTED").expectStatus().isNoContent();
		swipe(s, order.get(1), "NOT_FOR_ME").expectStatus().isNoContent();
		Map<?, ?> body = feedBody(s);
		assertThat(body.get("career")).isNull();
		assertThat(body.get("locked")).isEqualTo(true);
		assertThat(body.get("required")).isEqualTo(10);
		assertThat(body.get("swipeCount")).isEqualTo(2);
		http.get().uri("/api/me").headers(s::apply).exchange().expectBody().jsonPath("$.swipeCount").isEqualTo(2);
	}

	@Test
	void lockedStudentNeverGetsAStoredCardSoStartingACareerIs409() {
		Session s = signedInStudent();
		long first = activeOrder().get(0);
		feedBody(s);
		viewPage(s, first, 1).expectStatus().isEqualTo(409);
		http.post().uri("/api/careers/{id}/abandon", first).headers(s::apply).exchange().expectStatus()
				.isEqualTo(409);
	}

	@Test
	void tenSwipesOverHttpTurnTheFeedFromLockedToServingACareer() {
		Session s = signedInStudent();
		List<Long> order = activeOrder();
		for (int i = 0; i < 9; i++) {
			swipe(s, order.get(i), "INTERESTED").expectStatus().isNoContent();
		}
		assertThat(feedBody(s).get("locked")).isEqualTo(true);
		swipe(s, order.get(9), "NOT_FOR_ME").expectStatus().isNoContent();
		Map<?, ?> body = feedBody(s);
		assertThat(body.get("locked")).isEqualTo(false);
		assertThat(body.get("career")).isNotNull();
		assertThat(body.get("exhausted")).isEqualTo(false);
	}

	@Test
	void unlockedStudentsFeedCarriesLockedFalseWithACareer() {
		Session s = signedInStudent();
		unlock(s);
		Map<?, ?> body = feedBody(s);
		assertThat(body.get("locked")).isEqualTo(false);
		assertThat(body.get("career")).isNotNull();
	}

	@Test
	void grandfatheredStudentsAreServedAtZeroSwipes() {
		long first = activeOrder().get(0);
		Session reflected = signedInStudent();
		reflect(reflected, first, 4);
		assertThat(feedBody(reflected).get("locked")).isEqualTo(false);

		Session abandoned = signedInStudent();
		view(abandoned, first, 1);
		http.post().uri("/api/careers/{id}/abandon", first).headers(abandoned::apply).exchange().expectStatus()
				.isNoContent();
		assertThat(feedBody(abandoned).get("locked")).isEqualTo(false);
		assertThat(feedBody(abandoned).get("career")).isNotNull();

		Session stored = signedInStudent();
		serve(stored, first);
		Map<?, ?> body = feedBody(stored);
		assertThat(body.get("locked")).isEqualTo(false);
		assertThat(((Map<?, ?>) body.get("career")).get("id")).isEqualTo((int) first);
	}

}
