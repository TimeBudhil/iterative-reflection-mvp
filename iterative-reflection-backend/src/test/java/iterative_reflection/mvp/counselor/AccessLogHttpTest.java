package iterative_reflection.mvp.counselor;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** R40.1: a student sees who viewed their data, newest first, paginated, never another student's rows. */
class AccessLogHttpTest extends CounselorDashboardTestSupport {

	private ResponseSpec accessLog(Student s, String query) {
		return http.get().uri("/api/students/me/access-log" + query).headers(s.session()::apply).exchange();
	}

	@Test
	void listsOwnAuditRowsNewestFirstWithCounselorNameAndOutcome() {
		Counselor linked = newCounselor();
		Counselor stranger = newCounselor();
		Student s = linkedStudent(linked);
		detail(linked, s.id()).expectStatus().isOk();
		detail(stranger, s.id()).expectStatus().isForbidden();

		accessLog(s, "").expectStatus().isOk().expectBody()
				.jsonPath("$.content.length()").isEqualTo(2)
				.jsonPath("$.content[0].outcome").isEqualTo("DENIED")
				.jsonPath("$.content[0].counselorName").isEqualTo("Test User")
				.jsonPath("$.content[1].outcome").isEqualTo("ALLOWED")
				.jsonPath("$.content[0].at").isNotEmpty()
				.jsonPath("$.page.totalElements").isEqualTo(2);
	}

	@Test
	void isPaginated() {
		Counselor c = newCounselor();
		Student s = linkedStudent(c);
		for (int i = 0; i < 3; i++) {
			detail(c, s.id()).expectStatus().isOk();
		}
		accessLog(s, "?size=2&page=1").expectStatus().isOk().expectBody()
				.jsonPath("$.content.length()").isEqualTo(1)
				.jsonPath("$.page.totalElements").isEqualTo(3);
	}

	@Test
	void anotherStudentsRowsNeverAppear() {
		Counselor c = newCounselor();
		Student a = linkedStudent(c);
		Student b = linkedStudent(c);
		detail(c, a.id()).expectStatus().isOk();

		accessLog(b, "").expectStatus().isOk().expectBody()
				.jsonPath("$.content.length()").isEqualTo(0);
	}

	@Test
	void counselorsAndAnonymousAreRefused() {
		Counselor c = newCounselor();
		http.get().uri("/api/students/me/access-log").headers(c.session()::apply).exchange().expectStatus()
				.isForbidden();
		http.get().uri("/api/students/me/access-log").exchange().expectStatus().isUnauthorized();
	}

}
