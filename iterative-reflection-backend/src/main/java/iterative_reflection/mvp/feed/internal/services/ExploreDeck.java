package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.career.CareerCatalog;
import iterative_reflection.mvp.career.CareerSummary;
import iterative_reflection.mvp.career.ExploreCard;
import iterative_reflection.mvp.reflection.ReflectionReader;
import iterative_reflection.mvp.feed.internal.repository.ExploreSwipeRepository;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * The Explore deck: active careers the student hasn't swiped, reflected on or abandoned, ranked by summed tag affinity with
 * ties in catalog order. Unlike the feed there is never an exploration pick [R12.2, D34].
 */
@Service
public class ExploreDeck {

	private static final double EPSILON = 1e-9;

	/** A career with its explore card. */
	public record Entry(CareerSummary career, ExploreCard card) {
	}

	private final CareerCatalog catalog;

	private final ReflectionReader reflections;

	private final AbandonService abandons;

	private final AffinityApplier affinity;

	private final ExploreSwipeRepository swipes;

	ExploreDeck(CareerCatalog catalog, ReflectionReader reflections, AbandonService abandons,
			AffinityApplier affinity, ExploreSwipeRepository swipes) {
		this.swipes = swipes;
		this.catalog = catalog;
		this.reflections = reflections;
		this.abandons = abandons;
		this.affinity = affinity;
	}

	public Optional<Entry> next(long studentId) {
		Set<Long> reflected = reflections.reflectedCareerIds(studentId);
		Set<Long> abandoned = abandons.abandonCounts(studentId).keySet();
		Set<Long> swiped = swipes.swipedCareerIds(studentId);
		Map<Long, Double> scores = affinity.scores(studentId);
		CareerSummary best = null;
		double bestScore = 0;
		for (CareerSummary c : catalog.activeCareersInDefaultOrder()) {
			if (reflected.contains(c.id()) || abandoned.contains(c.id()) || swiped.contains(c.id())) {
				continue;
			}
			double s = c.tags().stream().mapToDouble(t -> scores.getOrDefault(t.id(), 0.0)).sum();
			if (best == null || s > bestScore + EPSILON) {
				best = c;
				bestScore = s;
			}
		}
		if (best == null) {
			return Optional.empty();
		}
		CareerSummary chosen = best;
		return catalog.exploreCard(chosen.id()).map(card -> new Entry(chosen, card));
	}

}
