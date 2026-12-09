package iterative_reflection.mvp.admin.internal.controller;

import iterative_reflection.mvp.admin.internal.services.AdminActivity;
import iterative_reflection.mvp.identity.AppUserPrincipal;
import iterative_reflection.mvp.identity.StudentDeactivation;
import iterative_reflection.mvp.identity.StudentListing;
import iterative_reflection.mvp.identity.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Map;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** The admin's student list (R41.1, D93). The route is ADMIN-only in the security config. */
@RestController
public class AdminStudentController {

	private final UserService users;

	private final AdminActivity activity;

	AdminStudentController(UserService users, AdminActivity activity) {
		this.users = users;
		this.activity = activity;
	}

	@GetMapping("/api/admin/students")
	Page<StudentListing> list(@RequestParam(required = false) String q, Pageable pageable) {
		return users.searchStudents(q, pageable);
	}

	/** Deactivates a student for deletion (R41.2, D94). The log row carries the student id only (D86). */
	@PostMapping("/api/admin/students/{id}/deactivate")
	@Transactional
	StudentListing deactivate(@PathVariable long id, @AuthenticationPrincipal AppUserPrincipal me) {
		StudentDeactivation result = users.deactivateStudent(id);
		if (result.changed()) {
			activity.recordAfterCommit(me.id(), AdminActivity.Action.STUDENT_DEACTIVATED,
					Map.of("studentId", String.valueOf(id)));
		}
		return result.student();
	}

	/** Restores a pending student before the purge (R41.3); a purged student is a 404. Logs the student id only. */
	@PostMapping("/api/admin/students/{id}/restore")
	@Transactional
	StudentListing restore(@PathVariable long id, @AuthenticationPrincipal AppUserPrincipal me) {
		StudentDeactivation result = users.restoreStudent(id);
		if (result.changed()) {
			activity.recordAfterCommit(me.id(), AdminActivity.Action.STUDENT_RESTORED,
					Map.of("studentId", String.valueOf(id)));
		}
		return result.student();
	}

}
