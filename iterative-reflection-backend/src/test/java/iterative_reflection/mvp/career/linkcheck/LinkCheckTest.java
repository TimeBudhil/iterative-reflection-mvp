package iterative_reflection.mvp.career.linkcheck;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import iterative_reflection.mvp.career.linkcheck.LinkChecker.Result;
import iterative_reflection.mvp.career.linkcheck.LinkChecker.Status;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;

/**
 * R43.1, D85, D120: opens every external link and embed in every career, explore card and guide, as migrated by Flyway.
 * Tagged {@code link-check} so CI skips it (it needs the internet); run by hand with
 * {@code ./mvnw test -Dtest=LinkCheckTest -Dsurefire.excludedGroups= -Dgroups=link-check}.
 * Dead and non-allowlisted links fail it. Links on sites that block scripted requests are listed as
 * "unchecked: blocked by site", never as passes. The full report goes to target/link-check-report.txt.
 */
@Tag("link-check")
class LinkCheckTest extends HttpIntegrationTest {

	record Link(String where, String type, String url) {
	}

	@Value("${career.embed-hosts}")
	List<String> embedHosts;

	@Test
	void everyLinkAndEmbedIsAllowlistedAndOpens() throws Exception {
		List<Link> links = new ArrayList<>();
		jdbc.query("""
				select c.title, p.page_number, b.block_order, b.block_type, b.url from content_blocks b
				join career_pages p on p.id = b.page_id join careers c on c.id = p.career_id
				where b.url is not null and c.default_order < 9000 order by c.title, p.page_number, b.block_order""",
				(org.springframework.jdbc.core.RowCallbackHandler) rs -> links.add(new Link("career '" + rs.getString(1) + "' page " + rs.getInt(2) + " block " + rs.getInt(3),
						rs.getString(4), rs.getString(5))));
		jdbc.query("""
				select c.title, b.block_order, b.block_type, b.url from explore_card_blocks b
				join careers c on c.id = b.career_id where b.url is not null and c.default_order < 9000 order by c.title, b.block_order""",
				(org.springframework.jdbc.core.RowCallbackHandler) rs -> links.add(new Link("explore card '" + rs.getString(1) + "' block " + rs.getInt(2), rs.getString(3),
						rs.getString(4))));
		jdbc.query("""
				select g.slug, p.page_number, b.block_order, b.block_type, b.url from guide_blocks b
				join guide_pages p on p.id = b.page_id join guides g on g.id = p.guide_id
				where b.url is not null order by g.slug, p.page_number, b.block_order""",
				(org.springframework.jdbc.core.RowCallbackHandler) rs -> links.add(new Link("guide '" + rs.getString(1) + "' page " + rs.getInt(2) + " block " + rs.getInt(3),
						rs.getString(4), rs.getString(5))));
		assertThat(links).isNotEmpty();

		LinkChecker checker = new LinkChecker(embedHosts.stream().map(String::trim).collect(Collectors.toSet()));
		// each distinct (checked url) is opened once, politely and in parallel across hosts only
		Map<String, Result> results = new LinkedHashMap<>();
		links.stream().map(l -> l.type() + " " + l.url()).distinct().parallel().forEach(key -> {
			String[] parts = key.split(" ", 2);
			Result r = checker.check(parts[0], parts[1]);
			synchronized (results) {
				results.put(key, r);
			}
		});

		Map<Status, List<String>> byStatus = new EnumMap<>(Status.class);
		for (Status s : Status.values()) {
			byStatus.put(s, new ArrayList<>());
		}
		for (Link l : links) {
			Result r = results.get(l.type() + " " + l.url());
			byStatus.get(r.status()).add(l.where() + " | " + l.type() + " | " + l.url() + " | " + r.detail());
		}
		StringBuilder report = new StringBuilder();
		report.append("link check: ").append(links.size()).append(" links (").append(results.size()).append(" distinct)\n");
		report.append("ok: ").append(byStatus.get(Status.OK).size()).append("\n");
		report.append("dead: ").append(byStatus.get(Status.DEAD).size()).append("\n");
		report.append("not allowlisted: ").append(byStatus.get(Status.NOT_ALLOWLISTED).size()).append("\n");
		report.append("unchecked: blocked by site: ").append(byStatus.get(Status.BLOCKED).size()).append("\n");
		for (Status s : List.of(Status.DEAD, Status.NOT_ALLOWLISTED, Status.BLOCKED)) {
			report.append("\n== ").append(s == Status.BLOCKED ? "unchecked: blocked by site" : s.name().toLowerCase()).append("\n");
			byStatus.get(s).forEach(line -> report.append(line).append("\n"));
		}
		Files.writeString(Path.of("target/link-check-report.txt"), report.toString());
		System.out.println(report);

		assertThat(byStatus.get(Status.DEAD)).as("dead links").isEmpty();
		assertThat(byStatus.get(Status.NOT_ALLOWLISTED)).as("non-allowlisted embed hosts").isEmpty();
	}

}
