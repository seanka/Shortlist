package coffee.fore.shortlist.domain

/**
 * Lifecycle stage of a job application, ordered as it typically progresses.
 * [OFFER], [REJECTED], and [GHOSTED] are terminal.
 *
 * Persisted by name (see the enum column adapters), so reordering constants is
 * safe but renaming them is a schema-affecting change.
 */
enum class ApplicationStatus(val displayName: String) {
    APPLIED("Applied"),
    HR_INTERVIEW("HR Interview"),
    USER_INTERVIEW("User Interview"),
    MANAGER_INTERVIEW("Manager Interview"),
    CTO_INTERVIEW("CTO Interview"),
    OFFER("Offer"),
    REJECTED("Rejected"),
    GHOSTED("Ghosted"),
}
