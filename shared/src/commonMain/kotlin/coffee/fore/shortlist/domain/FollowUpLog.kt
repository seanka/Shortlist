package coffee.fore.shortlist.domain

data class FollowUpLog(
    val id: String,
    val applicationId: String,
    /** When the follow-up was sent, epoch milliseconds. */
    val sentAt: Long,
    val channel: FollowUpChannel,
    val message: String? = null,
    val aiGenerated: Boolean = false,
)
