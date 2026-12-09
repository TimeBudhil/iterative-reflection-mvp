package iterative_reflection.mvp.privacy.internal.controller;

import iterative_reflection.mvp.identity.AppUserPrincipal;
import iterative_reflection.mvp.privacy.internal.dto.AccessLogEntry;
import iterative_reflection.mvp.privacy.internal.services.AccessLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AccessLogController {

	private final AccessLogService accessLog;

	AccessLogController(AccessLogService accessLog) {
		this.accessLog = accessLog;
	}

	@GetMapping("/api/students/me/access-log")
	Page<AccessLogEntry> accessLog(@AuthenticationPrincipal AppUserPrincipal me, Pageable pageable) {
		return accessLog.accessLogOf(me.id(), pageable);
	}

}
