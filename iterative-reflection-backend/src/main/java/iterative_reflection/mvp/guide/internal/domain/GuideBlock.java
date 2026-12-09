package iterative_reflection.mvp.guide.internal.domain;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Same shape as an experience block: {@code text} for TEXT blocks, {@code url} (and optional {@code label}) else. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GuideBlock(String type, String text, String url, String label) {
}
