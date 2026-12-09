package iterative_reflection.mvp.guide.internal.repository;

import iterative_reflection.mvp.guide.internal.domain.GuideSnapshot;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Repository;

/** Reads every stored guide over the given connection (the Flyway callback has no other one at migrate time). */
@Repository
public class GuideSnapshotRepository {

	public GuideSnapshot load(JdbcOperations jdbc) {
		List<GuideSnapshot.GuideRow> guides = new ArrayList<>();
		jdbc.query("select id, slug, title, summary from guides order by display_order, id", rs -> {
			long id = rs.getLong("id");
			List<Integer> pages = jdbc.queryForList(
					"select page_number from guide_pages where guide_id = ? order by page_number", Integer.class, id);
			guides.add(new GuideSnapshot.GuideRow(rs.getString("slug"), rs.getString("title"),
					rs.getString("summary"), pages));
		});
		List<GuideSnapshot.BlockRow> blocks = new ArrayList<>();
		jdbc.query("""
				select g.slug, p.page_number, b.block_order, b.block_type, b.body, b.url
				from guide_blocks b join guide_pages p on p.id = b.page_id join guides g on g.id = p.guide_id
				order by g.display_order, p.page_number, b.block_order
				""", rs -> {
			blocks.add(new GuideSnapshot.BlockRow(rs.getString("slug"), rs.getInt("page_number"),
					rs.getInt("block_order"), rs.getString("block_type"), rs.getString("body"), rs.getString("url")));
		});
		return new GuideSnapshot(guides, blocks);
	}

}
