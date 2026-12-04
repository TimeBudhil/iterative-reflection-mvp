package iterative_reflection.mvp.feed;

import iterative_reflection.mvp.career.CareerSummary;

/**
 * The card served by the feed. {@code career} is null when {@code exhausted} or {@code locked}; {@code swipeCount}
 * is only meaningful when {@code locked} [R12.6, D54].
 */
public record FeedCard(CareerSummary career, boolean exhausted, boolean locked, int swipeCount) {

	/** Swiped careers that unlock the feed; fixed, not a property [D40]. */
	public static final int UNLOCK_THRESHOLD = 10;

	public static FeedCard of(CareerSummary career) {
		return new FeedCard(career, false, false, 0);
	}

	public static FeedCard noneLeft() {
		return new FeedCard(null, true, false, 0);
	}

	/** The student hasn't unlocked the feed yet. */
	public static FeedCard locked(int swipeCount) {
		return new FeedCard(null, false, true, swipeCount);
	}

}
