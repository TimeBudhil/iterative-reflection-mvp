package iterative_reflection.mvp.insight.internal.domain;

import static org.assertj.core.api.Assertions.assertThat;

import iterative_reflection.mvp.reflection.ReflectionRecord;
import iterative_reflection.mvp.reflection.ReflectionRecord.Answer;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Month bucketing of reflection scores in UTC [R37.1, D104], with the moment of each reflection set by a fixed clock. */
class ScoreTrendsTest {

	private static ReflectionRecord reflectionAt(Instant updatedAt, int interest, int values) {
		Clock clock = Clock.fixed(updatedAt, ZoneOffset.UTC);
		return new ReflectionRecord(1, 1, "Career", "YES", 1,
				List.of(new Answer("interest", 1, "p", interest, null), new Answer("values", 1, "p", values, null)),
				clock.instant(), clock.instant());
	}

	@Test
	void lastInstantOfAMonthAndFirstInstantOfTheNextLandInDifferentMonths() {
		Instant firstOfFeb = Instant.parse("2030-02-01T00:00:00Z");
		List<ScoreTrends.Month> trends = ScoreTrends.of(List.of(
				reflectionAt(firstOfFeb.minus(Duration.ofMillis(1)), 2, 4),
				reflectionAt(firstOfFeb, 10, 8)));
		assertThat(trends).extracting(ScoreTrends.Month::month).containsExactly("2030-01", "2030-02");
		assertThat(trends.get(0).averages()).containsEntry("interest", 2.0).containsEntry("values", 4.0);
		assertThat(trends.get(1).averages()).containsEntry("interest", 10.0).containsEntry("values", 8.0);
	}

	@Test
	void yearEdgeSplitsDecemberFromJanuaryAndMonthsAreOrderedOldestFirst() {
		List<ScoreTrends.Month> trends = ScoreTrends.of(List.of(
				reflectionAt(Instant.parse("2030-01-01T00:00:00Z"), 5, 5),
				reflectionAt(Instant.parse("2029-12-31T23:59:59Z"), 7, 7)));
		assertThat(trends).extracting(ScoreTrends.Month::month).containsExactly("2029-12", "2030-01");
	}

	@Test
	void averagesAreUnroundedPerQuestionKeyAcrossTheMonth() {
		List<ScoreTrends.Month> trends = ScoreTrends.of(List.of(
				reflectionAt(Instant.parse("2030-03-05T10:00:00Z"), 1, 3),
				reflectionAt(Instant.parse("2030-03-20T10:00:00Z"), 2, 4),
				reflectionAt(Instant.parse("2030-03-31T23:59:59Z"), 2, 4)));
		assertThat(trends).singleElement().satisfies(m -> {
			assertThat(m.averages().get("interest")).isEqualTo(5.0 / 3.0);
			assertThat(m.averages().get("values")).isEqualTo(11.0 / 3.0);
		});
	}

	@Test
	void noReflectionsGivesNoMonths() {
		assertThat(ScoreTrends.of(List.of())).isEmpty();
	}

}
