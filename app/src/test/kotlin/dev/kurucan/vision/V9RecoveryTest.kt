package dev.kurucan.vision
import org.junit.Test
import org.junit.Assert.*
class V9RecoveryTest {
 @Test fun emptyCaptureDoesNotCreateRecovery(){val r=V9Recovery();r.capture(null);assertNull(r.snapshot);r.clear();assertNull(r.snapshot)}
}
