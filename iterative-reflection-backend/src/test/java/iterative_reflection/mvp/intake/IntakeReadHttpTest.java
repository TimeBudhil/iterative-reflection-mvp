package iterative_reflection.mvp.intake;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** [R7.5, R7.3, R7.4, D18, D26] */
class IntakeReadHttpTest extends IntakeTestSupport {

	ResponseSpec read(Session s) {
		return http.get().uri("/api/intake").headers(s::apply).exchange();
	}

	String body(Session s) {
		return read(s).expectStatus().isOk().returnResult(String.class).getResponseBody();
	}

	@Test
	void studentWithNoIntakeGets404() {
		Student st = student();
		read(st.session()).expectStatus().isNotFound();
	}

	@Test
	void dismissWithoutSubmitStillReads404() {
		Student st = student();
		reflectThree(st.session());
		dismiss(st.session()).expectStatus().isNoContent();
		read(st.session()).expectStatus().isNotFound();
	}

	@Test
	void readReturnsSubmittedThenEditedAnswers() {
		Student st = student();
		reflectThree(st.session());
		post(st.session(), Map.of("answers", Map.of("interests", Map.of("tagIds", List.of(tagId("Fixture health"))),
				"goals", Map.of("text", "first goal")))).expectStatus().isCreated();
		assertThat(body(st.session())).contains("first goal");
		put(st.session(), Map.of("answers", Map.of("interests", Map.of("tagIds", List.of(tagId("Fixture health"))),
				"goals", Map.of("text", "edited goal")))).expectStatus().isOk();
		assertThat(body(st.session())).contains("edited goal").doesNotContain("first goal");
	}

	@Test
	void signedOutGets401() {
		http.get().uri("/api/intake").exchange().expectStatus().isUnauthorized();
	}

	@Test
	void counselorAndAdminAreRefused() {
		for (String role : List.of("COUNSELOR", "ADMIN")) {
			String email = createUser(uniqueEmail(), "correct horse battery", role, false);
			Session s = signIn(email, "correct horse battery");
			read(s).expectStatus().isForbidden();
		}
	}

}
