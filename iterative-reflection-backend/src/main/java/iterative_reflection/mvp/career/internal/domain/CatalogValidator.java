package iterative_reflection.mvp.career.internal.domain;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import iterative_reflection.mvp.career.ContentBlockRules;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Validates the whole stored catalog (R3.1, R3.3): summary length, duration, tags, contiguous pages, typed blocks and
 * URL hosts. Pure over a {@link CatalogSnapshot}; the repository loads the snapshot and the Flyway callback validates it
 * after every migrate, which covers every seed migration.
 */
@Component
public class CatalogValidator implements ContentBlockRules {

	private final Set<String> embedHosts;

	CatalogValidator(@Value("${career.embed-hosts}") List<String> embedHosts) {
		this.embedHosts = embedHosts.stream().map(h -> h.trim().toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
	}

	/** @return human-readable violations, empty when the catalog is valid */
	public List<String> validate(CatalogSnapshot catalog) {
		List<String> problems = new ArrayList<>();
		for (CatalogSnapshot.CareerRow career : catalog.careers()) {
			String where = "Career '" + career.title() + "'";
			int sentences = countSentences(career.summary());
			if (sentences < 3 || sentences > 5) {
				problems.add(where + ": summary must be 3-5 sentences but has " + sentences);
			}
			if (career.estimatedMinutes() < 5 || career.estimatedMinutes() > 10) {
				problems.add(where + ": estimated duration must be 5-10 minutes but is " + career.estimatedMinutes());
			}
			if (career.tagCount() < 1) {
				problems.add(where + ": needs at least one tag");
			}
			List<Integer> pages = career.pageNumbers();
			if (pages.isEmpty()) {
				problems.add(where + ": needs at least one page");
			}
			for (int p = 0; p < pages.size(); p++) {
				if (pages.get(p) != p + 1) {
					problems.add(where + ": page numbers must run 1.." + pages.size() + " without gaps");
					break;
				}
			}
		}
		for (CatalogSnapshot.BlockRow block : catalog.blocks()) {
			String where = "Career '" + block.careerTitle() + "' page " + block.pageNumber() + " block "
					+ block.blockOrder();
			String problem = problem(block.type(), block.body(), block.url());
			if (problem != null) {
				problems.add(where + ": " + problem);
			}
		}
		validateCards(catalog, problems);
		return problems;
	}

	@Override
	public String problem(String type, String body, String url) {
		if (type.equals("TEXT")) {
			return body == null || body.isBlank() || url != null ? "TEXT block needs a body and no url" : null;
		}
		if (url == null || body != null) {
			return type + " block needs a url and no body";
		}
		return urlError(type, url);
	}

	private void validateCards(CatalogSnapshot catalog, List<String> problems) {
		Set<Long> withCard = new HashSet<>();
		for (CatalogSnapshot.CardRow card : catalog.cards()) {
			withCard.add(card.careerId());
			String where = "Career '" + card.careerTitle() + "' explore card";
			int sentences = countSentences(card.hook());
			if (sentences < 1 || sentences > 2) {
				problems.add(where + ": hook must be 1-2 sentences but has " + sentences);
			}
			int media = 0;
			int links = 0;
			for (CatalogSnapshot.CardBlockRow block : card.blocks()) {
				String at = where + " block " + block.blockOrder();
				switch (block.type()) {
					case "VIDEO_EMBED", "IMAGE_URL" -> media++;
					case "EXTERNAL_LINK" -> links++;
					default -> {
						problems.add(at + ": " + block.type() + " is not allowed on a card");
						continue;
					}
				}
				String error = block.url() == null ? "needs a url" : urlError(block.type(), block.url());
				if (error != null) {
					problems.add(at + ": " + error);
				}
			}
			if (media > 1) {
				problems.add(where + ": at most one media block (VIDEO_EMBED or IMAGE_URL) but has " + media);
			}
			if (links > 2) {
				problems.add(where + ": at most 2 EXTERNAL_LINK blocks (links) but has " + links);
			}
		}
		for (CatalogSnapshot.CareerRow career : catalog.careers()) {
			if (career.active() && !withCard.contains(career.id())) {
				problems.add("Career '" + career.title() + "': active career has no explore card");
			}
		}
	}

	private String urlError(String type, String url) {
		URI uri;
		try {
			uri = new URI(url);
		}
		catch (URISyntaxException e) {
			return "malformed url '" + url + "'";
		}
		String host = uri.getHost();
		if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || uri.getUserInfo() != null) {
			return "url must be an https url without credentials: '" + url + "'";
		}
		boolean embed = type.equals("VIDEO_EMBED") || type.equals("AUDIO_EMBED");
		if (embed && !embedHosts.contains(host.toLowerCase(Locale.ROOT))) {
			return "embed host '" + host + "' is not on the allowlist";
		}
		return null;
	}

	static int countSentences(String summary) {
		if (summary == null || summary.isBlank()) {
			return 0;
		}
		int n = 0;
		for (String s : summary.trim().split("(?<=[.!?])\\s+")) {
			if (!s.isBlank()) {
				n++;
			}
		}
		return n;
	}

}
