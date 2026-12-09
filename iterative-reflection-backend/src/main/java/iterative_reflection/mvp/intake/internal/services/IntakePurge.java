package iterative_reflection.mvp.intake.internal.services;

import iterative_reflection.mvp.intake.IntakeDeletion;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class IntakePurge implements IntakeDeletion {

	private final JdbcClient jdbc;

	IntakePurge(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	@Transactional
	public void deleteStudentData(long studentId) {
		String responses = "select id from intake_responses where student_id = :s";
		String answers = "select id from intake_answers where response_id in (" + responses + ")";
		jdbc.sql("delete from intake_answer_tags where answer_id in (" + answers + ")").param("s", studentId)
				.update();
		jdbc.sql("delete from intake_answers where response_id in (" + responses + ")").param("s", studentId)
				.update();
		jdbc.sql("delete from intake_responses where student_id = :s").param("s", studentId).update();
		jdbc.sql("delete from intake_dismissals where student_id = :s").param("s", studentId).update();
	}

}
