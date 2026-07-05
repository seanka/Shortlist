package coffee.fore.shortlist.domain

data class JobApplication(
    val id: String,
    val companyName: String,
    val roleName: String,
    val platform: ApplicationPlatform,
    /** When the application was submitted, epoch milliseconds. */
    val appliedAt: Long,
    val status: ApplicationStatus,
    val recruiterId: String? = null,
    val jobDescriptionUrl: String? = null,
    val notes: String? = null,
    val followUpCount: Int = 0,
    /** Last follow-up timestamp, epoch milliseconds; null if none sent yet. */
    val lastFollowUpAt: Long? = null,
)
