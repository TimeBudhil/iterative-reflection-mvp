package iterative_reflection.mvp.feed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** {@code swipeCount} and {@code exploreUnlocked} on {@code GET /api/me}, through HTTP [R12.6, D40, D51, D52, D54]. */
class UnlockStateOnMeHttpTest extends FeedTestSupport {

	ResponseSpec swipe(Session s, long career, String direction) {
		return http.post().uri("/api/explore/{id}/swipe", career).headers(s::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("direction", direction)).exchange();
	}

	ResponseSpec undo(Session s) {
		return http.delete().uri("/api/explore/swipes/last").headers(s::apply).exchange();
	}

	void me(Session s, int swipeCount, boolean unlocked) {
		http.get().uri("/api/me").headers(s::apply).exchange().expectStatus().isOk().expectBody()
				.jsonPath("$.swipeCount").isEqualTo(swipeCount).jsonPath("$.exploreUnlocked").isEqualTo(unlocked);
	}

	@Test
	void swipeCountRisesPerNewCareerNotPerReSwipeAndFallsOnUndo() {
		Session s = signedInStudent();
		List<Long> order = activeOrder();
		me(s, 0, false);
		swipe(s, order.get(0), "INTERESTED").expectStatus().isNoContent();
		me(s, 1, false);
		swipe(s, order.get(1), "NOT_FOR_ME").expectStatus().isNoContent();
		me(s, 2, false);
		swipe(s, order.get(1), "INTERESTED").expectStatus().isNoContent();
		me(s, 2, false);
		undo(s).expectStatus().isNoContent();
		me(s, 1, false);
	}

	@Test
	void tenthSwipedCareerUnlocksAndUndoKeepsIt() {
		Session s = signedInStudent();
		List<Long> order = activeOrder();
		for (int i = 0; i < 9; i++) {
			swipe(s, order.get(i), "INTERESTED").expectStatus().isNoContent();
		}
		me(s, 9, false);
		swipe(s, order.get(9), "NOT_FOR_ME").expectStatus().isNoContent();
		me(s, 10, true);
		undo(s).expectStatus().isNoContent();
		me(s, 9, true);
	}

	@Test
	void reflectionAbandonOrStoredFeedCardCountAsUnlockedAtZeroSwipes() {
		long first = activeOrder().get(0);
		Session reflected = signedInStudent();
		reflect(reflected, first, 4);
		me(reflected, 0, true);

		Session abandoned = signedInStudent();
		view(abandoned, first, 1);
		http.post().uri("/api/careers/{id}/abandon", first).headers(abandoned::apply).exchange().expectStatus()
				.isNoContent();
		me(abandoned, 0, true);

		Session stored = signedInStudent();
		me(stored, 0, false);
		serve(stored, first);
		me(stored, 0, true);
	}

	@Test
	void counselorAndAdminGetZeroAndFalse() {
		for (String role : List.of("COUNSELOR", "ADMIN")) {
			Session s = signIn(createUser(uniqueEmail(), "correct horse battery", role, false),
					"correct horse battery");
			me(s, 0, false);
		}
		assertThat(activeOrder()).isNotEmpty();
	}

}
