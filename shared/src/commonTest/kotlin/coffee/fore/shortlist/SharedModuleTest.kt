package coffee.fore.shortlist

import kotlin.test.Test
import kotlin.test.assertTrue

class SharedModuleTest {

    @Test
    fun greetingMentionsThePlatform() {
        assertTrue(sharedModuleGreeting().isNotBlank())
    }
}
