package iterative_reflection.mvp.feed;

import java.util.Collection;

/** Aggregate read of the Explore unlock for the admin's pilot metrics [R9.7, D42]: a count, never per-student data. */
public interface ExploreUnlockReader {

	/** How many of the given students are unlocked [D40, D52]; one set-based read. */
	long countUnlocked(Collection<Long> studentIds);

}
