package iterative_reflection.mvp.career.internal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import java.util.List;
import org.flywaydb.core.Flyway;
import iterative_reflection.mvp.career.internal.services.CatalogValidation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** R10.2 / R10.3: the real seed catalog (fixtures sit at default_order 9000+, seed careers below). */
class SeedContentTest extends HttpIntegrationTest {

	static final String SEED = "c.default_order < 9000";

	@Autowired
	Flyway flyway;

	@Autowired
	CatalogValidation validator;

	@Autowired
	iterative_reflection.mvp.career.CareerCatalog catalog;

	int count(String sql) {
		Integer n = jdbc.queryForObject(sql, Integer.class);
		return n == null ? 0 : n;
	}

	@Test
	void seedCatalogCoversTwentyCareersAcrossFiveClusters() {
		assertThat(count("select count(*) from careers c where " + SEED)).isGreaterThanOrEqualTo(20);
		assertThat(count("""
				select count(distinct t.id) from career_tags ct join careers c on c.id = ct.career_id
				join tags t on t.id = ct.tag_id join tag_categories g on g.id = t.category_id
				where g.name = 'Cluster' and %s""".formatted(SEED))).isGreaterThanOrEqualTo(5);
	}

	@Test
	void everySeedCareerHasThreePagesAnAllowlistedEmbedAndTwoTags() {
		List<String> titles = jdbc.queryForList("select c.title from careers c where " + SEED, String.class);
		assertThat(titles).isNotEmpty();
		for (String title : titles) {
			assertThat(count("select count(*) from career_pages p join careers c on c.id = p.career_id where c.title = '"
					+ title.replace("'", "''") + "'")).as(title + " pages").isGreaterThanOrEqualTo(3);
			assertThat(count("""
					select count(*) from content_blocks b join career_pages p on p.id = b.page_id
					join careers c on c.id = p.career_id
					where b.block_type in ('VIDEO_EMBED','AUDIO_EMBED') and c.title = '%s'"""
					.formatted(title.replace("'", "''")))).as(title + " embeds").isGreaterThanOrEqualTo(1);
			assertThat(count("select count(*) from career_tags ct join careers c on c.id = ct.career_id "
					+ "where c.title = '" + title.replace("'", "''") + "'")).as(title + " tags").isGreaterThanOrEqualTo(2);
		}
		assertThat(validator.validate(jdbc)).isEmpty();
	}

	@Test
	void everyClusterHasThreeCareersIncludingTradeSchool() {
		assertThat(jdbc.queryForList("select name from tags where category_id = "
				+ "(select id from tag_categories where name = 'Cluster')", String.class))
				.contains("Skilled Trades (Trade School)").hasSizeGreaterThanOrEqualTo(9);
		assertThat(count("""
				select count(*) from career_tags ct join tags t on t.id = ct.tag_id
				where t.name = 'Skilled Trades (Trade School)' and ct.career_id in
				(select c.id from careers c where %s)""".formatted(SEED))).isGreaterThanOrEqualTo(3);
	}

	@Test
	void everySeedCareerHasAValidExploreCardReadableThroughTheCatalog() {
		assertThat(count("select count(*) from careers c join explore_cards e on e.career_id = c.id where " + SEED))
				.isGreaterThanOrEqualTo(40);
		assertThat(count("select count(*) from careers c where " + SEED
				+ " and not exists (select 1 from explore_cards e where e.career_id = c.id)")).isZero();
		assertThat(validator.validate(jdbc)).isEmpty();
		long nurse = jdbc.queryForObject("select id from careers where title = 'Registered Nurse'", Long.class);
		var card = catalog.exploreCard(nurse).orElseThrow();
		assertThat(card.hook()).isNotBlank();
		assertThat(card.blocks()).extracting(b -> b.type()).containsExactly("VIDEO_EMBED", "EXTERNAL_LINK");
		assertThat(catalog.exploreCard(-1)).isEmpty();
	}

