package iterative_reflection.mvp.career.internal.repository;

import iterative_reflection.mvp.career.ProgressDeletion;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
class PageProgressPurge implements ProgressDeletion {

	private final JdbcClient jdbc;

	PageProgressPurge(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	@Transactional
	public void deleteStudentData(long studentId) {
		jdbc.sql("delete from page_progress where student_id = :s").param("s", studentId).update();
	}

}
