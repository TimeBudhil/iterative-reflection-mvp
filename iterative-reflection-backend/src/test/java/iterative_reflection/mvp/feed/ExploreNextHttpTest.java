package iterative_reflection.mvp.feed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** The next explore card through HTTP [R12.2, D54]. A fixed random seed shows the deck never makes a random pick. */
@TestPropertySource(properties = { "platform.random.seed=7", "feed.exploration-every=2" })
class ExploreNextHttpTest extends FeedTestSupport {

	ResponseSpec exploreNext(Session s) {
		return http.get().uri("/api/explore/next").headers(s::apply).exchange();
	}

	Map<?, ?> card(Session s) {
		Map<?, ?> body = exploreNext(s).expectStatus().isOk().returnResult(Map.class).getResponseBody();
		return (Map<?, ?>) body.get("card");
	}

	Long cardId(Session s) {
		Map<?, ?> c = card(s);
		return c == null ? null : ((Number) c.get("careerId")).longValue();
	}

	@Test
	void freshStudentGetsFirstCareerInCatalogOrderWithCardShape() {
		Session s = signedInStudent();
		long first = activeOrder().get(0);
		exploreNext(s).expectStatus().isOk().expectBody()
				.jsonPath("$.exhausted").isEqualTo(false)
				.jsonPath("$.card.careerId").isEqualTo((int) first)
				.jsonPath("$.card.title").isNotEmpty()
				.jsonPath("$.card.tags").isArray()
				.jsonPath("$.card.estimatedMinutes").isNotEmpty()
				.jsonPath("$.card.hook").isNotEmpty()
				.jsonPath("$.card.blocks").isArray();
	}

	@Test
	void blocksUseTheExperiencesBlockShapeAndOrder() {
		long first = activeOrder().get(0);
		List<Map<String, Object>> expected = jdbc.queryForList(
				"select block_type, url, label from explore_card_blocks where career_id = ? order by block_order", first);
		assertThat(expected).isNotEmpty();
		Map<?, ?> c = card(signedInStudent());
		List<?> blocks = (List<?>) c.get("blocks");
		assertThat(blocks).hasSameSizeAs(expected);
		for (int i = 0; i < blocks.size(); i++) {
			Map<?, ?> b = (Map<?, ?>) blocks.get(i);
			assertThat(b.get("type")).isEqualTo(expected.get(i).get("BLOCK_TYPE"));
			assertThat(b.get("url")).isEqualTo(expected.get(i).get("URL"));
			if (expected.get(i).get("LABEL") == null) {
				assertThat(b.containsKey("label")).isFalse();
			}
			else {
				assertThat(b.get("label")).isEqualTo(expected.get(i).get("LABEL"));
			}
		}
	}

	/** Gives the last seeded career the tag Alpha has, so reflecting on Alpha makes it the top-affinity career. */
	private long tagLastCareerLikeAlpha() {
		List<Long> order = activeOrder();
		long last = order.get(order.size() - 3);
		jdbc.update("insert into career_tags (career_id, tag_id) select ?, id from tags where name = 'Fixture technology'",
				last);
		return last;
	}

	private void untag(long career) {
		jdbc.update("delete from career_tags where career_id = ? and tag_id in (select id from tags where name = 'Fixture technology')",
				career);
	}

	@Test
	void topAffinityCareerComesFirstAndTiesGoToCatalogOrder() {
		long last = tagLastCareerLikeAlpha();
		try {
			Session s = signedInStudent();
			long first = activeOrder().get(0);
			assertThat(cardId(s)).isEqualTo(first);
			reflect(s, careerId("Fixture Career Alpha"), 10);
			assertThat(cardId(s)).isEqualTo(last);
		}
		finally {
			untag(last);
		}
	}

	@Test
	void noPickIsRandomEvenAcrossTheFeedsExplorationInterval() {
		long last = tagLastCareerLikeAlpha();
		try {
			Session s = signedInStudent();
			reflect(s, careerId("Fixture Career Alpha"), 10);
			// feed.exploration-every=2: the feed's own next slot is a random one; the deck must still follow affinity
			for (int i = 0; i < 30; i++) {
				assertThat(cardId(s)).isEqualTo(last);
			}
		}
		finally {
			untag(last);
		}
	}

	@Test
	void reflectedAndAbandonedCareersNeverAppearAndDeckEndsExhausted() {
		Session s = signedInStudent();
		List<Long> order = activeOrder();
		long reflected = order.get(0);
		long abandoned = order.get(1);
		reflect(s, reflected, 5);
		view(s, abandoned, 1);
		http.post().uri("/api/careers/{id}/abandon", abandoned).headers(s::apply).exchange().expectStatus()
				.isNoContent();
		assertThat(cardId(s)).isNotIn(reflected, abandoned);
		// drain the deck by reflecting each remaining career
		Long id;
		int guard = 0;
		while ((id = cardId(s)) != null) {
			assertThat(id).isNotIn(reflected, abandoned);
			reflect(s, id, 5);
			assertThat(++guard).isLessThan(order.size());
		}
		exploreNext(s).expectStatus().isOk().expectBody()
				.jsonPath("$.card").isEmpty()
				.jsonPath("$.exhausted").isEqualTo(true);
	}

	@Test
	void inProgressFeedCardIsNotExcluded() {
		Session s = unlockedStudent();
		long served = nextId(s);
		assertThat(cardId(s)).isEqualTo(served);
	}

	@Test
	void anonymousIs401AndCounselorAndAdminAre403() {
		http.get().uri("/api/explore/next").exchange().expectStatus().isUnauthorized();
		for (String role : List.of("COUNSELOR", "ADMIN")) {
			Session s = signIn(createUser(uniqueEmail(), "correct horse battery", role, false), "correct horse battery");
			exploreNext(s).expectStatus().isForbidden();
		}
	}

}
