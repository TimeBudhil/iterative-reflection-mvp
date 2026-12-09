package iterative_reflection.mvp.career;

import java.time.Instant;

/** How far a student got in one career: the highest page viewed and when it last changed. */
public record PageProgress(long careerId, String careerTitle, int lastViewedPage, Instant updatedAt) {
}
