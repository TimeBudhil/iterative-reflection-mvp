package iterative_reflection.mvp.feed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import iterative_reflection.mvp.feed.internal.domain.CareerSwiped;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** Swiping an explore card nudges affinity, through HTTP [R12.3, R12.4, D33, D34, D53]. */
@Import(SwipeHttpTest.FailAfterSwipe.class)
class SwipeHttpTest extends FeedTestSupport {

	@Autowired
	FeedService feed;

	@Autowired
	FailAfterSwipe failure;

	@AfterEach
	void reset() {
		failure.fail.set(false);
	}

	/** Runs inside the swipe's transaction after the nudge is written, so failing here proves the rollback. */
	static class FailAfterSwipe {

		final AtomicBoolean fail = new AtomicBoolean();

		@EventListener
		void on(CareerSwiped event) {
			if (fail.get()) {
				throw new IllegalStateException("boom");
			}
		}

	}

	record Student(Session session, long id) {
	}

	Student student() {
		String email = createUser(uniqueEmail(), "correct horse battery", "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email.toLowerCase());
		return new Student(signIn(email, "correct horse battery"), id);
	}

	ResponseSpec swipe(Session s, long career, String direction) {
		return http.post().uri("/api/explore/{id}/swipe", career).headers(s::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("direction", direction)).exchange();
	}

	double score(Student st, String tagName) {
		return feed.topAffinities(st.id(), 50).stream().filter(t -> t.tagName().equals(tagName)).findFirst()
				.map(TagAffinity::score).orElse(0.0);
	}

	@Test
	void interestedMovesEachTagUpAndNotForMeMovesItDown() {
		Student st = student();
		swipe(st.session(), careerId("Fixture Career Alpha"), "INTERESTED").expectStatus().isNoContent();
		swipe(st.session(), careerId("Fixture Career Beta"), "NOT_FOR_ME").expectStatus().isNoContent();
		assertThat(score(st, "Fixture technology")).isCloseTo(0.1, within(1e-9));
		assertThat(score(st, "Fixture hands-on")).isCloseTo(0.1, within(1e-9));
		assertThat(score(st, "Fixture health")).isCloseTo(-0.1, within(1e-9));
	}

	@Test
	void reSwipeReplacesTheEarlierNudgeAndSameDirectionTwiceCountsOnce() {
		Student st = student();
		long beta = careerId("Fixture Career Beta");
		swipe(st.session(), beta, "INTERESTED").expectStatus().isNoContent();
		swipe(st.session(), beta, "NOT_FOR_ME").expectStatus().isNoContent();
		assertThat(score(st, "Fixture health")).isCloseTo(-0.1, within(1e-9));
		long alpha = careerId("Fixture Career Alpha");
		swipe(st.session(), alpha, "INTERESTED").expectStatus().isNoContent();
		swipe(st.session(), alpha, "INTERESTED").expectStatus().isNoContent();
		assertThat(score(st, "Fixture technology")).isCloseTo(0.1, within(1e-9));
	}

	@Test
	void swipedCareerLeavesTheDeckButTheFeedStillServesItAsUnseen() {
		Student st = student();
		long first = activeOrder().get(0);
		swipe(st.session(), first, "NOT_FOR_ME").expectStatus().isNoContent();
		Map<?, ?> body = http.get().uri("/api/explore/next").headers(st.session()::apply).exchange().expectStatus()
				.isOk().returnResult(Map.class).getResponseBody();
		assertThat(((Number) ((Map<?, ?>) body.get("card")).get("careerId")).longValue()).isNotEqualTo(first);
		// every career swiped: the feed (cold start, catalog order) still serves the first one
		for (long id : activeOrder()) {
			swipe(st.session(), id, "NOT_FOR_ME").expectStatus().isNoContent();
		}
		http.get().uri("/api/explore/next").headers(st.session()::apply).exchange().expectBody()
				.jsonPath("$.exhausted").isEqualTo(true);
		assertThat(nextId(st.session())).isNotNull();
	}

	@Test
	void unknownOrRetiredCareerIs404() {
		Student st = student();
		swipe(st.session(), 987654321L, "INTERESTED").expectStatus().isNotFound();
		long beta = careerId("Fixture Career Beta");
		jdbc.update("update careers set active = false where id = ?", beta);
		try {
			swipe(st.session(), beta, "INTERESTED").expectStatus().isNotFound();
		}
		finally {
			jdbc.update("update careers set active = true where id = ?", beta);
		}
	}

	@Test
	void reflectedOrAbandonedCareerIs409AndLeavesNoNudge() {
		Student st = student();
		long alpha = careerId("Fixture Career Alpha");
		long beta = careerId("Fixture Career Beta");
		reflect(st.session(), alpha, 5);
		view(st.session(), beta, 1);
		http.post().uri("/api/careers/{id}/abandon", beta).headers(st.session()::apply).exchange().expectStatus()
				.isNoContent();
		swipe(st.session(), alpha, "INTERESTED").expectStatus().isEqualTo(409);
		swipe(st.session(), beta, "INTERESTED").expectStatus().isEqualTo(409);
		assertThat(jdbc.queryForObject("select count(*) from affinity_contributions where student_id = ? and source_type = 'SWIPE'",
				Integer.class, st.id())).isZero();
	}

	@Test
	void missingOrUnknownDirectionIs400() {
		Student st = student();
		long alpha = careerId("Fixture Career Alpha");
		swipe(st.session(), alpha, "MAYBE").expectStatus().isBadRequest();
		http.post().uri("/api/explore/{id}/swipe", alpha).headers(st.session()::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of()).exchange().expectStatus().isBadRequest();
		http.post().uri("/api/explore/{id}/swipe", alpha).headers(st.session()::apply)
				.contentType(MediaType.APPLICATION_JSON).body("{\"direction\":null}").exchange().expectStatus()
				.isBadRequest();
		assertThat(jdbc.queryForObject("select count(*) from explore_swipes where student_id = ?", Integer.class,
				st.id())).isZero();
	}

	@Test
	void forcedFailureLeavesNeitherSwipeNorNudge() {
		Student st = student();
		long alpha = careerId("Fixture Career Alpha");
		failure.fail.set(true);
		swipe(st.session(), alpha, "INTERESTED").expectStatus().is5xxServerError();
		assertThat(jdbc.queryForObject("select count(*) from explore_swipes where student_id = ?", Integer.class,
				st.id())).isZero();
		assertThat(jdbc.queryForObject("select count(*) from affinity_contributions where student_id = ?",
				Integer.class, st.id())).isZero();
		assertThat(jdbc.queryForObject("select count(*) from explore_state where student_id = ?", Integer.class,
				st.id())).isZero();
		failure.fail.set(false);
		swipe(st.session(), alpha, "INTERESTED").expectStatus().isNoContent();
		assertThat(score(st, "Fixture technology")).isCloseTo(0.1, within(1e-9));
	}

	@Test
	void forcedFailureOnTheSwipeThatWouldUnlockLeavesUnlockedAtUnsetAndNoSwipe() {
		Student st = student();
		List<Long> order = activeOrder();
		for (int i = 0; i < 9; i++) {
			swipe(st.session(), order.get(i), "INTERESTED").expectStatus().isNoContent();
		}
		failure.fail.set(true);
		swipe(st.session(), order.get(9), "INTERESTED").expectStatus().is5xxServerError();
		assertThat(jdbc.queryForObject("select count(*) from explore_state where student_id = ? and unlocked_at is not null",
				Integer.class, st.id())).isZero();
		assertThat(jdbc.queryForObject("select count(*) from explore_swipes where student_id = ?", Integer.class,
				st.id())).isEqualTo(9);
		assertThat(jdbc.queryForObject("select count(*) from affinity_contributions where student_id = ? and source_type = 'SWIPE' and source_id = ?",
				Integer.class, st.id(), order.get(9))).isZero();
		failure.fail.set(false);
		swipe(st.session(), order.get(9), "INTERESTED").expectStatus().isNoContent();
		assertThat(jdbc.queryForObject("select count(*) from explore_state where student_id = ? and unlocked_at is not null",
				Integer.class, st.id())).isEqualTo(1);
	}

	@Test
	void counselorAndAdminAre403AndAnonymousIs401() {
		long alpha = careerId("Fixture Career Alpha");
		http.post().uri("/api/explore/{id}/swipe", alpha).headers(csrf()::apply).contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("direction", "INTERESTED")).exchange().expectStatus().isUnauthorized();
		for (String role : List.of("COUNSELOR", "ADMIN")) {
			Session s = signIn(createUser(uniqueEmail(), "correct horse battery", role, false),
					"correct horse battery");
			swipe(s, alpha, "INTERESTED").expectStatus().isForbidden();
		}
	}

}
