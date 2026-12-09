package iterative_reflection.mvp.insight.internal.domain;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Parses and validates the {@code careerIds} of a comparison: 2-3 distinct numeric ids, in request order [D105]. */
public final class CompareSelection {

	public static final int MIN = 2;

	public static final int MAX = 3;

	private CompareSelection() {
	}

	/** Thrown for a bad count or a non-numeric id (HTTP 400). */
	public static final class Invalid extends RuntimeException {

		Invalid(String message) {
			super(message);
		}

	}

	/** Each raw value may itself be comma-separated; duplicates count once. */
	public static List<Long> parse(List<String> raw) {
		Set<Long> ids = new LinkedHashSet<>();
		for (String value : raw == null ? List.<String>of() : raw) {
			for (String part : value.split(",", -1)) {
				String trimmed = part.trim();
				if (trimmed.isEmpty()) {
					continue;
				}
				try {
					ids.add(Long.parseLong(trimmed));
				}
				catch (NumberFormatException e) {
					throw new Invalid("careerIds must be numbers");
				}
			}
		}
		if (ids.size() < MIN || ids.size() > MAX) {
			throw new Invalid("Compare 2 or 3 careers");
		}
		return List.copyOf(ids);
	}

}
