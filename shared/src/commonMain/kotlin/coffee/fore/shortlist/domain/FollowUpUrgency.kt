package coffee.fore.shortlist.domain

/**
 * Escalation level produced when a [FollowUpRule] threshold is crossed.
 * Consumed by the FollowUpRuleEngine in Phase 3.
 */
enum class FollowUpUrgency(val displayName: String) {
    NUDGE("Nudge"),
    SECOND_FOLLOW_UP("Second follow-up"),
    GHOSTED_CANDIDATE("Ghosted candidate"),
}
