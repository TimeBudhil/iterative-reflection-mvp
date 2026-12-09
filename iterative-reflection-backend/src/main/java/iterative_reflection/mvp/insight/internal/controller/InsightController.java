package iterative_reflection.mvp.insight.internal.controller;

import iterative_reflection.mvp.identity.AppUserPrincipal;
import iterative_reflection.mvp.insight.internal.dto.CompareResponse;
import iterative_reflection.mvp.insight.internal.dto.InsightsResponse;
import iterative_reflection.mvp.insight.internal.services.InsightService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InsightController {

	private final InsightService insights;

	InsightController(InsightService insights) {
		this.insights = insights;
	}

	@GetMapping("/api/students/me/insights")
	InsightsResponse insights(@AuthenticationPrincipal AppUserPrincipal user) {
		return insights.insightsOf(user.id());
	}

	/** {@code careerIds} comma-separated or repeated; 400 for a bad count or id (before any 409) [R38.1, D105]. */
	@GetMapping("/api/students/me/compare")
	CompareResponse compare(@AuthenticationPrincipal AppUserPrincipal user,
			@RequestParam(name = "careerIds", required = false) List<String> careerIds) {
		return insights.compare(user.id(), careerIds);
	}

}
