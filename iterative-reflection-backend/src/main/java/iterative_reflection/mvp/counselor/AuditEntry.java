package iterative_reflection.mvp.counselor;

import java.time.Instant;

/** One counselor detail read. {@code studentId} is null for a purged student (the deleted-student placeholder, R41.4). {@code outcome} is ALLOWED or DENIED; {@code at} is a UTC instant. */
public record AuditEntry(long id, long counselorId, Long studentId, String outcome, Instant at) {
}
