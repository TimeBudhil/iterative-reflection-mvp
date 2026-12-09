package iterative_reflection.mvp.privacy.internal.controller;

import iterative_reflection.mvp.counselor.CounselorService;
import iterative_reflection.mvp.identity.AppUserPrincipal;
import iterative_reflection.mvp.privacy.internal.dto.StudentExport;
import iterative_reflection.mvp.privacy.internal.services.StudentExportService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CounselorExportController {

	private final StudentExportService export;

	private final CounselorService counselors;

	CounselorExportController(StudentExportService export, CounselorService counselors) {
		this.export = export;
		this.counselors = counselors;
	}

	/**
	 * A linked, active counselor's copy of a student's export, without swipes [R40.4, D99, D100]. Every attempt
	 * writes an audit row first, a 403 included; an unknown student is indistinguishable from an unlinked one.
	 */
	@GetMapping(value = "/api/counselor/students/{studentId}/export", produces = MediaType.APPLICATION_JSON_VALUE)
	ResponseEntity<StudentExport> counselorExport(@AuthenticationPrincipal AppUserPrincipal me,
			@PathVariable long studentId) {
		if (!counselors.authorizeAndAuditRead(me.id(), studentId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can't see this student.");
		}
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename("iterative-reflection-export.json").build().toString())
				.body(export.exportForCounselor(studentId));
	}

}
