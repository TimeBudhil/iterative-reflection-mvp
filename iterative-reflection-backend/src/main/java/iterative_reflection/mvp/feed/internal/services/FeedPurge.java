package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.feed.FeedDeletion;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class FeedPurge implements FeedDeletion {

	private static final String[] TABLES = { "affinity_contributions", "explore_swipes", "explore_state", "abandons",
			"feed_state" };

	private final JdbcClient jdbc;

	FeedPurge(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	@Transactional
	public void deleteStudentData(long studentId) {
		for (String table : TABLES) {
			jdbc.sql("delete from " + table + " where student_id = :s").param("s", studentId).update();
		}
	}

}
