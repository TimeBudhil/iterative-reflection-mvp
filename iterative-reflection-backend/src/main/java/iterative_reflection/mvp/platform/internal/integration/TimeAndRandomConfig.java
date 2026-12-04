package iterative_reflection.mvp.platform.internal.integration;

import iterative_reflection.mvp.platform.MicrosecondClock;
import java.time.Clock;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Injectable time and randomness. Code that needs "now" injects {@link Clock}; code that needs randomness (the feed's
 * exploration slot) injects {@link RandomGenerator}. Tests replace either with a {@code @Primary} bean, or seed the
 * random source with {@code platform.random.seed}.
 */
@Configuration(proxyBeanMethods = false)
public class TimeAndRandomConfig {

	/** UTC in whole microseconds, the precision the database keeps (see {@link MicrosecondClock}). */
	@Bean
	Clock clock() {
		return MicrosecondClock.utc();
	}

	@Bean
	RandomGenerator randomGenerator(@Value("${platform.random.seed:#{null}}") Long seed) {
		return seed == null ? new Random() : new Random(seed);
	}

}
