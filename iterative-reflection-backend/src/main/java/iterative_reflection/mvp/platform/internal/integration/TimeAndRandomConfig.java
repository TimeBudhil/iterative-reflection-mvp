package iterative_reflection.mvp.platform.internal.integration;

import java.time.Clock;
import java.time.Duration;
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

	/**
	 * UTC, ticking in whole microseconds: the database keeps microseconds, and Linux's system clock has nanoseconds,
	 * so an untruncated "now" would differ from the same timestamp read back after a save.
	 */
	@Bean
	Clock clock() {
		return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000));
	}

	@Bean
	RandomGenerator randomGenerator(@Value("${platform.random.seed:#{null}}") Long seed) {
		return seed == null ? new Random() : new Random(seed);
	}

}
