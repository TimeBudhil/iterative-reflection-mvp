package iterative_reflection.mvp.feed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

/** The swipe nudge follows {@code affinity.swipe-nudge} [R12.3, D2, D33]. */
@TestPropertySource(properties = "affinity.swipe-nudge=0.25")
class SwipeNudgePropertyHttpTest extends FeedTestSupport {

	@Autowired
	FeedService feed;

	@Test
	void overriddenNudgeChangesTheSwipeDelta() {
		String email = createUser(uniqueEmail(), "correct horse battery", "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email.toLowerCase());
		Session s = signIn(email, "correct horse battery");
		http.post().uri("/api/explore/{id}/swipe", careerId("Fixture Career Beta")).headers(s::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("direction", "NOT_FOR_ME")).exchange()
				.expectStatus().isNoContent();
		assertThat(feed.topAffinities(id, 5)).singleElement().extracting(TagAffinity::score)
				.satisfies(v -> assertThat((double) v).isCloseTo(-0.25, within(1e-9)));
	}

}
