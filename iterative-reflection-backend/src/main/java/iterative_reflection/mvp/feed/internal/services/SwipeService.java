package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.career.CareerCatalog;
import iterative_reflection.mvp.career.CareerSummary;
import iterative_reflection.mvp.feed.internal.domain.CareerSwiped;
import iterative_reflection.mvp.feed.FeedCard;
import iterative_reflection.mvp.feed.internal.domain.AffinityProperties;
import iterative_reflection.mvp.feed.internal.domain.AffinitySource;
import iterative_reflection.mvp.feed.internal.dto.Direction;
import iterative_reflection.mvp.feed.internal.repository.ExploreSwipeRepository;
import java.time.Clock;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Explore swipes: the swipe row, its affinity nudge and the undo marker are written in one transaction [R12.3]. */
@Service
public class SwipeService {

	private final ExploreSwipeRepository swipes;

	private final CareerCatalog catalog;

	private final ReflectedOrAbandoned reflectedOrAbandoned;

	private final AffinityApplier affinity;

	private final AffinityProperties props;

	private final Clock clock;

	private final ApplicationEventPublisher events;

	SwipeService(ExploreSwipeRepository swipes, CareerCatalog catalog,
			ReflectedOrAbandoned reflectedOrAbandoned, AffinityApplier affinity, AffinityProperties props, Clock clock,
			ApplicationEventPublisher events) {
		this.swipes = swipes;
		this.catalog = catalog;
		this.reflectedOrAbandoned = reflectedOrAbandoned;
		this.affinity = affinity;
		this.props = props;
		this.clock = clock;
		this.events = events;
	}

	/**
	 * {@code direction} is null when the request named none or an unknown one. D53 lists 404, 409 and 400 for this
	 * call and ranks only 404 before 409; checking 404 before 400 is this implementation's choice.
	 */
	@Transactional
	public void swipe(long studentId, long careerId, Direction direction) {
		catalog.findCareer(careerId).filter(CareerSummary::active)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		if (reflectedOrAbandoned.of(studentId).contains(careerId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "You already reflected on or abandoned this career.");
		}
		if (direction == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction must be INTERESTED or NOT_FOR_ME.");
		}
		swipes.upsertSwipe(studentId, careerId, direction.name(), clock.instant());
		double nudge = direction == Direction.INTERESTED ? props.swipeNudge() : -props.swipeNudge();
		affinity.replaceForCareer(studentId, AffinitySource.SWIPE, careerId, careerId, nudge);
		swipes.setLastSwiped(studentId, careerId);
		if (swipes.swipeCount(studentId) >= FeedCard.UNLOCK_THRESHOLD) {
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
