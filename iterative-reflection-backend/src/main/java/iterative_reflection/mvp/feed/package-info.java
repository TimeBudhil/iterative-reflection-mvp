/**
 * Feed: the stored in-progress card per student, candidate pool, card picking, the exhausted state, and the 409 guard
 * that blocks opening a career other than the in-progress one. Public API: {@link iterative_reflection.mvp.feed.FeedService},
 * {@link iterative_reflection.mvp.feed.FeedCard} and {@link iterative_reflection.mvp.feed.ExploreUnlockReader}
 * (an aggregate unlock count for the admin's pilot metrics). Implements identity's {@code ExploreUnlockProvider} for {@code GET /api/me}. Depends on career and reflection (never the reverse).
 */
package iterative_reflection.mvp.feed;
