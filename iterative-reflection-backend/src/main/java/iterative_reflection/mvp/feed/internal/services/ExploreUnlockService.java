package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.feed.internal.repository.AbandonRepository;
import iterative_reflection.mvp.feed.internal.repository.ExploreSwipeRepository;
import iterative_reflection.mvp.feed.internal.repository.FeedStateRepository;
import iterative_reflection.mvp.identity.ExploreUnlockProvider;
import iterative_reflection.mvp.reflection.ReflectionReader;
import org.springframework.stereotype.Service;

/** Explore progress for {@code GET /api/me}: swipe count and the unlock, with the D52 grandfathering checked on read. */
@Service
public class ExploreUnlockService implements ExploreUnlockProvider {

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
		return swipes.isUnlockRecorded(studentId) || !reflections.reflectedCareerIds(studentId).isEmpty()
				|| abandons.totalAbandons(studentId) > 0 || feedState.storedCareerId(studentId).isPresent();
	}

}
