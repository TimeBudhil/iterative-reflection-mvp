package iterative_reflection.mvp.admin;

import iterative_reflection.mvp.HttpIntegrationTest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

/** Explore unlock rate in GET /api/admin/pilot-metrics [R9.7, D52, D54]. */
@TestPropertySource(properties = "pilot.metrics.cache-ttl=PT0S")
class AdminExploreUnlockRateHttpTest extends HttpIntegrationTest {

	private static final String PASSWORD = "correct horse battery";

	private record Student(long id, Session session) {
	}

	private Session admin() {
		return signIn(createUser(uniqueEmail(), PASSWORD, "ADMIN", false), PASSWORD);
	}

	private Student student(String signupDate) {
		String email = createUser(uniqueEmail(), PASSWORD, "STUDENT", false);
		long id = jdbc.queryForObject("select id from users where email = ?", Long.class, email);
		Session s = signIn(email, PASSWORD);
		jdbc.update("update users set created_at = ? where id = ?",
				Timestamp.from(Instant.parse(signupDate + "T12:00:00Z")), id);
		return new Student(id, s);
	}

	private List<Long> careers() {
		return jdbc.queryForList("select id from careers where active = true order by default_order, id limit 10",
				Long.class);
	}

	/** Ten swiped careers and the recorded unlock, inserted directly. */
	private void swipeUnlock(Student s) {
		for (long c : careers()) {
			jdbc.update("insert into explore_swipes (student_id, career_id, direction, swiped_at) values (?,?,?,?)",
					s.id(), c, "INTERESTED", Timestamp.from(Instant.now()));
		}
		jdbc.update("insert into explore_state (student_id, unlocked_at) values (?, ?)", s.id(),
				Timestamp.from(Instant.now()));
	}

	private void swipeFew(Student s) {
		jdbc.update("insert into explore_swipes (student_id, career_id, direction, swiped_at) values (?,?,?,?)",
				s.id(), careers().get(0), "INTERESTED", Timestamp.from(Instant.now()));
	}

	private void reflected(Student s) {
		reflect(s.session(), careers().get(0), 8, "YES");
	}

	@Test
	void countsSwipeUnlockedAndGrandfatheredStudentsWithinTheCohortAndWindow() {
		Student locked = student("2004-05-10");
		swipeFew(locked);
		Student swiped = student("2004-05-11");
		swipeUnlock(swiped);
		Student reflector = student("2004-05-12");
		reflected(reflector);
		Student abandoner = student("2004-05-13");
		view(abandoner.session(), careers().get(1), 1);
		http.post().uri("/api/careers/{id}/abandon", careers().get(1)).headers(abandoner.session()::apply)
				.exchange().expectStatus().isNoContent();
		Student stored = student("2004-05-14");
		jdbc.update("insert into feed_state (student_id, career_id, served_at) values (?,?,?)", stored.id(),
				careers().get(2), Timestamp.from(Instant.now()));
		Student demo = student("2004-05-15");
		swipeUnlock(demo);
		jdbc.update("update users set demo = true where id = ?", demo.id());
		Student outside = student("2004-06-20");
		swipeUnlock(outside);

		// window: 5 counted students (locked, swiped, reflector, abandoner, stored); 4 unlocked
		http.get().uri("/api/admin/pilot-metrics?from=2004-05-01&to=2004-05-31").headers(admin()::apply)
				.exchange().expectStatus().isOk().expectBody()
				.jsonPath("$.totalStudents").isEqualTo(5)
				.jsonPath("$.studentsExploreUnlocked").isEqualTo(4)
				.jsonPath("$.percentExploreUnlocked").isEqualTo(80.0);
		// narrower window: locked + swiped only
		http.get().uri("/api/admin/pilot-metrics?from=2004-05-10&to=2004-05-11").headers(admin()::apply)
				.exchange().expectStatus().isOk().expectBody()
				.jsonPath("$.studentsExploreUnlocked").isEqualTo(1)
				.jsonPath("$.percentExploreUnlocked").isEqualTo(50.0);
		// june only: one counted, unlocked
		http.get().uri("/api/admin/pilot-metrics?from=2004-06-01&to=2004-06-30").headers(admin()::apply)
				.exchange().expectStatus().isOk().expectBody()
				.jsonPath("$.studentsExploreUnlocked").isEqualTo(1)
				.jsonPath("$.percentExploreUnlocked").isEqualTo(100.0);
	}

	@Test
	void emptyWindowGivesZeros() {
		http.get().uri("/api/admin/pilot-metrics?from=1999-01-01&to=1999-01-31").headers(admin()::apply)
				.exchange().expectStatus().isOk().expectBody()
				.jsonPath("$.studentsExploreUnlocked").isEqualTo(0)
				.jsonPath("$.percentExploreUnlocked").isEqualTo(0);
	}

}
