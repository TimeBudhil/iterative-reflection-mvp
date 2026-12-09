package iterative_reflection.mvp.insight;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.HttpIntegrationTest;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/** {@code GET /api/students/me/insights} [R37.1, D103, D104], with a movable clock to place reflections in months. */
class InsightsHttpTest extends HttpIntegrationTest {

	private static final String PASSWORD = "correct horse battery";

	@TestConfiguration
	static class ClockConfig {

		@Bean
		@Primary
		MovableClock insightClock() {
			return new MovableClock();
		}

	}

	static class MovableClock extends Clock {

		private volatile Instant now = Instant.parse("2031-01-01T12:00:00Z");

		void set(String instant) {
			now = Instant.parse(instant);
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}

	}

	@Autowired
	MovableClock clock;

	record Student(String email, long id) {
		Session signIn(InsightsHttpTest t) {
			return t.signIn(email, PASSWORD);
		}
	}

	Student student() {
		String email = createUser(uniqueEmail(), PASSWORD, "STUDENT", false);
		return new Student(email, jdbc.queryForObject("select id from users where email = ?", Long.class, email));
	}

	ResponseSpec insights(Session s) {
		return http.get().uri("/api/students/me/insights").headers(s::apply).exchange();
	}

	ResponseSpec edit(Session s, long career, int score) {
		return http.put().uri("/api/careers/{id}/reflection", career).headers(s::apply)
				.contentType(MediaType.APPLICATION_JSON).body(Map.of("answers", answers(score), "verdict", "YES"))
				.exchange();
	}

	void abandon(Session s, long career, int pagesViewed) {
		view(s, career, pagesViewed);
		http.post().uri("/api/careers/{id}/abandon", career).headers(s::apply).exchange().expectStatus()
				.isNoContent();
	}

	@Test
	void topInterestsAreAtMostFivePositiveTagsByAffinityThenTagIdWithNoScores() {
		Student st = student();
		List<Long> tags = jdbc.queryForList("select id from tags order by id limit 8", Long.class);
		assertThat(tags).hasSize(8);
		// tags[0]: score 1, tags[1]: sum -1 (not an interest), tags[2]: sum 0 (not an interest), tags[3..6]: 1, tags[7]: 3
		contribute(st, tags.get(0), 1.0);
		contribute(st, tags.get(1), -1.0);
		contribute(st, tags.get(2), 1.0);
		contribute(st, tags.get(2), -1.0);
		for (int i = 3; i <= 6; i++) {
			contribute(st, tags.get(i), 1.0);
		}
		contribute(st, tags.get(7), 3.0);
		Session s = st.signIn(this);

		insights(s).expectStatus().isOk().expectBody()
				.jsonPath("$.topInterests.length()").isEqualTo(5)
				.jsonPath("$.topInterests[0].tagId").isEqualTo(tags.get(7))
				.jsonPath("$.topInterests[1].tagId").isEqualTo(tags.get(0))
				.jsonPath("$.topInterests[2].tagId").isEqualTo(tags.get(3))
				.jsonPath("$.topInterests[3].tagId").isEqualTo(tags.get(4))
				.jsonPath("$.topInterests[4].tagId").isEqualTo(tags.get(5))
				.jsonPath("$.topInterests[0].name").isNotEmpty()
				.jsonPath("$.topInterests[0].category").isNotEmpty()
				.jsonPath("$.topInterests[0].score").doesNotExist()
				.jsonPath("$.topInterests[0].affinity").doesNotExist();
	}

	@Test
	void everyAbandonIsListedWithTitleLastPageAndCount() {
		Student st = student();
		Session s = st.signIn(this);
		long alpha = careerId("Fixture Career Alpha");
		abandon(s, alpha, 2);

		insights(s).expectStatus().isOk().expectBody()
				.jsonPath("$.abandonedCareers.length()").isEqualTo(1)
				.jsonPath("$.abandonedCareers[0].careerId").isEqualTo(alpha)
				.jsonPath("$.abandonedCareers[0].title").isEqualTo("Fixture Career Alpha")
				.jsonPath("$.abandonedCareers[0].lastViewedPage").isEqualTo(2)
				.jsonPath("$.abandonedCareers[0].abandonCount").isEqualTo(1);
	}

	@Test
	void monthlyAveragesUseTheCurrentVersionAndAnEditMovesTheReflectionToItsMonth() {
		Student st = student();
		long alpha = careerId("Fixture Career Alpha");
		long beta = careerId("Fixture Career Beta");

		clock.set("2030-01-31T23:59:59Z");
		Session s = st.signIn(this);
		reflect(s, alpha, 4);
		reflect(s, beta, 8);
		insights(s).expectStatus().isOk().expectBody()
				.jsonPath("$.scoreTrends.length()").isEqualTo(1)
				.jsonPath("$.scoreTrends[0].month").isEqualTo("2030-01")
				.jsonPath("$.scoreTrends[0].averages.interest").isEqualTo(6.0)
				.jsonPath("$.scoreTrends[0].averages.sacrifices").isEqualTo(6.0);

		clock.set("2030-02-01T00:00:00Z");
		s = st.signIn(this);
		edit(s, alpha, 10).expectStatus().isOk();
		insights(s).expectStatus().isOk().expectBody()
				.jsonPath("$.scoreTrends.length()").isEqualTo(2)
				.jsonPath("$.scoreTrends[0].month").isEqualTo("2030-01")
				.jsonPath("$.scoreTrends[0].averages.interest").isEqualTo(8.0)
				.jsonPath("$.scoreTrends[1].month").isEqualTo("2030-02")
				.jsonPath("$.scoreTrends[1].averages.interest").isEqualTo(10.0);
	}

	@Test
	void anotherStudentsDataNeverAppears() {
		Student other = student();
		clock.set("2030-05-10T10:00:00Z");
		Session o = other.signIn(this);
		reflect(o, careerId("Fixture Career Alpha"), 10);
		abandon(o, careerId("Fixture Career Beta"), 1);
		contribute(other, jdbc.queryForObject("select min(id) from tags", Long.class), 2.0);

		Student me = student();
		insights(me.signIn(this)).expectStatus().isOk().expectBody()
				.jsonPath("$.topInterests.length()").isEqualTo(0)
				.jsonPath("$.abandonedCareers.length()").isEqualTo(0)
				.jsonPath("$.scoreTrends.length()").isEqualTo(0);
	}

	@Test
	void freshStudentGetsThreeEmptyLists() {
		insights(student().signIn(this)).expectStatus().isOk().expectBody()
				.jsonPath("$.topInterests.length()").isEqualTo(0)
				.jsonPath("$.abandonedCareers.length()").isEqualTo(0)
				.jsonPath("$.scoreTrends.length()").isEqualTo(0);
	}

	@Test
	void counselorIs403AndAnonymousIs401() {
		Session counselor = signIn(createUser(uniqueEmail(), PASSWORD, "COUNSELOR", false), PASSWORD);
		insights(counselor).expectStatus().isForbidden();
		http.get().uri("/api/students/me/insights").exchange().expectStatus().isUnauthorized();
	}

	private int sourceId;

	private void contribute(Student st, long tagId, double delta) {
		jdbc.update("""
				insert into affinity_contributions (student_id, tag_id, source_type, source_id, delta)
				values (?, ?, 'INTAKE', ?, ?)""", st.id(), tagId, ++sourceId, delta);
	}

}
