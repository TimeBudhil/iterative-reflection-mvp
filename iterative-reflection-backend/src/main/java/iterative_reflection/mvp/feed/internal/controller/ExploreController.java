package iterative_reflection.mvp.feed.internal.controller;

import iterative_reflection.mvp.career.CareerSummary;
import iterative_reflection.mvp.career.ExploreCard;
import iterative_reflection.mvp.career.TagView;
import iterative_reflection.mvp.feed.internal.services.ExploreDeck;
import iterative_reflection.mvp.identity.AppUserPrincipal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExploreController {

	private final ExploreDeck deck;

	ExploreController(ExploreDeck deck) {
		this.deck = deck;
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