	/** R43.2, D70: the larger catalog, grown only through V41 migrations (R43.5, D115). */
	@Test
	void largerCatalogHasFortyActiveCareersThreePerClusterEachWithAnExploreCard() {
		assertThat(count("select count(*) from careers where active = true")).isGreaterThanOrEqualTo(40);
		List<String> clusters = jdbc.queryForList("select name from tags where category_id = "
				+ "(select id from tag_categories where name = 'Cluster')", String.class);
		assertThat(clusters).hasSize(9);
		for (String cluster : clusters) {
			assertThat(count("""
					select count(distinct c.id) from careers c join career_tags ct on ct.career_id = c.id
					join tags t on t.id = ct.tag_id join tag_categories g on g.id = t.category_id
					where c.active = true and g.name = 'Cluster' and t.name = '%s'""".formatted(cluster.replace("'", "''"))))
					.as(cluster + " active careers").isGreaterThanOrEqualTo(3);
		}
		assertThat(count("""
				select count(*) from careers c where c.active = true
				and not exists (select 1 from explore_cards e where e.career_id = c.id)""")).isZero();
		assertThat(validator.validate(jdbc)).isEmpty();
	}

	/** R43.4: every hook, old and new, is at most 2 sentences and 40 words, and names the daily work (D115). */
	@Test
	void everyExploreHookMeetsTheWrittenChecklist() {
		List<String> hooks = jdbc.queryForList("select e.hook from explore_cards e join careers c on c.id = e.career_id where " + SEED,
				String.class);
		assertThat(hooks).hasSizeGreaterThanOrEqualTo(41);
		for (String hook : hooks) {
			String[] sentences = hook.trim().split("(?<=[.!?])\\s+");
			assertThat(sentences.length).as(hook + " sentences").isBetween(1, 2);
			assertThat(hook.trim().split("\\s+").length).as(hook + " words").isLessThanOrEqualTo(40);
			// checklist 2: opens with the work itself, not a question or a prompt to imagine
			assertThat(sentences[0]).as(hook + " opens with a question").doesNotContain("?");
			assertThat(hook).as(hook + " starts with You").startsWith("You ");
			// checklist 4: no salary or prestige framing
			assertThat(hook.toLowerCase()).as(hook + " money or prestige framing")
					.doesNotContainPattern("\\b(salary|salaries|earn|earning|paid|pay|rich|wealth|prestig\\w*|dream job|best job)\\b");
		}
	}

	/** R43.3, D115: every active career is enriched through V41 migrations, with a day-in-the-job and a path page. */
	@Test
	void everyActiveCareerHasFourPagesTwoEmbedsADayPageAndAPathPage() {
		List<String> titles = jdbc.queryForList("select c.title from careers c where c.active = true and " + SEED, String.class);
		assertThat(titles).hasSizeGreaterThanOrEqualTo(41);
		for (String title : titles) {
			String t = title.replace("'", "''");
			assertThat(count("select count(*) from career_pages p join careers c on c.id = p.career_id "
					+ "where c.title = '" + t + "'")).as(title + " pages").isGreaterThanOrEqualTo(4);
			assertThat(count("""
					select count(*) from content_blocks b join career_pages p on p.id = b.page_id
					join careers c on c.id = p.career_id
					where b.block_type in ('VIDEO_EMBED','AUDIO_EMBED') and c.title = '%s'""".formatted(t)))
					.as(title + " embeds").isGreaterThanOrEqualTo(2);
			assertThat(count("select count(*) from career_pages p join careers c on c.id = p.career_id "
					+ "where c.title = '" + t + "' and lower(p.title) like '%day%'")).as(title + " day page")
					.isGreaterThanOrEqualTo(1);
			assertThat(count("select count(*) from career_pages p join careers c on c.id = p.career_id "
					+ "where c.title = '" + t + "' and lower(p.title) like '%path%'")).as(title + " path page")
					.isGreaterThanOrEqualTo(1);
		}
		assertThat(validator.validate(jdbc)).isEmpty();
	}

	@Test
	void migratingAgainDoesNotDuplicateSeedRows() {
		int careers = count("select count(*) from careers");
		int blocks = count("select count(*) from content_blocks");
		int tags = count("select count(*) from tags");
		flyway.migrate();
		assertThat(count("select count(*) from careers")).isEqualTo(careers);
		assertThat(count("select count(*) from content_blocks")).isEqualTo(blocks);
		assertThat(count("select count(*) from tags")).isEqualTo(tags);
		assertThat(count("select count(*) from (select title from careers group by title having count(*) > 1) d"))
				.isZero();
	}

}
