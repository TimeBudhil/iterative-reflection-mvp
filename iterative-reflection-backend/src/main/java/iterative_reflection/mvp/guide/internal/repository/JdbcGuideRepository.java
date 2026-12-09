package iterative_reflection.mvp.guide.internal.repository;

import iterative_reflection.mvp.guide.internal.domain.GuideBlock;
import iterative_reflection.mvp.guide.internal.domain.GuidePage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Read-only access to guides; guides are written only by migrations. */
@Repository
public class JdbcGuideRepository {

	public record GuideRow(long id, String slug, String title, String summary) {
	}

	private final JdbcClient jdbc;

	JdbcGuideRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	public List<GuideRow> all() {
		return jdbc.sql("select id, slug, title, summary from guides order by display_order, id")
				.query((rs, n) -> new GuideRow(rs.getLong("id"), rs.getString("slug"), rs.getString("title"),
						rs.getString("summary")))
				.list();
	}

	public Optional<GuideRow> bySlug(String slug) {
		return jdbc.sql("select id, slug, title, summary from guides where slug = :s").param("s", slug)
				.query((rs, n) -> new GuideRow(rs.getLong("id"), rs.getString("slug"), rs.getString("title"),
						rs.getString("summary")))
				.optional();
	}

	/** Pages with blocks, in order. */
	public List<GuidePage> pages(long guideId) {
		Map<Long, GuidePage> pages = new LinkedHashMap<>();
		jdbc.sql("select id, page_number, title from guide_pages where guide_id = :g order by page_number")
				.param("g", guideId).query((rs, n) -> {
					pages.put(rs.getLong("id"),
							new GuidePage(rs.getInt("page_number"), rs.getString("title"), new ArrayList<>()));
					return 0;
				}).list();
		jdbc.sql("select b.page_id, b.block_type, b.body, b.url, b.label from guide_blocks b "
				+ "join guide_pages p on p.id = b.page_id where p.guide_id = :g order by p.page_number, b.block_order")
				.param("g", guideId).query((rs, n) -> {
					pages.get(rs.getLong("page_id")).blocks().add(new GuideBlock(rs.getString("block_type"),
							rs.getString("body"), rs.getString("url"), rs.getString("label")));
					return 0;
				}).list();
		return new ArrayList<>(pages.values());
	}

}
