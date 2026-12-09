package iterative_reflection.mvp.insight.internal.services;

import iterative_reflection.mvp.career.CareerCatalog;
import iterative_reflection.mvp.career.CareerSummary;
import iterative_reflection.mvp.feed.FeedService;
import iterative_reflection.mvp.insight.internal.domain.CompareSelection;
import iterative_reflection.mvp.insight.internal.domain.ScoreTrends;
import iterative_reflection.mvp.insight.internal.dto.CompareResponse;
import iterative_reflection.mvp.insight.internal.dto.InsightsResponse;
import iterative_reflection.mvp.reflection.ReflectionReader;
import iterative_reflection.mvp.reflection.ReflectionRecord;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InsightService {

	static final int TOP_INTERESTS = 5;

	private final FeedService feed;

	private final ReflectionReader reflections;

	private final CareerCatalog careers;

	InsightService(FeedService feed, ReflectionReader reflections, CareerCatalog careers) {
		this.feed = feed;
		this.reflections = reflections;
		this.careers = careers;
	}

	/** 400 for a bad count or id (checked first), 409 if any career isn't reflected on [R38.1, D105]. */
	public CompareResponse compare(long studentId, List<String> rawCareerIds) {
		List<Long> careerIds;
		try {
			careerIds = CompareSelection.parse(rawCareerIds);
		}
		catch (CompareSelection.Invalid e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
		return compareReflected(studentId, careerIds)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Not all reflected on"));
	}

	private Optional<CompareResponse> compareReflected(long studentId, List<Long> careerIds) {
		Map<Long, ReflectionRecord> mine = new HashMap<>();
		reflections.reflectionsOf(studentId).forEach(r -> mine.put(r.careerId(), r));
		if (!mine.keySet().containsAll(careerIds)) {
			return Optional.empty();
		}
		List<CompareResponse.ComparedCareer> out = new java.util.ArrayList<>();
		for (long id : careerIds) {
			ReflectionRecord r = mine.get(id);
			Optional<CareerSummary> c = careers.findCareer(id);
			if (c.isEmpty()) {
				return Optional.empty();
			}
			out.add(new CompareResponse.ComparedCareer(id, c.get().title(), c.get().summary(), c.get().tags(),
					c.get().estimatedMinutes(), r.verdict(),
					r.answers().stream()
							.map(a -> new CompareResponse.ComparedAnswer(a.key(), a.prompt(), a.score(), a.openText()))
							.toList()));
		}
		return Optional.of(new CompareResponse(out));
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
