package iterative_reflection.mvp.guide.internal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import iterative_reflection.mvp.guide.internal.services.GuideValidation;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/** The guide after-migrate check (R39.1, D106): career's block rules plus slug, title, summary and page rules. */
class GuideValidationTest extends HttpIntegrationTest {

	@Autowired
	GuideValidation validator;

	@Autowired
	TransactionTemplate tx;

	List<String> violationsAfter(Consumer<JdbcTemplate> arrange) {
		return tx.execute(status -> {
			status.setRollbackOnly();
			arrange.accept(jdbc);
			return validator.validate(jdbc);
		});
	}

	void guide(JdbcTemplate j, String slug, String title, String summary) {
		j.update("insert into guides (slug, title, summary, display_order) values (?,?,?,999)", slug, title, summary);
	}

	void page(JdbcTemplate j, String slug, int number) {
		j.update("insert into guide_pages (guide_id, page_number, title) select id, ?, 'P' from guides where slug = ?",
				number, slug);
	}

	void block(JdbcTemplate j, String slug, int page, int order, String type, String body, String url) {
		j.update("insert into guide_blocks (page_id, block_order, block_type, body, url) "
				+ "select p.id, ?, ?, ?, ? from guide_pages p join guides g on g.id = p.guide_id "
				+ "where g.slug = ? and p.page_number = ?", order, type, body, url, slug, page);
	}

	void validGuide(JdbcTemplate j, String slug) {
		guide(j, slug, "A title", "A summary.");
		page(j, slug, 1);
		block(j, slug, 1, 1, "TEXT", "hello", null);
	}

	@Test
	void theSeededGuidesAreValid() {
		assertThat(validator.validate(jdbc)).isEmpty();
	}

	@Test
	void aWellFormedGuideIsAccepted() {
		assertThat(violationsAfter(j -> validGuide(j, "ok-guide"))).isEmpty();
	}

	@Test
	void aNonAllowlistedEmbedIsRejected() {
		assertThat(violationsAfter(j -> {
			validGuide(j, "g1");
			block(j, "g1", 1, 2, "VIDEO_EMBED", null, "https://evil.example.com/embed/1");
		})).anyMatch(v -> v.contains("g1") && v.contains("allowlist"));
	}

	@Test
	void anHttpUrlIsRejected() {
		assertThat(violationsAfter(j -> {
			validGuide(j, "g2");
			block(j, "g2", 1, 2, "EXTERNAL_LINK", null, "http://www.bls.gov/ooh");
		})).anyMatch(v -> v.contains("g2") && v.contains("https"));
	}

	@Test
	void aTextBlockWithAUrlIsRejected() {
		assertThat(violationsAfter(j -> {
			validGuide(j, "g3");
			block(j, "g3", 1, 2, "TEXT", "words", "https://www.bls.gov/");
		})).anyMatch(v -> v.contains("g3") && v.contains("TEXT"));
	}

	@Test
	void aBadSlugIsRejected() {
		for (String bad : List.of("Bad Slug", "UPPER", "-lead", "trail-", "dou--ble", "under_score")) {
			assertThat(violationsAfter(j -> validGuide(j, bad))).as(bad).anyMatch(v -> v.contains("slug"));
		}
	}

	@Test
	void aBlankTitleOrSummaryIsRejected() {
		assertThat(violationsAfter(j -> {
			guide(j, "g4", "   ", "A summary.");
			page(j, "g4", 1);
			block(j, "g4", 1, 1, "TEXT", "hi", null);
		})).anyMatch(v -> v.contains("g4") && v.contains("title"));
		assertThat(violationsAfter(j -> {
			guide(j, "g5", "Title", " ");
			page(j, "g5", 1);
			block(j, "g5", 1, 1, "TEXT", "hi", null);
		})).anyMatch(v -> v.contains("g5") && v.contains("summary"));
	}

	@Test
	void aGuideWithNoPagesIsRejected() {
		assertThat(violationsAfter(j -> guide(j, "g6", "Title", "Summary."))).anyMatch(v -> v.contains("g6")
				&& v.contains("page"));
	}

	@Test
	void aPageGapIsRejected() {
		assertThat(violationsAfter(j -> {
			validGuide(j, "g7");
			page(j, "g7", 3);
			block(j, "g7", 3, 1, "TEXT", "hi", null);
		})).anyMatch(v -> v.contains("g7") && v.contains("without gaps"));
	}

	@Test
	void anEmptyPageIsRejected() {
		assertThat(violationsAfter(j -> {
			validGuide(j, "g8");
			page(j, "g8", 2);
		})).anyMatch(v -> v.contains("g8") && v.contains("page 2") && v.contains("block"));
	}

}
