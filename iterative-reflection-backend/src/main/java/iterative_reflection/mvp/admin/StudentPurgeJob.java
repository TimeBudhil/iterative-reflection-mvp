package iterative_reflection.mvp.admin;

import iterative_reflection.mvp.admin.internal.services.AdminActivity;
import iterative_reflection.mvp.career.ProgressDeletion;
import iterative_reflection.mvp.counselor.CounselorService;
import iterative_reflection.mvp.feed.FeedDeletion;
import iterative_reflection.mvp.identity.UserService;
import iterative_reflection.mvp.intake.IntakeDeletion;
import iterative_reflection.mvp.reflection.ReflectionDeletion;
import java.time.Clock;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Hard-deletes every student past {@code purgeAt} (R41.4, D94). Each student is purged in one transaction by calling
 * each owning module's public delete operation, then deleting the user (D122), so a failure leaves that student
 * whole and the next run purges them (N9.5). Nothing schedules this in release 2's phase 13 (D117): callers invoke
 * {@link #run()} directly.
 */
@Service
public class StudentPurgeJob {

	private static final Logger log = LoggerFactory.getLogger(StudentPurgeJob.class);

	private final UserService users;

	private final ReflectionDeletion reflections;

	private final IntakeDeletion intake;

	private final FeedDeletion feed;

	private final ProgressDeletion progress;

	private final CounselorService counselors;

	private final AdminActivity activity;

	private final Clock clock;

	private final TransactionTemplate tx;

	StudentPurgeJob(UserService users, ReflectionDeletion reflections, IntakeDeletion intake, FeedDeletion feed,
			ProgressDeletion progress, CounselorService counselors, AdminActivity activity, Clock clock,
			PlatformTransactionManager txManager) {
		this.users = users;
		this.reflections = reflections;
		this.intake = intake;
		this.feed = feed;
		this.progress = progress;
		this.counselors = counselors;
		this.activity = activity;
		this.clock = clock;
		this.tx = new TransactionTemplate(txManager);
	}

	/** Purges every due student; returns how many were purged. A student that fails is logged and left whole. */
	public int run() {
		int purged = 0;
		for (long id : users.purgeableStudentIds(clock.instant())) {
			try {
				tx.executeWithoutResult(status -> purge(id));
				purged++;
			}
			catch (RuntimeException e) {
				log.warn("Purge of student {} failed and was rolled back; the next run retries", id, e);
			}
		}
		return purged;
	}

	private void purge(long id) {
		reflections.deleteStudentData(id);
		intake.deleteStudentData(id);
		feed.deleteStudentData(id);
		progress.deleteStudentData(id);
		counselors.deleteStudentData(id);
		users.deleteStudent(id);
		activity.recordSystemAfterCommit(AdminActivity.Action.STUDENT_PURGED, Map.of("studentId", String.valueOf(id)));
	}

}
