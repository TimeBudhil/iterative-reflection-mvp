package iterative_reflection.mvp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Throwaway: proves a red `verify` blocks a PR into main (N4.5, D31). Never merge. */
class DeliberatelyFailingTest {

    @Test
    void failsOnPurpose() {
        assertThat(1).as("deliberately failing test for the N4.5 merge-block check").isEqualTo(2);
    }
}
