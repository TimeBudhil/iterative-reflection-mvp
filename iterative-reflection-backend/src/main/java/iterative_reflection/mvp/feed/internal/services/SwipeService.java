package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.career.CareerCatalog;
import iterative_reflection.mvp.career.CareerSummary;
import iterative_reflection.mvp.feed.internal.domain.CareerSwiped;
import iterative_reflection.mvp.feed.internal.domain.AffinityProperties;
import iterative_reflection.mvp.feed.internal.domain.AffinitySource;
import iterative_reflection.mvp.feed.internal.repository.ExploreSwipeRepository;
import iterative_reflection.mvp.reflection.ReflectionReader;
import java.time.Clock;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Explore swipes: the swipe row, its affinity nudge and the undo marker are written in one transaction [R12.3]. */
@Service
public class SwipeService {

	public enum Direction {
		INTERESTED, NOT_FOR_ME
	}

	/** Swiped careers that unlock the feed; fixed, not a property [D40]. */
	public static final int UNLOCK_THRESHOLD = 10;

	private final ExploreSwipeRepository swipes;

	private final CareerCatalog catalog;

	private final ReflectionReader reflections;

	private final AbandonService abandons;

	private final AffinityApplier affinity;

	private final AffinityProperties props;

	private final Clock clock;

	private final ApplicationEventPublisher events;

	SwipeService(ExploreSwipeRepository swipes, CareerCatalog catalog, ReflectionReader reflections,
			AbandonService abandons, AffinityApplier affinity, AffinityProperties props, Clock clock,
			ApplicationEventPublisher events) {
		this.swipes = swipes;
		this.catalog = catalog;
		this.reflections = reflections;
		this.abandons = abandons;
		this.affinity = affinity;
		this.props = props;
		this.clock = clock;
		this.events = events;
	}

	private static Direction parse(String name) {
		try {
			return Direction.valueOf(name);
		}
		catch (IllegalArgumentException | NullPointerException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction must be INTERESTED or NOT_FOR_ME.");
		}
	}

	@Transactional
	public void swipe(long studentId, long careerId, String directionName) {
		// D53: 404 for unknown or retired, then 409 for reflected or abandoned, then 400 for a bad direction
		catalog.findCareer(careerId).filter(CareerSummary::active)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		if (reflections.reflectedCareerIds(studentId).contains(careerId)
				|| abandons.abandonCounts(studentId).containsKey(careerId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "You already reflected on or abandoned this career.");
		}
		Direction direction = parse(directionName);
		swipes.upsertSwipe(studentId, careerId, direction.name(), clock.instant());
		double nudge = direction == Direction.INTERESTED ? props.swipeNudge() : -props.swipeNudge();
		affinity.replaceForCareer(studentId, AffinitySource.SWIPE, careerId, careerId, nudge);
		swipes.setLastSwiped(studentId, careerId);
		if (swipes.swipeCount(studentId) >= UNLOCK_THRESHOLD) {
			swipes.recordUnlock(studentId, clock.instant());
		}
		events.publishEvent(new CareerSwiped(studentId, careerId));
	}

	/** Takes back the last swipe: its row and nudge go, the marker clears; 409 when there is nothing to undo [D51, D53]. */
	@Transactional
	public void undoLast(long studentId) {
		long careerId = swipes.lastSwiped(studentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Nothing to undo."));
		affinity.remove(studentId, AffinitySource.SWIPE, careerId);
		swipes.deleteSwipe(studentId, careerId);
		swipes.clearLastSwiped(studentId);
	}

}
