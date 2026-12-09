package iterative_reflection.mvp.feed;

/** Public delete operation of the feed module, called by the student purge (D122). */
public interface FeedDeletion {

	/**
	 * Deletes the student's affinity, explore swipes and state, abandons and in-progress card. Joins the caller's
	 * transaction.
	 */
	void deleteStudentData(long studentId);

}
