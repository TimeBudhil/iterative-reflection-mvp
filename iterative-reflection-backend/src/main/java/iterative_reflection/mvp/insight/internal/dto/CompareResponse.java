package iterative_reflection.mvp.insight.internal.dto;

import iterative_reflection.mvp.career.TagView;
import java.util.List;

/** 2-3 of a student's reflected careers side by side, in request order [R38.1, D105]. */
public record CompareResponse(List<ComparedCareer> careers) {

	public record ComparedCareer(long careerId, String title, String summary, List<TagView> tags,
			int estimatedMinutes, String verdict, List<ComparedAnswer> answers) {
	}

	public record ComparedAnswer(String key, String prompt, int score, String openText) {
	}

}
