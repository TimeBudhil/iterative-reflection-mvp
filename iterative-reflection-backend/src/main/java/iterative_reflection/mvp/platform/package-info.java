/**
 * Cross-cutting platform concerns shared by every module: HTTP security baseline (actuator lockdown, CSRF,
 * problem+json 401/403), RFC 7807 error handling, request IDs and JSON logging, and the injectable
 * {@link java.time.Clock} and {@link java.util.random.RandomGenerator} beans. Its public API is small: other modules
 * mostly depend on the JDK types it provides as beans, plus {@link iterative_reflection.mvp.platform.FixedWindowCounter}
 * (rate-limit windows) and {@link iterative_reflection.mvp.platform.MicrosecondClock} (the microsecond UTC clock the
 * {@code Clock} bean uses, for module slice tests that must supply their own).
 */
package iterative_reflection.mvp.platform;
