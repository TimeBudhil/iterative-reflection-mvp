package iterative_reflection.mvp.guide.internal.services;

import iterative_reflection.mvp.guide.internal.domain.GuideValidator;
import iterative_reflection.mvp.guide.internal.repository.GuideSnapshotRepository;
import java.util.List;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.stereotype.Service;

/** Validates the stored guides over any connection (so it also runs from the Flyway callback). */
@Service
public class GuideValidation {

	private final GuideSnapshotRepository snapshots;

	private final GuideValidator validator;

	GuideValidation(GuideSnapshotRepository snapshots, GuideValidator validator) {
		this.snapshots = snapshots;
		this.validator = validator;
	}

	/** @return human-readable violations, empty when every guide is valid */
	public List<String> validate(JdbcOperations jdbc) {
		return validator.validate(snapshots.load(jdbc));
	}

}
