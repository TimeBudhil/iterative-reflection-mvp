package iterative_reflection.mvp.reflection;

/** Public delete operation of the reflection module, called by the student purge (D122). */
public interface ReflectionDeletion {

	/** Deletes every reflection of the student with its versions and answers. Joins the caller's transaction. */
	void deleteStudentData(long studentId);

}
