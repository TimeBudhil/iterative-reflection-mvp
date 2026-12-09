package iterative_reflection.mvp.insight.internal.dto;

import iterative_reflection.mvp.insight.internal.domain.ScoreTrends;
import java.util.List;

/** A student's insights [D104]. Interests carry no score: affinity numbers are never shown [D51]. */
public record InsightsResponse(List<Interest> topInterests, List<AbandonedCareerView> abandonedCareers,
		List<ScoreTrends.Month> scoreTrends) {

	public record Interest(long tagId, String name, String category) {
	}

	public record AbandonedCareerView(long careerId, String title, int lastViewedPage, int abandonCount) {
	}

}
