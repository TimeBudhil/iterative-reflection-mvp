package iterative_reflection.mvp.feed;

import java.time.Instant;

/** One explore swipe: {@code direction} is INTERESTED or NOT_FOR_ME. */
public record SwipeRecord(long careerId, String careerTitle, String direction, Instant swipedAt) {
}
