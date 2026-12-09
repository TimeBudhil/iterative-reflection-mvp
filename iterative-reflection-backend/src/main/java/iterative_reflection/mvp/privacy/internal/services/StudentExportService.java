package iterative_reflection.mvp.privacy.internal.services;

import iterative_reflection.mvp.career.CareerCatalog;
import iterative_reflection.mvp.career.TagView;
import iterative_reflection.mvp.counselor.CounselorService;
import iterative_reflection.mvp.feed.FeedService;
import iterative_reflection.mvp.identity.UserService;
import iterative_reflection.mvp.intake.IntakeReader;
import iterative_reflection.mvp.privacy.internal.dto.StudentExport;
import iterative_reflection.mvp.reflection.ReflectionReader;
import java.time.Clock;
import java.time.Instant;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

/** Assembles a student's own export from the owning modules' public APIs [R40.3, D121]. */
@Service
public class StudentExportService {

	private final UserService users;

	private final CounselorService counselors;

	private final ReflectionReader reflections;

	private final IntakeReader intake;

	private final FeedService feed;

	private final CareerCatalog catalog;

	private final Clock clock;

	StudentExportService(UserService users, CounselorService counselors, ReflectionReader reflections,
			IntakeReader intake, FeedService feed, CareerCatalog catalog, Clock clock) {
		this.users = users;
		this.counselors = counselors;
		this.reflections = reflections;
		this.intake = intake;
		this.feed = feed;
		this.catalog = catalog;
		this.clock = clock;
	}

	@Transactional(readOnly = true)
	public StudentExport exportOf(long studentId) {
		return exportOf(studentId, true);
	}

	/** The counselor's copy: the same file without swipes, which stay private to the student [D100]. */
	@Transactional(readOnly = true)
	public StudentExport exportForCounselor(long studentId) {
		return exportOf(studentId, false);
	}

	private StudentExport exportOf(long studentId, boolean withSwipes) {
		var user = users.findById(studentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		return new StudentExport(Instant.now(clock),
				new StudentExport.Profile(user.id(), user.email(), user.displayName(), user.role().name()),
				counselors.linksOf(studentId, PageRequest.of(0, Integer.MAX_VALUE)).getContent().stream()
						.map(l -> new StudentExport.CounselorLink(l.displayName(), l.linkedAt())).toList(),
				reflections.historyOf(studentId),
				intake.findIntake(studentId)
						.map(i -> new StudentExport.Intake(i.submittedAt(), i.updatedAt(),
								i.answers().stream().map(a -> new StudentExport.IntakeAnswer(a.key(), a.prompt(),
										a.type(), a.text(), a.tags().stream().map(TagView::name).toList())).toList()))
						.orElse(null),
				!withSwipes ? null
						: feed.swipesOf(studentId).stream().map(s -> new StudentExport.Swipe(s.careerId(),
								s.careerTitle(), s.direction(), s.swipedAt())).toList(),
				feed.abandonedCareers(studentId).stream().map(a -> new StudentExport.Abandon(a.careerId(), a.title(),
						a.lastViewedPage(), a.abandonCount(), a.abandonedAt())).toList(),
				catalog.progressOf(studentId).stream().map(p -> new StudentExport.Progress(p.careerId(),
						p.careerTitle(), p.lastViewedPage(), p.updatedAt())).toList());
	}

}
