package iterative_reflection.mvp.privacy.internal.services;

import iterative_reflection.mvp.counselor.AuditEntry;
import iterative_reflection.mvp.counselor.CounselorService;
import iterative_reflection.mvp.identity.UserService;
import iterative_reflection.mvp.identity.UserSummary;
import iterative_reflection.mvp.privacy.internal.dto.AccessLogEntry;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccessLogService {

	private final CounselorService counselors;

	private final UserService users;

	AccessLogService(CounselorService counselors, UserService users) {
		this.counselors = counselors;
		this.users = users;
	}

	/** The student's own audit rows, newest first [R40.1]. */
	@Transactional(readOnly = true)
	public Page<AccessLogEntry> accessLogOf(long studentId, Pageable pageable) {
		Page<AuditEntry> rows = counselors.auditLog(studentId, pageable);
		Set<Long> ids = rows.stream().map(AuditEntry::counselorId).collect(Collectors.toSet());
		Map<Long, UserSummary> names = users.findByIds(ids);
		return rows.map(r -> new AccessLogEntry(
				names.containsKey(r.counselorId()) ? names.get(r.counselorId()).displayName() : "Deleted counselor",
				r.outcome(), r.at()));
	}

}
