package iterative_reflection.mvp.admin;

import iterative_reflection.mvp.HttpIntegrationTest;
import org.junit.jupiter.api.Test;

class AdminStudentListHttpTest extends HttpIntegrationTest {

	private static final String PASSWORD = "correct horse battery";

	private Session admin() {
		return signIn(createUser(uniqueEmail(), PASSWORD, "ADMIN", false), PASSWORD);
	}

	private String student(String displayName) {
		String email = createUser(uniqueEmail(), PASSWORD, "STUDENT", false);
		jdbc.update("update users set display_name = ? where email = ?", displayName, email);
		return email;
	}

	@Test
	void listsNameEmailSignupDateStatusAndPurgeAtForOnlyStudents() {
		String email = student("Zelda Quillfeather");
		http.get().uri("/api/admin/students?q=quillfeather").headers(admin()::apply).exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.content.length()").isEqualTo(1)
				.jsonPath("$.content[0].displayName").isEqualTo("Zelda Quillfeather")
				.jsonPath("$.content[0].email").isEqualTo(email)
				.jsonPath("$.content[0].createdAt").isNotEmpty()
				.jsonPath("$.content[0].status").isEqualTo("ACTIVE")
				.jsonPath("$.content[0].purgeAt").value(v -> org.assertj.core.api.Assertions.assertThat(v).isNull())
				.jsonPath("$.page.totalElements").isEqualTo(1);
	}

	@Test
	void qMatchesNameOrEmailCaseInsensitively() {
		String email = student("Plainname Person");
		String emailPart = email.substring(0, email.indexOf('@')).toUpperCase();
		Session a = admin();
		http.get().uri("/api/admin/students?q=PLAINNAME pers").headers(a::apply).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.content[0].email").isEqualTo(email);
		http.get().uri("/api/admin/students?q=" + emailPart + "@TEST").headers(a::apply).exchange().expectStatus()
				.isOk().expectBody().jsonPath("$.content.length()").isEqualTo(1)
				.jsonPath("$.content[0].email").isEqualTo(email);
		http.get().uri("/api/admin/students?q=nomatchxyz").headers(a::apply).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.content.length()").isEqualTo(0);
	}

	@Test
	void doesNotListCounselorsOrAdmins() {
		String counselor = createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false);
		http.get().uri("/api/admin/students?q=" + counselor).headers(admin()::apply).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.content.length()").isEqualTo(0);
	}

	@Test
	void isPaginatedAndShowsPendingStudentsWithPurgeAt() {
		String tag = "pgtag" + System.nanoTime();
		for (int i = 0; i < 3; i++) {
			student("Student " + tag);
		}
		String pending = student("Pending " + tag);
		jdbc.update("update users set status = 'PENDING_DELETION', purge_at = timestamp with time zone '2030-01-01 00:00:00+00' where email = ?",
				pending);
		http.get().uri("/api/admin/students?size=2&page=1&q=" + tag).headers(admin()::apply).exchange()
				.expectStatus().isOk().expectBody()
				.jsonPath("$.content.length()").isEqualTo(2)
				.jsonPath("$.page.size").isEqualTo(2)
				.jsonPath("$.page.number").isEqualTo(1)
				.jsonPath("$.page.totalElements").isEqualTo(4);
		http.get().uri("/api/admin/students?q=Pending " + tag).headers(admin()::apply).exchange()
				.expectBody().jsonPath("$.content[0].status").isEqualTo("PENDING_DELETION")
				.jsonPath("$.content[0].purgeAt").isEqualTo("2030-01-01T00:00:00Z");
	}

	@Test
	void studentAndCounselorGet403AnonymousGets401() {
		http.get().uri("/api/admin/students").headers(signedInStudent()::apply).exchange().expectStatus()
				.isForbidden();
		Session c = signIn(createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false), PASSWORD);
		http.get().uri("/api/admin/students").headers(c::apply).exchange().expectStatus().isForbidden();
		http.get().uri("/api/admin/students").exchange().expectStatus().isUnauthorized();
	}

}
