package iterative_reflection.mvp.intake;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** [R7.5, R7.3, R7.4, D18, D26] */
class IntakeReadHttpTest extends IntakeTestSupport {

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
		long health = tagId("Fixture health");
		post(st.session(), answers(health, "first goal")).expectStatus().isCreated();
		assertThat(intakeJson(st.session())).contains("first goal");
		put(st.session(), answers(health, "edited goal")).expectStatus().isOk();
		assertThat(intakeJson(st.session())).contains("edited goal").doesNotContain("first goal");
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
