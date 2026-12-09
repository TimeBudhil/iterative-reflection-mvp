package iterative_reflection.mvp.guide.internal.domain;

import java.util.List;

/** Everything the after-migrate check looks at, loaded over the migration's own connection. */
public record GuideSnapshot(List<GuideRow> guides, List<BlockRow> blocks) {

	/** {@code pageNumbers} are the stored page numbers in ascending order. */
	public record GuideRow(String slug, String title, String summary, List<Integer> pageNumbers) {
	}

	public record BlockRow(String slug, int pageNumber, int blockOrder, String type, String body, String url) {
	}

}
