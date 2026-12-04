package iterative_reflection.mvp.career.internal.domain;

import java.util.List;

/** The stored catalog as plain records, so validation needs no database. */
public record CatalogSnapshot(List<CareerRow> careers, List<BlockRow> blocks, List<CardRow> cards) {

	public record CareerRow(long id, String title, String summary, int estimatedMinutes, int tagCount,
			List<Integer> pageNumbers, boolean active) {
	}

	public record BlockRow(String careerTitle, int pageNumber, int blockOrder, String type, String body, String url) {
	}

	/** A career's explore card (R12.1); {@code careerTitle} is only for messages. */
	public record CardRow(long careerId, String careerTitle, String hook, List<CardBlockRow> blocks) {
	}

	public record CardBlockRow(int blockOrder, String type, String url) {
	}

}
