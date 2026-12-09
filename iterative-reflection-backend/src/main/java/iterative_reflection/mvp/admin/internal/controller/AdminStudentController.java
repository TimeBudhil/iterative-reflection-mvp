package iterative_reflection.mvp.admin.internal.controller;

import iterative_reflection.mvp.identity.StudentListing;
import iterative_reflection.mvp.identity.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The admin's student list (R41.1, D93). The route is ADMIN-only in the security config. */
@RestController
public class AdminStudentController {

	private final UserService users;

	AdminStudentController(UserService users) {
		this.users = users;
	}

	@GetMapping("/api/admin/students")
	Page<StudentListing> list(@RequestParam(required = false) String q, Pageable pageable) {
		return users.searchStudents(q, pageable);
	}

}
