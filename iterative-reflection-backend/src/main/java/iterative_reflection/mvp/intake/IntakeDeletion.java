package iterative_reflection.mvp.intake;

/** Public delete operation of the intake module, called by the student purge (D122). */
public interface IntakeDeletion {

	/** Deletes the student's intake answers, tags, response and dismissal. Joins the caller's transaction. */
	void deleteStudentData(long studentId);

}
