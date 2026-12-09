package iterative_reflection.mvp.counselor.internal.services;

import iterative_reflection.mvp.platform.FixedWindowCounter;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * In-memory limit on failed link attempts per student [R2.6]: fixed 15-minute windows. After
 * {@code max-failures} (default 10) failures in the current window the next attempt is refused (429).
 * Counters reset on restart.
 */
@Component
public class LinkAttemptLimiter {

	private final int maxFailures;

	private final FixedWindowCounter failures;

	LinkAttemptLimiter(Clock clock, @Value("${counselor.link-rate-limit.max-failures:10}") int maxFailures) {
		this.failures = new FixedWindowCounter(clock, Duration.ofMinutes(15));
		this.maxFailures = maxFailures;
	}

	public boolean isBlocked(long studentId) {
		return isBlocked("student:" + studentId);
	}

	public void recordFailure(long studentId) {
		recordFailure("student:" + studentId);
	}

	/** An anonymous caller (signup consent preview) is counted per client address, with the same limit. */
	public boolean isBlockedAddress(String clientIp) {
		return isBlocked("ip:" + clientIp);
	}

	public void recordAddressFailure(String clientIp) {
		recordFailure("ip:" + clientIp);
	}

	private boolean isBlocked(String key) {
		return failures.count(key) >= maxFailures;
	}

	private void recordFailure(String key) {
		failures.increment(key);
	}

}
