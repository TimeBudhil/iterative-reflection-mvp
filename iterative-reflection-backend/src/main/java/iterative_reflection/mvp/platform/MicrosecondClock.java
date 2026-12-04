package iterative_reflection.mvp.platform;

import java.time.Clock;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

/**
 * The application's clock: UTC, ticking in whole microseconds. The database keeps microseconds and Linux's system
 * clock has nanoseconds, so an untruncated "now" would differ from the same timestamp read back after a save.
 * Production wires it as the {@link Clock} bean; tests that boot a module slice use it to match.
 */
public final class MicrosecondClock {

	private MicrosecondClock() {
	}

	public static Clock utc() {
		return Clock.tick(Clock.systemUTC(), Duration.of(1, ChronoUnit.MICROS));
	}

}
