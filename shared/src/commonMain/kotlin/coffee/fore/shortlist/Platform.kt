package coffee.fore.shortlist

/**
 * Platform identity, provided per-target through the Kotlin `expect`/`actual`
 * mechanism. This is the canonical example of the pattern the project uses for
 * platform-specific capabilities (secure storage, notification scheduling, …).
 */
expect class Platform() {
    val name: String
}

/**
 * Smoke-test entry point. Both the Android and iOS apps call this during
 * scaffolding to confirm the shared module is correctly linked.
 */
fun sharedModuleGreeting(): String =
    "Shortlist shared module running on ${Platform().name}"
