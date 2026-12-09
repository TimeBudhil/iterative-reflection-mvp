package iterative_reflection.mvp.identity;

/** The outcome of deactivating a student: their listing row, and whether this call changed anything. */
public record StudentDeactivation(StudentListing student, boolean changed) {
}
