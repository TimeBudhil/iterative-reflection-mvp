package iterative_reflection.mvp.feed.internal.controller;

import iterative_reflection.mvp.career.CareerSummary;
import iterative_reflection.mvp.career.ExploreCard;
import iterative_reflection.mvp.career.TagView;
import iterative_reflection.mvp.feed.internal.dto.Direction;
import iterative_reflection.mvp.feed.internal.services.ExploreDeck;
import iterative_reflection.mvp.feed.internal.services.SwipeService;
import iterative_reflection.mvp.identity.AppUserPrincipal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExploreController {

	private final ExploreDeck deck;

	private final SwipeService swipes;

	ExploreController(ExploreDeck deck, SwipeService swipes) {
		this.deck = deck;
		this.swipes = swipes;
	}

	@PostMapping("/api/explore/{careerId}/swipe")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void swipe(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable long careerId,
			@RequestBody(required = false) SwipeRequest request) {
		swipes.swipe(user.id(), careerId, Direction.parseOrNull(request == null ? null : request.direction()));
	}

	@DeleteMapping("/api/explore/swipes/last")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void undo(@AuthenticationPrincipal AppUserPrincipal user) {
		swipes.undoLast(user.id());
	}

	record SwipeRequest(String direction) {
	}

	@GetMapping("/api/explore/next")
	NextResponse next(@AuthenticationPrincipal AppUserPrincipal user) {
		return deck.next(user.id()).map(e -> {
			CareerSummary c = e.career();
			return new NextResponse(new CardView(c.id(), c.title(), c.tags(), c.estimatedMinutes(), e.card().hook(),
					e.card().blocks()), false);
		}).orElseGet(() -> new NextResponse(null, true));
	}

	record NextResponse(CardView card, boolean exhausted) {
	}

	record CardView(long careerId, String title, List<TagView> tags, int estimatedMinutes, String hook,
			List<ExploreCard.Block> blocks) {
	}

}
