package iterative_reflection.mvp.guide.internal.services;

import iterative_reflection.mvp.guide.internal.dto.GuideResponse;
import iterative_reflection.mvp.guide.internal.dto.GuideSummaryResponse;
import iterative_reflection.mvp.guide.internal.repository.JdbcGuideRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Read use cases for the guide endpoints. */
@Service
public class GuideService {

	private final JdbcGuideRepository guides;

	GuideService(JdbcGuideRepository guides) {
		this.guides = guides;
	}

	public List<GuideSummaryResponse> list() {
		return guides.all().stream().map(g -> new GuideSummaryResponse(g.slug(), g.title(), g.summary())).toList();
	}

	public Optional<GuideResponse> bySlug(String slug) {
		return guides.bySlug(slug)
				.map(g -> new GuideResponse(g.slug(), g.title(), g.summary(), guides.pages(g.id())));
	}

}
