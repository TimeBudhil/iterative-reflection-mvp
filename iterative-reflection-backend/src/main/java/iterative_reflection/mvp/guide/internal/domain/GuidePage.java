package iterative_reflection.mvp.guide.internal.domain;

import java.util.List;

/** One page of a guide with its blocks in order. */
public record GuidePage(int number, String title, List<GuideBlock> blocks) {
}
