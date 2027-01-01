package dev.kurucan.vision
import org.junit.Test
import org.junit.Assert.*
class V9WakeSessionTest {
 @Test fun boundedSessions(){assertEquals(60000L,WakePhrase.sessionMs(false));assertEquals(180000L,WakePhrase.sessionMs(true));assertEquals(4,WakePhrase.maxAttempts(false));assertEquals(12,WakePhrase.maxAttempts(true))}
}
