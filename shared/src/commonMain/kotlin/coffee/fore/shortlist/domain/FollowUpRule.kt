package coffee.fore.shortlist.domain

/**
 * A user-configurable follow-up threshold. When an application has had no
 * activity for [daysSinceLastActivity] days, the FollowUpRuleEngine (Phase 3)
 * raises a follow-up at the given [urgency].
 *
 * Persisted so thresholds are never hardcoded. Defaults seeded by the app:
 * 7 → NUDGE, 14 → SECOND_FOLLOW_UP, 21 → GHOSTED_CANDIDATE.
 */
data class FollowUpRule(
    val id: String,
    val daysSinceLastActivity: Int,
    val urgency: FollowUpUrgency,
    val enabled: Boolean = true,
)
