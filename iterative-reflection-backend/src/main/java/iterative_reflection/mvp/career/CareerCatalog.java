package iterative_reflection.mvp.career;

import java.util.List;
import java.util.Optional;

/** Public API of the career module (read-only; consumed by feed, reflection and abandon). */
public interface CareerCatalog {

	/** Any career, active or retired. */
	Optional<CareerSummary> findCareer(long careerId);

	/** Number of the last page (pages are numbered 1..n); 0 if the career has no pages or does not exist. */
	int lastPage(long careerId);

	/** The student's highest viewed page, clamped to the career's current last page; 0 if none viewed. */
	int lastViewedPage(long studentId, long careerId);

	/** Active careers ordered by the catalog default order (ties by id). */
	List<CareerSummary> activeCareersInDefaultOrder();

	/** Careers started and last page-view time per student, in one query; students with no progress are absent. */
	java.util.Map<Long, ViewActivity> viewActivityOf(java.util.Collection<Long> studentIds);

	/** The tags with these ids (unknown ids are absent), one query. */
	java.util.Map<Long, TagView> tagsByIds(java.util.Collection<Long> tagIds);

	/** The career's explore card; empty if the career doesn't exist or has none. */
	Optional<ExploreCard> exploreCard(long careerId);

	/** The explore cards of these careers, keyed by career id (careers without a card are absent), one query. */
	java.util.Map<Long, ExploreCard> exploreCards(java.util.Collection<Long> careerIds);

	/** The student's page progress per career (only careers with a viewed page), highest career id last. */
	List<PageProgress> progressOf(long studentId);

	/** Every taxonomy tag (all categories, clusters included), ordered by category then name. */
	List<TagView> allTags();

}
