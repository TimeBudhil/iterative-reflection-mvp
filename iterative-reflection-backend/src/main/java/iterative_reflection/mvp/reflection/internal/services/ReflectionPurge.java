package iterative_reflection.mvp.reflection.internal.services;

import iterative_reflection.mvp.reflection.ReflectionDeletion;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ReflectionPurge implements ReflectionDeletion {

	private final JdbcClient jdbc;

	ReflectionPurge(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	@Transactional
	public void deleteStudentData(long studentId) {
		String mine = "select id from reflections where student_id = :s";
		String versions = "select id from reflection_versions where reflection_id in (" + mine + ")";
		jdbc.sql("delete from reflection_answers where reflection_version_id in (" + versions + ")")
				.param("s", studentId).update();
		jdbc.sql("delete from reflection_versions where reflection_id in (" + mine + ")").param("s", studentId)
				.update();
		jdbc.sql("delete from reflections where student_id = :s").param("s", studentId).update();
	}

}
