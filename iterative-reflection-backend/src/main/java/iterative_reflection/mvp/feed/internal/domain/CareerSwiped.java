package iterative_reflection.mvp.feed.internal.domain;

/**
 * Published inside the swipe's transaction, after the swipe and its nudge are written [R12.3]. It has no production
 * listener and is deliberately not public API [D42]: it exists as a seam so a test can listen, fail the transaction
 * after the writes and prove the swipe, its nudge and the unlock roll back together.
 */
public record CareerSwiped(long studentId, long careerId) {
}
