package iterative_reflection.mvp.feed.internal.dto;

/** Which way an Explore card was swiped [R12.3]. */
public enum Direction {
	INTERESTED, NOT_FOR_ME;

	/** The direction named, or null when the name is missing or unknown. */
	public static Direction parseOrNull(String name) {
		try {
			return valueOf(name);
		}
		catch (IllegalArgumentException | NullPointerException e) {
			return null;
		}
	}
}
