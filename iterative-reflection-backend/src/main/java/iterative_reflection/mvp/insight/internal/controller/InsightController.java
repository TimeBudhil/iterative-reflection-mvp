package iterative_reflection.mvp.insight.internal.controller;

import iterative_reflection.mvp.identity.AppUserPrincipal;
import iterative_reflection.mvp.insight.internal.dto.InsightsResponse;
import iterative_reflection.mvp.insight.internal.services.InsightService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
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

}
