package iterative_reflection.mvp.insight.internal.services;

import iterative_reflection.mvp.feed.FeedService;
import iterative_reflection.mvp.insight.internal.domain.ScoreTrends;
import iterative_reflection.mvp.insight.internal.dto.InsightsResponse;
import iterative_reflection.mvp.reflection.ReflectionReader;
import org.springframework.stereotype.Service;

@Service
public class InsightService {

	static final int TOP_INTERESTS = 5;

	private final FeedService feed;

	private final ReflectionReader reflections;

	InsightService(FeedService feed, ReflectionReader reflections) {
		this.feed = feed;
		this.reflections = reflections;
	}

	public InsightsResponse insightsOf(long studentId) {
		return new InsightsResponse(
				feed.topInterests(studentId, TOP_INTERESTS).stream()
						.map(t -> new InsightsResponse.Interest(t.tagId(), t.tagName(), t.category())).toList(),
				feed.abandonedCareers(studentId).stream()
						.map(a -> new InsightsResponse.AbandonedCareerView(a.careerId(), a.title(),
								a.lastViewedPage(), a.abandonCount()))
						.toList(),
				ScoreTrends.of(reflections.reflectionsOf(studentId)));
	}

}
