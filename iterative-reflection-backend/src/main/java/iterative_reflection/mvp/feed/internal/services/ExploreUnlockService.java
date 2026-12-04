package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.feed.internal.repository.AbandonRepository;
import iterative_reflection.mvp.feed.internal.repository.ExploreSwipeRepository;
import iterative_reflection.mvp.feed.internal.repository.FeedStateRepository;
import iterative_reflection.mvp.feed.ExploreUnlockReader;
import iterative_reflection.mvp.identity.ExploreUnlockProvider;
import iterative_reflection.mvp.reflection.ReflectionReader;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Service;

/** Explore progress for {@code GET /api/me}: swipe count and the unlock, with the D52 grandfathering checked on read. */
@Service
public class ExploreUnlockService implements ExploreUnlockProvider, ExploreUnlockReader {

	private final ExploreSwipeRepository swipes;

	private final ReflectionReader reflections;

	private final AbandonRepository abandons;

	private final FeedStateRepository feedState;

	ExploreUnlockService(ExploreSwipeRepository swipes, ReflectionReader reflections, AbandonRepository abandons,
			FeedStateRepository feedState) {
		this.swipes = swipes;
		this.reflections = reflections;
		this.abandons = abandons;
		this.feedState = feedState;
	}

	@Override
	public int swipeCount(long studentId) {
		return swipes.swipeCount(studentId);
	}

	@Override
	public boolean exploreUnlocked(long studentId) {
		return !unlockedAmong(Set.of(studentId)).isEmpty();
	}

	@Override
	public long countUnlocked(Collection<Long> studentIds) {
		return unlockedAmong(studentIds).size();
	}

	/** The one unlock rule [D40, D52], set-based: a recorded unlock, or a reflection, abandon or stored feed card. */
	private Set<Long> unlockedAmong(Collection<Long> studentIds) {
		if (studentIds.isEmpty()) {
			return Set.of();
		}
		Set<Long> unlocked = new HashSet<>(swipes.unlockRecordedAmong(studentIds));
		unlocked.addAll(reflections.activityOf(studentIds).keySet());
		abandons.summaryOf(studentIds).forEach(a -> unlocked.add(a.studentId()));
		unlocked.addAll(feedState.holdingCardAmong(studentIds));
		return unlocked;
	}

}
