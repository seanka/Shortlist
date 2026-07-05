package coffee.fore.shortlist.domain

data class Recruiter(
    val id: String,
    val name: String,
    val company: String,
    val email: String? = null,
    val linkedInUrl: String? = null,
    val notes: String? = null,
)
