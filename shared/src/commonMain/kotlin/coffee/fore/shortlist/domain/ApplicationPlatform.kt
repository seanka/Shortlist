package coffee.fore.shortlist.domain

/** Where an application was submitted. */
enum class ApplicationPlatform(val displayName: String) {
    LINKEDIN("LinkedIn"),
    GLASSDOOR("Glassdoor"),
    REFERRAL("Referral"),
    COMPANY_WEBSITE("Company Website"),
    OTHER("Other"),
}
