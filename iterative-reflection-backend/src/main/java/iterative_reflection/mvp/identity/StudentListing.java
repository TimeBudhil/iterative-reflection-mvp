package iterative_reflection.mvp.identity;

import java.time.Instant;

/** One row of the admin's student list (R41.1): no credentials. */
public record StudentListing(long id, String displayName, String email, Instant createdAt, StudentStatus status,
		Instant purgeAt) {
}
