package iterative_reflection.mvp.guide.internal.domain;

import iterative_reflection.mvp.career.ContentBlockRules;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Validates the stored guides (R39.1, D106): career's block rules for every block, plus a lower-case hyphenated slug,
 * a non-blank title and summary, at least one page, pages numbered 1..n without gaps and no empty page.
 */
@Component
public class GuideValidator {

	private static final Pattern SLUG = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

	private final ContentBlockRules blockRules;

	GuideValidator(ContentBlockRules blockRules) {
		this.blockRules = blockRules;
	}

	/** @return human-readable violations, empty when every guide is valid */
	public List<String> validate(GuideSnapshot snapshot) {
		List<String> problems = new ArrayList<>();
		Set<String> pagesWithBlocks = new HashSet<>();
		for (GuideSnapshot.BlockRow block : snapshot.blocks()) {
			pagesWithBlocks.add(block.slug() + "#" + block.pageNumber());
			String problem = blockRules.problem(block.type(), block.body(), block.url());
			if (problem != null) {
				problems.add("Guide '" + block.slug() + "' page " + block.pageNumber() + " block " + block.blockOrder()
						+ ": " + problem);
			}
		}
		for (GuideSnapshot.GuideRow guide : snapshot.guides()) {
			String where = "Guide '" + guide.slug() + "'";
			if (guide.slug() == null || guide.slug().length() > 80 || !SLUG.matcher(guide.slug()).matches()) {
				problems.add(where + ": slug must be lower-case words joined by single hyphens (max 80 characters)");
			}
			if (guide.title() == null || guide.title().isBlank()) {
				problems.add(where + ": title must not be blank");
			}
			if (guide.summary() == null || guide.summary().isBlank()) {
				problems.add(where + ": summary must not be blank");
			}
			List<Integer> pages = guide.pageNumbers();
			if (pages.isEmpty()) {
				problems.add(where + ": needs at least one page");
			}
			for (int p = 0; p < pages.size(); p++) {
				if (pages.get(p) != p + 1) {
					problems.add(where + ": page numbers must run 1.." + pages.size() + " without gaps");
					break;
				}
			}
			for (int number : pages) {
				if (!pagesWithBlocks.contains(guide.slug() + "#" + number)) {
					problems.add(where + " page " + number + ": needs at least one block");
				}
			}
		}
		return problems;
	}

}
