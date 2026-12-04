package iterative_reflection.mvp.feed.internal.services;

import iterative_reflection.mvp.reflection.ReflectionReader;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Component;

/** The careers a student reflected on or abandoned: out of the Explore deck and not swipeable [R12.2, D53]. */
@Component
class ReflectedOrAbandoned {

	private final ReflectionReader reflections;

	private final AbandonService abandons;

	ReflectedOrAbandoned(ReflectionReader reflections, AbandonService abandons) {
		this.reflections = reflections;
		this.abandons = abandons;
	}

	Set<Long> of(long studentId) {
		Set<Long> ids = new HashSet<>(reflections.reflectedCareerIds(studentId));
		ids.addAll(abandons.abandonCounts(studentId).keySet());
		return ids;
	}

}
