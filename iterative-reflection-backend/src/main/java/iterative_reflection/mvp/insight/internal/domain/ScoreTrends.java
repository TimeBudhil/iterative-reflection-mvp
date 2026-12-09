package iterative_reflection.mvp.insight.internal.domain;

import iterative_reflection.mvp.reflection.ReflectionRecord;
import java.time.ZoneOffset;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Per-dimension average score by UTC calendar month of each reflection's {@code updatedAt}, from current versions,
 * grouped by question key and left unrounded [D104].
 */
public final class ScoreTrends {

	private ScoreTrends() {
	}

	/** One month ({@code yyyy-MM}) with the average score per question key. */
	public record Month(String month, Map<String, Double> averages) {
	}

	/** Months oldest first. */
	public static List<Month> of(List<ReflectionRecord> reflections) {
		Map<YearMonth, Map<String, double[]>> sums = new TreeMap<>();
		for (ReflectionRecord r : reflections) {
			YearMonth month = YearMonth.from(r.updatedAt().atZone(ZoneOffset.UTC));
			Map<String, double[]> byKey = sums.computeIfAbsent(month, m -> new LinkedHashMap<>());
			for (ReflectionRecord.Answer a : r.answers()) {
				double[] sumAndCount = byKey.computeIfAbsent(a.key(), k -> new double[2]);
				sumAndCount[0] += a.score();
				sumAndCount[1]++;
			}
		}
		List<Month> months = new ArrayList<>();
		sums.forEach((month, byKey) -> {
			Map<String, Double> averages = new LinkedHashMap<>();
			byKey.forEach((key, sc) -> averages.put(key, sc[0] / sc[1]));
			months.add(new Month(month.toString(), averages));
		});
		return months;
	}

}
