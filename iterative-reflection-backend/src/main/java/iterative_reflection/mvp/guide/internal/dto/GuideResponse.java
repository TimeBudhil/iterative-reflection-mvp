package iterative_reflection.mvp.guide.internal.dto;

import iterative_reflection.mvp.guide.internal.domain.GuidePage;
import java.util.List;

public record GuideResponse(String slug, String title, String summary, List<GuidePage> pages) {
}
