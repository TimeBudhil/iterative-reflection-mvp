package iterative_reflection.mvp.guide.internal.controller;

import iterative_reflection.mvp.guide.internal.dto.GuideResponse;
import iterative_reflection.mvp.guide.internal.dto.GuideSummaryResponse;
import iterative_reflection.mvp.guide.internal.services.GuideService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Read-only guide endpoints (R39.2); not gated by the Explore unlock. */
@RestController
public class GuideController {

	private final GuideService guides;

	GuideController(GuideService guides) {
		this.guides = guides;
	}

	@GetMapping("/api/guides")
	List<GuideSummaryResponse> list() {
		return guides.list();
	}

	@GetMapping("/api/guides/{slug}")
	GuideResponse one(@PathVariable String slug) {
		return guides.bySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

}
