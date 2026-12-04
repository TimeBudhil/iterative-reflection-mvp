package iterative_reflection.mvp.identity;

/**
 * Implemented by the feed module so that {@code GET /api/me} can report {@code swipeCount} and
 * {@code exploreUnlocked} without identity depending on feed (feed depends on identity, never the reverse).
 */
public interface ExploreUnlockProvider {

	/** Careers the student currently has an explore swipe on [R12.6, D51]. */
	int swipeCount(long studentId);

	/** True once 10 careers were swiped (never cleared), or when the student reflected, abandoned or holds a feed card [D40, D52]. */
	boolean exploreUnlocked(long studentId);

}
