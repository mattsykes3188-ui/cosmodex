package dev.kurucan.vision
import org.junit.Test
import org.junit.Assert.*
class V9SetupTest{
 @Test fun recommendations(){assertEquals(V9Setup.Mode.MOUSE_VR,V9Setup.recommended(true,true));assertEquals(V9Setup.Mode.GAZE_VR,V9Setup.recommended(false,true));assertEquals(V9Setup.Mode.TOUCH,V9Setup.recommended(true,false))}
 @Test fun explicitModes(){assertTrue(V9Setup.Mode.GAZE_VR.dwell);assertFalse(V9Setup.Mode.TOUCH.stereo);assertFalse(V9Setup.Mode.MOUSE_VR.dwell);assertTrue(V9Setup.Mode.values().none{it.hands})}
}
