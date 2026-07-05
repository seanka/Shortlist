package coffee.fore.shortlist.domain

/** Medium used to send a follow-up. */
enum class FollowUpChannel(val displayName: String) {
    EMAIL("Email"),
    LINKEDIN("LinkedIn"),
    PHONE("Phone"),
}
