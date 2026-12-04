package iterative_reflection.mvp.feed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;
import org.junit.jupiter.api.Test;

/** Undoing the last explore swipe, through HTTP [R12.5, D34, D51, D53]. */
class UndoSwipeHttpTest extends FeedTestSupport {

	@Autowired
	FeedService feed;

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

	ResponseSpec undo(Session s) {
		return http.delete().uri("/api/explore/swipes/last").headers(s::apply).exchange();
	}

	double score(Student st, String tagName) {
		return feed.topAffinities(st.id(), 50).stream().filter(t -> t.tagName().equals(tagName)).findFirst()
				.map(TagAffinity::score).orElse(0.0);
	}

	long deckHead(Session s) {
		Map<?, ?> body = http.get().uri("/api/explore/next").headers(s::apply).exchange().expectStatus().isOk()
				.returnResult(Map.class).getResponseBody();
		return ((Number) ((Map<?, ?>) body.get("card")).get("careerId")).longValue();
	}

	@Test
	void undoRemovesTheNudgeAndBringsTheCardBack() {
		Student st = student();
		long first = activeOrder().get(0);
		swipe(st.session(), first, "INTERESTED").expectStatus().isNoContent();
		assertThat(deckHead(st.session())).isNotEqualTo(first);
		undo(st.session()).expectStatus().isNoContent();
		assertThat(deckHead(st.session())).isEqualTo(first);
		assertThat(jdbc.queryForObject("select count(*) from affinity_contributions where student_id = ?",
				Integer.class, st.id())).isZero();
	}

	@Test
	void secondUndoInARowIs409() {
		Student st = student();
		swipe(st.session(), careerId("Fixture Career Alpha"), "INTERESTED").expectStatus().isNoContent();
		undo(st.session()).expectStatus().isNoContent();
		undo(st.session()).expectStatus().isEqualTo(409);
	}

	@Test
	void undoBeforeAnySwipeIs409() {
		undo(student().session()).expectStatus().isEqualTo(409);
	}

	@Test
	void freshSwipeMakesUndoAvailableAndUndoingAReSwipeLeavesNoSwipeAndNoNudge() {
		Student st = student();
		long alpha = careerId("Fixture Career Alpha");
		long beta = careerId("Fixture Career Beta");
		swipe(st.session(), alpha, "INTERESTED").expectStatus().isNoContent();
		undo(st.session()).expectStatus().isNoContent();
		swipe(st.session(), beta, "INTERESTED").expectStatus().isNoContent();
		swipe(st.session(), beta, "NOT_FOR_ME").expectStatus().isNoContent();
		undo(st.session()).expectStatus().isNoContent();
		assertThat(jdbc.queryForObject("select count(*) from explore_swipes where student_id = ?", Integer.class,
				st.id())).isZero();
		assertThat(score(st, "Fixture health")).isCloseTo(0.0, within(1e-9));
		undo(st.session()).expectStatus().isEqualTo(409);
	}

	@Test
	void counselorAndAdminAre403AndAnonymousIs401() {
		http.delete().uri("/api/explore/swipes/last").headers(csrf()::apply).exchange().expectStatus().isUnauthorized();
		for (String role : List.of("COUNSELOR", "ADMIN")) {
			Session s = signIn(createUser(uniqueEmail(), "correct horse battery", role, false),
					"correct horse battery");
			undo(s).expectStatus().isForbidden();
		}
	}

}
