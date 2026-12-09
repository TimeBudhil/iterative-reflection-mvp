package iterative_reflection.mvp.privacy.internal.dto;

import iterative_reflection.mvp.reflection.ReflectionHistory;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

/**
 * A student's own data (the counselor's copy leaves {@code swipes} null, so the key is absent [D100]), one section per R40.3 item. There is no credential in it, and every section is read
 * with the student's id from the session [N8.9].
 */
public record StudentExport(Instant exportedAt, Profile profile, List<CounselorLink> counselorLinks,
		List<ReflectionHistory> reflections, Intake intake,
		@JsonInclude(JsonInclude.Include.NON_NULL) List<Swipe> swipes, List<Abandon> abandons,
		List<Progress> pageProgress) {

	public record Profile(long id, String email, String displayName, String role) {
	}

	public record CounselorLink(String counselorName, Instant linkedAt) {
	}

	public record Intake(Instant submittedAt, Instant updatedAt, List<IntakeAnswer> answers) {
	}

	public record IntakeAnswer(String key, String prompt, String type, String text, List<String> tags) {
	}

	public record Swipe(long careerId, String careerTitle, String direction, Instant swipedAt) {
	}

	public record Abandon(long careerId, String careerTitle, int lastViewedPage, int abandonCount,
			Instant abandonedAt) {
	}

	public record Progress(long careerId, String careerTitle, int lastViewedPage, Instant updatedAt) {
	}

}
