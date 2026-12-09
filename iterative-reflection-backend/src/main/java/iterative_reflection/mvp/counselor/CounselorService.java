package iterative_reflection.mvp.counselor;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Public API of the counselor module. */
public interface CounselorService {

	/** Creates the profile for an existing COUNSELOR user with a unique join code. Joins the caller's transaction. */
	CounselorProfile createProfile(long userId);

	Optional<CounselorProfile> findByUserId(long userId);

	/**
	 * Links the student to the counselor owning {@code code} (case-insensitive, trimmed), or reactivates a revoked
	 * link. Throws a 404 problem for an unknown code or a deactivated counselor and a 409 problem if already
	 * linked. Joins the caller's transaction.
	 */
	CounselorLink link(long studentId, String code);

	/**
	 * The display name of the counselor owning {@code code} (case-insensitive, trimmed), for the consent screen;
	 * links nothing. Throws a 404 problem for an unknown code or a deactivated counselor.
	 */
	String previewCounselorName(String code);

	/** Revokes the student's own active link; a 404 problem if there is none with that id. */
	void revoke(long studentId, long linkId);

	/** The student's active (not revoked) links, including those to deactivated counselors. */
	Page<CounselorLink> linksOf(long studentId, Pageable pageable);

	/**
	 * Whether the counselor may see the student: an active link exists and the counselor account is active.
	 * Tickets 14+ must call this before returning any student data to a counselor.
	 */
	boolean canSee(long counselorId, long studentId);

	/**
	 * Whether the counselor may read the student's data, always writing an audit row first (ALLOWED or DENIED) in
	 * its own transaction, so a denied attempt still leaves its row [R40.4, D99]. For callers that return a
	 * student's data to a counselor outside the dashboard.
	 */
	boolean authorizeAndAuditRead(long counselorId, long studentId);

	/** Replaces the counselor's join code; existing links are unaffected. Returns the new profile. */
	CounselorProfile rotateJoinCode(long counselorId);

	/**
	 * Audit entries of counselor detail reads (allowed and denied), newest first; restricted to one student when
	 * {@code studentId} is non-null. For the admin audit endpoint.
	 */
	Page<AuditEntry> auditLog(Long studentId, Pageable pageable);

	/** Join code and active linked-student count for each of the given counselor ids that has a profile. */
	Map<Long, CounselorOverview> overviews(Collection<Long> counselorIds);

	/**
	 * Purge (D122): deletes the student's links and replaces the student in every audit row with the deleted-student
	 * placeholder (a null student id; R41.4). Joins the caller's transaction.
	 */
	void deleteStudentData(long studentId);

}
