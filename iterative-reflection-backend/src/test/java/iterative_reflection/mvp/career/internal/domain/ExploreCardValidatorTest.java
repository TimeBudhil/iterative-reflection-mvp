package iterative_reflection.mvp.career.internal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.career.internal.domain.CatalogSnapshot.BlockRow;
import iterative_reflection.mvp.career.internal.domain.CatalogSnapshot.CardBlockRow;
import iterative_reflection.mvp.career.internal.domain.CatalogSnapshot.CardRow;
import iterative_reflection.mvp.career.internal.domain.CatalogSnapshot.CareerRow;
import java.util.List;
import org.junit.jupiter.api.Test;

/** R12.1: the card rules, checked on an in-memory catalog snapshot (no database). */
class ExploreCardValidatorTest {

	static final String HOSTS = "www.youtube.com,player.vimeo.com";

	final CatalogValidator validator = new CatalogValidator(List.of(HOSTS.split(",")));

	static final CareerRow CAREER = new CareerRow(1, "Nurse", "A. B. C.", 6, 1, List.of(1), true);

	static CardBlockRow block(int order, String type, String url) {
		return new CardBlockRow(order, type, url);
	}

	List<String> violations(CareerRow career, CardRow... cards) {
		return validator.validate(new CatalogSnapshot(List.of(career), List.<BlockRow>of(), List.of(cards)));
	}

	List<String> violations(String hook, CardBlockRow... blocks) {
		return violations(CAREER, new CardRow(1, "Nurse", hook, List.of(blocks)));
	}

	@Test
	void aHookOfOneOrTwoSentencesWithAllowedBlocksPasses() {
		assertThat(violations("One sentence.", block(1, "VIDEO_EMBED", "https://www.youtube.com/embed/a"),
				block(2, "EXTERNAL_LINK", "https://www.bls.gov/ooh/"))).isEmpty();
		assertThat(violations("One. Two!")).isEmpty();
	}

	@Test
	void aHookWithZeroOrThreeSentencesFails() {
		assertThat(violations("  ")).anyMatch(v -> v.contains("Nurse") && v.contains("hook") && v.contains("sentence"));
		assertThat(violations("One. Two. Three.")).anyMatch(v -> v.contains("hook") && v.contains("3"));
	}

	@Test
	void twoMediaBlocksFail() {
		assertThat(violations("Hi.", block(1, "VIDEO_EMBED", "https://www.youtube.com/embed/a"),
				block(2, "IMAGE_URL", "https://img.example.org/a.jpg")))
				.anyMatch(v -> v.contains("Nurse") && v.contains("media"));
		assertThat(violations("Hi.", block(1, "IMAGE_URL", "https://img.example.org/a.jpg"))).isEmpty();
	}

	@Test
	void threeExternalLinksFailButTwoPass() {
		CardBlockRow[] two = { block(1, "EXTERNAL_LINK", "https://a.example.org/"),
				block(2, "EXTERNAL_LINK", "https://b.example.org/") };
		assertThat(violations("Hi.", two)).isEmpty();
		assertThat(violations("Hi.", block(1, "EXTERNAL_LINK", "https://a.example.org/"),
				block(2, "EXTERNAL_LINK", "https://b.example.org/"), block(3, "EXTERNAL_LINK", "https://c.example.org/")))
				.anyMatch(v -> v.contains("Nurse") && v.contains("link"));
	}

	@Test
	void aTextBlockOrAnUnknownTypeFails() {
		assertThat(violations("Hi.", block(1, "TEXT", null))).anyMatch(v -> v.contains("TEXT"));
	}

	@Test
	void anEmbedHostOffTheAllowlistFails() {
		assertThat(violations("Hi.", block(1, "VIDEO_EMBED", "https://evil.example.com/x")))
				.anyMatch(v -> v.contains("Nurse") && v.contains("evil.example.com"));
		assertThat(violations("Hi.", block(1, "VIDEO_EMBED", "http://www.youtube.com/embed/a"))).isNotEmpty();
	}

	@Test
	void anActiveCareerWithoutACardFailsButARetiredOneDoesNot() {
		assertThat(violations(CAREER)).anyMatch(v -> v.contains("Nurse") && v.contains("explore card"));
		assertThat(violations(new CareerRow(1, "Nurse", "A. B. C.", 6, 1, List.of(1), false))).isEmpty();
	}

}
