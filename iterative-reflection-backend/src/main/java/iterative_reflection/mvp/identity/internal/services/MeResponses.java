package iterative_reflection.mvp.identity.internal.services;

import iterative_reflection.mvp.identity.ExploreUnlockProvider;
import iterative_reflection.mvp.identity.IntakePromptProvider;
import iterative_reflection.mvp.identity.Role;
import iterative_reflection.mvp.identity.UserSummary;
import iterative_reflection.mvp.identity.internal.dto.MeResponse;
import org.springframework.stereotype.Component;

/**
 * Builds {@link MeResponse}s, asking the intake module (through {@link IntakePromptProvider}) for the prompt flag and
 * the feed module (through {@link ExploreUnlockProvider}) for the explore state; non-students get 0 and false [D54].
 */
@Component
public class MeResponses {

	private final IntakePromptProvider intakePrompt;

	private final ExploreUnlockProvider explore;

	MeResponses(IntakePromptProvider intakePrompt, ExploreUnlockProvider explore) {
		this.intakePrompt = intakePrompt;
		this.explore = explore;
	}

	public MeResponse of(UserSummary u) {
		boolean student = u.role() == Role.STUDENT;
		return MeResponse.of(u, student && intakePrompt.intakePromptDue(u.id()),
				student ? explore.swipeCount(u.id()) : 0, student && explore.exploreUnlocked(u.id()));
	}

}
