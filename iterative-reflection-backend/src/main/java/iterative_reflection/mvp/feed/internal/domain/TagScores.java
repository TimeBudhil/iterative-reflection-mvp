package iterative_reflection.mvp.feed.internal.domain;

import iterative_reflection.mvp.career.CareerSummary;
import java.util.Map;
import java.util.Optional;

/** Ranking of careers by summed tag affinity, shared by the feed picker and the Explore deck [R4.4, R12.2]. */
public final class TagScores {

	private static final double EPSILON = 1e-9;

	private TagScores() {
	}

	/** The career with the highest summed tag affinity; ties go to the earliest in the iteration order. */
	public static Optional<CareerSummary> best(Iterable<CareerSummary> careers, Map<Long, Double> scores) {
		CareerSummary best = null;
		double bestScore = 0;
		for (CareerSummary c : careers) {
			double s = c.tags().stream().mapToDouble(t -> scores.getOrDefault(t.id(), 0.0)).sum();
			if (best == null || s > bestScore + EPSILON) {
				best = c;
				bestScore = s;
			}
		}
		return Optional.ofNullable(best);
	}

}
