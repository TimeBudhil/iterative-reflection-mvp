package iterative_reflection.mvp.career;

/** Public delete operation of the career module, called by the student purge (D122). */
public interface ProgressDeletion {

	/** Deletes the student's page progress. Joins the caller's transaction. */
	void deleteStudentData(long studentId);

}
