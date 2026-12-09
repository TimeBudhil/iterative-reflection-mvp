package iterative_reflection.mvp.privacy.internal.controller;

import iterative_reflection.mvp.identity.AppUserPrincipal;
import iterative_reflection.mvp.privacy.internal.dto.StudentExport;
import iterative_reflection.mvp.privacy.internal.services.StudentExportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentExportController {

	private final StudentExportService export;

	StudentExportController(StudentExportService export) {
		this.export = export;
	}

	/** The student's own data as one JSON attachment [R40.3]; the id comes from the session. */
	@GetMapping(value = "/api/students/me/export", produces = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<StudentExport> studentExport(@AuthenticationPrincipal AppUserPrincipal me) {
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename("iterative-reflection-export.json").build().toString())
				.body(export.exportOf(me.id()));
	}

}
