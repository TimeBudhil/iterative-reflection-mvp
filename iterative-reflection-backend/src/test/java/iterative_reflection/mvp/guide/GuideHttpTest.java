package iterative_reflection.mvp.guide;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/** Guides seed and read endpoints (R39.1, R39.2, R18.1, D106), over HTTP with the real V40 seed. */
class GuideHttpTest extends HttpIntegrationTest {

	@Autowired
	Flyway flyway;

	@Autowired
	@Qualifier("requestMappingHandlerMapping")
	RequestMappingHandlerMapping mappings;

	private static final List<String> NAMED_TOPICS = List.of("linkedin-basics", "talking-to-a-professional",
			"informational-interviews");

	private int count(String table) {
		return jdbc.queryForObject("select count(*) from " + table, Integer.class);
	}

	@Test
	void seedHasTheNamedGuidesEachWithSlugTitleSummaryAndOrderedPages() {
		Session s = signedInStudent();
		List<java.util.Map<String, Object>> guides = http.get().uri("/api/guides").headers(s::apply).exchange()
				.expectStatus().isOk().returnResult(new org.springframework.core.ParameterizedTypeReference<List<java.util.Map<String, Object>>>() {
				}).getResponseBody();
		assertThat(guides.size()).isGreaterThanOrEqualTo(3);
		assertThat(guides.stream().map(g -> (String) g.get("slug"))).containsAll(NAMED_TOPICS);
		for (var g : guides) {
			assertThat((String) g.get("title")).isNotBlank();
			assertThat((String) g.get("summary")).isNotBlank();
			http.get().uri("/api/guides/{slug}", g.get("slug")).headers(s::apply).exchange().expectStatus().isOk()
					.expectBody().jsonPath("$.pages.length()").value(n -> assertThat((Integer) n).isGreaterThanOrEqualTo(1))
					.jsonPath("$.pages[0].number").isEqualTo(1);
		}
	}

	@Test
	void listIsInDisplayOrder() {
		Session s = signedInStudent();
		List<String> expected = jdbc.queryForList("select slug from guides order by display_order", String.class);
		assertThat(expected).startsWith("linkedin-basics", "talking-to-a-professional", "informational-interviews");
		var spec = http.get().uri("/api/guides").headers(s::apply).exchange().expectStatus().isOk().expectBody();
		for (int i = 0; i < expected.size(); i++) {
			spec.jsonPath("$[" + i + "].slug").isEqualTo(expected.get(i));
		}
		spec.jsonPath("$.length()").isEqualTo(expected.size());
	}

	@Test
	void aGuideReturnsTypedBlocksInOrder() {
		Session s = signedInStudent();
		http.get().uri("/api/guides/{slug}", "linkedin-basics").headers(s::apply).exchange().expectStatus().isOk()
				.expectBody().jsonPath("$.slug").isEqualTo("linkedin-basics")
				.jsonPath("$.title").isNotEmpty()
				.jsonPath("$.summary").isNotEmpty()
				.jsonPath("$.pages[0].number").isEqualTo(1)
				.jsonPath("$.pages[0].title").isNotEmpty()
				.jsonPath("$.pages[0].blocks[0].type").isEqualTo("TEXT")
				.jsonPath("$.pages[0].blocks[0].text").isNotEmpty()
				.jsonPath("$.pages[0].blocks[0].url").doesNotExist()
				.jsonPath("$.pages[1].number").isEqualTo(2)
				.jsonPath("$.pages[?(@.blocks[?(@.type=='EXTERNAL_LINK')])]").isNotEmpty();
	}

	@Test
	void unknownSlugIs404() {
		Session s = signedInStudent();
		http.get().uri("/api/guides/{slug}", "no-such-guide").headers(s::apply).exchange().expectStatus().isNotFound();
	}

	@Test
	void aLockedStudentCanReadAndNothingIsWrittenOnRead() {
		Session locked = signedInStudent();
		int guides = count("guides"), pages = count("guide_pages"), blocks = count("guide_blocks");
		int users = count("users"), progress = count("page_progress"), sessions = count("spring_session");
		http.get().uri("/api/guides").headers(locked::apply).exchange().expectStatus().isOk();
		http.get().uri("/api/guides/{slug}", "informational-interviews").headers(locked::apply).exchange()
				.expectStatus().isOk();
		assertThat(count("guides")).isEqualTo(guides);
		assertThat(count("guide_pages")).isEqualTo(pages);
		assertThat(count("guide_blocks")).isEqualTo(blocks);
		assertThat(count("users")).isEqualTo(users);
		assertThat(count("page_progress")).isEqualTo(progress);
		assertThat(count("spring_session")).isEqualTo(sessions);
	}

	@Test
	void guidesNeedSignIn() {
		http.get().uri("/api/guides").exchange().expectStatus().isUnauthorized();
		http.get().uri("/api/guides/{slug}", "linkedin-basics").exchange().expectStatus().isUnauthorized();
	}

	@Test
	void aRestartDuplicatesNothing() {
		int guides = count("guides"), pages = count("guide_pages"), blocks = count("guide_blocks");
		flyway.migrate();
		assertThat(count("guides")).isEqualTo(guides);
		assertThat(count("guide_pages")).isEqualTo(pages);
		assertThat(count("guide_blocks")).isEqualTo(blocks);
	}

	@Test
	void thereAreNoWriteRoutesForGuides() {
		Set<String> methods = new java.util.HashSet<>();
		List<String> guideRoutes = new ArrayList<>();
		for (RequestMappingInfo info : mappings.getHandlerMethods().keySet()) {
			if (info.getPathPatternsCondition() == null) {
				continue;
			}
			for (var p : info.getPathPatternsCondition().getPatterns()) {
				if (p.getPatternString().startsWith("/api/guides")) {
					guideRoutes.add(p.getPatternString());
					for (RequestMethod m : info.getMethodsCondition().getMethods()) {
						methods.add(m.name());
					}
				}
			}
		}
		assertThat(guideRoutes).isNotEmpty();
		assertThat(methods).containsExactly("GET");
	}

}
