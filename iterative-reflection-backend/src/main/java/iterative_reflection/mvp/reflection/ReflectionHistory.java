package iterative_reflection.mvp.reflection;

import java.time.Instant;
import java.util.List;

/** A reflection with every version it has had, oldest first, for the student's own export [R40.3]. */
public record ReflectionHistory(long id, long careerId, String careerTitle, String verdict, Instant createdAt,
		Instant updatedAt, List<Version> versions) {

	public record Version(int versionNumber, String verdict, Instant createdAt,
			List<ReflectionRecord.Answer> answers) {
	}

}
