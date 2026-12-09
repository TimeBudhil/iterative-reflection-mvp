package iterative_reflection.mvp.career;

/**
 * Public API of the career module: the one implementation of the content-block rules (typed blocks, https URLs,
 * the embed host allowlist), shared with the guide module so guide content obeys the same rules (D106, R27.3).
 */
public interface ContentBlockRules {

	/**
	 * @param type the stored block type (TEXT, VIDEO_EMBED, AUDIO_EMBED, IMAGE_URL, EXTERNAL_LINK)
	 * @param body the stored text, or null
	 * @param url the stored url, or null
	 * @return what is wrong with the block, or null when it is valid
	 */
	String problem(String type, String body, String url);

}
