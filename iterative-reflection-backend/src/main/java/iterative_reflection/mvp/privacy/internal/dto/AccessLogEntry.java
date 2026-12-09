package iterative_reflection.mvp.privacy.internal.dto;

import java.time.Instant;

/** One counselor view of the student's data: {@code outcome} is ALLOWED or DENIED; {@code at} is a UTC instant. */
public record AccessLogEntry(String counselorName, String outcome, Instant at) {
}
