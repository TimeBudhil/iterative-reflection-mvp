package iterative_reflection.mvp.feed;

/** Published inside the swipe's transaction, after the swipe and its nudge are written [R12.3]. */
public record CareerSwiped(long studentId, long careerId) {
}
