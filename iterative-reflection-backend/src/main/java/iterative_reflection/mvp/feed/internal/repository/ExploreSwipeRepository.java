package iterative_reflection.mvp.feed.internal.repository;

import java.time.Instant;
import java.util.Set;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Rows in {@code explore_swipes} (one per student and career) and the student's {@code explore_state} row. */
@Repository
public class ExploreSwipeRepository {

	private final JdbcClient jdbc;

	ExploreSwipeRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Inserts or overwrites the student's swipe on the career. */
	public void upsertSwipe(long studentId, long careerId, String direction, Instant at) {
		int updated = jdbc.sql("""
				update explore_swipes set direction = :d, swiped_at = :at where student_id = :s and career_id = :c""")
				.param("d", direction).param("at", java.sql.Timestamp.from(at)).param("s", studentId)
				.param("c", careerId).update();
		if (updated == 0) {
			jdbc.sql("""
					insert into explore_swipes (student_id, career_id, direction, swiped_at)
					values (:s, :c, :d, :at)""").param("s", studentId).param("c", careerId).param("d", direction)
					.param("at", java.sql.Timestamp.from(at)).update();
		}
	}

	/** Every swipe with its career title, most recent first. */
	public java.util.List<iterative_reflection.mvp.feed.SwipeRecord> swipesOf(long studentId) {
		return jdbc.sql("""
				select s.career_id, c.title, s.direction, s.swiped_at
				from explore_swipes s join careers c on c.id = s.career_id
				where s.student_id = :s order by s.swiped_at desc, s.career_id desc""").param("s", studentId)
				.query((rs, n) -> new iterative_reflection.mvp.feed.SwipeRecord(rs.getLong("career_id"),
						rs.getString("title"), rs.getString("direction"), rs.getTimestamp("swiped_at").toInstant()))
				.list();
	}

	public Set<Long> swipedCareerIds(long studentId) {
		return Set.copyOf(jdbc.sql("select career_id from explore_swipes where student_id = :s").param("s", studentId)
				.query(Long.class).list());
	}

	/** The career the next undo removes, if any. */
	public java.util.Optional<Long> lastSwiped(long studentId) {
		return jdbc.sql("select last_swiped_career_id from explore_state where student_id = :s and last_swiped_career_id is not null")
				.param("s", studentId).query(Long.class).optional();
	}

	public void clearLastSwiped(long studentId) {
		jdbc.sql("update explore_state set last_swiped_career_id = null where student_id = :s").param("s", studentId)
				.update();
	}

	public void deleteSwipe(long studentId, long careerId) {
		jdbc.sql("delete from explore_swipes where student_id = :s and career_id = :c").param("s", studentId)
				.param("c", careerId).update();
	}

	/** Marks the career the next undo removes. */
	public void setLastSwiped(long studentId, long careerId) {
		ensureStateRow(studentId);
		jdbc.sql("update explore_state set last_swiped_career_id = :c where student_id = :s").param("c", careerId)
				.param("s", studentId).update();
	}

	/** Creates the student's explore_state row if it is missing. */
	private void ensureStateRow(long studentId) {
		jdbc.sql("""
				insert into explore_state (student_id)
				select cast(:s as bigint) where not exists (select 1 from explore_state where student_id = :s)""")
				.param("s", studentId).update();
	}

	public int swipeCount(long studentId) {
		return jdbc.sql("select count(*) from explore_swipes where student_id = :s").param("s", studentId)
				.query(Integer.class).single();
	}

	/** True when the unlock time was set; it is set once and never cleared [D40]. */
	public boolean isUnlockRecorded(long studentId) {
		return jdbc.sql("select count(*) from explore_state where student_id = :s and unlocked_at is not null")
				.param("s", studentId).query(Integer.class).single() > 0;
	}

	/** Of the given students, those whose unlock time was recorded; one query. */
	public Set<Long> unlockRecordedAmong(java.util.Collection<Long> studentIds) {
		if (studentIds.isEmpty()) {
			return Set.of();
		}
		return Set.copyOf(jdbc.sql("select student_id from explore_state where unlocked_at is not null and student_id in (:ids)")
				.param("ids", studentIds).query(Long.class).list());
	}

	/** Sets the unlock time unless already set, creating the student's explore_state row if needed. */
	public void recordUnlock(long studentId, Instant at) {
		ensureStateRow(studentId);
		jdbc.sql("update explore_state set unlocked_at = :at where student_id = :s and unlocked_at is null")
				.param("at", java.sql.Timestamp.from(at)).param("s", studentId).update();
	}

}
