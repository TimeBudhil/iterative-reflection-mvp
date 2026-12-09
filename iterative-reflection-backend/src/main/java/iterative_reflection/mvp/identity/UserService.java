package iterative_reflection.mvp.identity;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Public API of the identity module.  */
public interface UserService {

	Optional<UserSummary> findById(long id);

	/** One query for many users; unknown ids are simply absent from the result. */
	java.util.Map<Long, UserSummary> findByIds(java.util.Collection<Long> ids);

	/** Case-insensitive lookup. */
	Optional<UserSummary> findByEmail(String email);

	/**
	 * Dev seed only: creates an active account flagged {@code demo} with no password-length rule and no forced
	 * password change. Caller must check {@link #findByEmail} first (idempotence is the caller's job).
	 */
	UserSummary createDemoAccount(String email, String displayName, String password, Role role);

	/**
	 * Creates an active COUNSELOR with a temporary password and {@code mustChangePassword = true}. Throws a 409
	 * problem if the email exists (any case) and a 400 problem if the password breaks the length rules.
	 */
	UserSummary createCounselor(String email, String displayName, String temporaryPassword);

	/** Users with the role, newest first (id descending). */
	Page<UserSummary> findByRole(Role role, Pageable pageable);

	/**
	 * Activates or deactivates the user. Deactivating also deletes all of the user's sessions from the store, so
	 * their next request gets 401. Throws a 404 problem if the user does not exist.
	 */
	UserSummary setActive(long userId, boolean active);

	/**
	 * The pilot cohort: ids of active, non-demo STUDENT accounts created in {@code [from, to)}; a null bound is open.
	 * The single definition of the cohort rule; other modules aggregate over these ids. One query.
	 */
	java.util.Set<Long> pilotStudentIds(java.time.Instant from, java.time.Instant to);

	/**
	 * STUDENT accounts, newest first, optionally filtered by {@code q} (null or blank means all): a
	 * case-insensitive substring of the display name or the email.
	 */
	Page<StudentListing> searchStudents(String q, Pageable pageable);

	/**
	 * Marks a STUDENT pending deletion with {@code purgeAt} 30 days out, disables the account (so sign-in gives the
	 * generic 401, the pilot cohort drops them) and deletes their sessions (D94). Already pending: nothing changes.
	 * Throws a 404 problem if the id is not a student.
	 */
	StudentDeactivation deactivateStudent(long studentId);

	/**
	 * Brings a pending-deletion STUDENT back to active: status ACTIVE, {@code purgeAt} cleared, account enabled
	 * (R41.3). Already active: nothing changes. Throws a 404 problem ("This student has already been deleted.") if the
	 * id is not a student, which is also what a purged student looks like.
	 */
	StudentDeactivation restoreStudent(long studentId);

	/** Ids of students pending deletion whose {@code purgeAt} is at or before {@code now} (D94). */
	java.util.List<Long> purgeableStudentIds(java.time.Instant now);

	/** Hard-deletes the user row of a pending-deletion student; the caller has deleted everything else (D122). */
	void deleteStudent(long studentId);

}
