package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.career.CareerCatalog;
import iterative_reflection.mvp.career.CareerSummary;
import iterative_reflection.mvp.career.ExploreCard;
import iterative_reflection.mvp.feed.internal.domain.TagScores;
import iterative_reflection.mvp.feed.internal.repository.ExploreSwipeRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * The Explore deck: active careers the student hasn't swiped, reflected on or abandoned, ranked by summed tag affinity with
 * ties in catalog order. Unlike the feed there is never an exploration pick [R12.2, D34].
 */
@Service
public class ExploreDeck {

	/** A career with its explore card. */
	public record Entry(CareerSummary career, ExploreCard card) {
	}

	private final CareerCatalog catalog;

	private final ReflectedOrAbandoned reflectedOrAbandoned;

	private final AffinityApplier affinity;

	private final ExploreSwipeRepository swipes;

	ExploreDeck(CareerCatalog catalog, ReflectedOrAbandoned reflectedOrAbandoned,
			AffinityApplier affinity, ExploreSwipeRepository swipes) {
		this.swipes = swipes;
		this.catalog = catalog;
		this.reflectedOrAbandoned = reflectedOrAbandoned;
		this.affinity = affinity;
	}

	public Optional<Entry> next(long studentId) {
		Set<Long> excluded = reflectedOrAbandoned.of(studentId);
		Set<Long> swiped = swipes.swipedCareerIds(studentId);
		List<CareerSummary> pool = catalog.activeCareersInDefaultOrder().stream()
				.filter(c -> !excluded.contains(c.id()) && !swiped.contains(c.id())).toList();
		return TagScores.best(pool, affinity.scores(studentId))
				.flatMap(chosen -> catalog.exploreCard(chosen.id()).map(card -> new Entry(chosen, card)));
	}

}
