package iterative_reflection.mvp.career;

import java.util.List;

/** A career's explore card (R12.1): a short hook plus ordered media and link blocks. */
public record ExploreCard(long careerId, String hook, List<Block> blocks) {

	/** Same shape as an experience block: {@code type} is VIDEO_EMBED, IMAGE_URL or EXTERNAL_LINK. */
	public record Block(String type, String url, String label) {
	}

}
