package dev.kurucan.vision
import org.junit.Test
import org.junit.Assert.*
class V9FrameStatsTest {
 @Test fun isolatedStall(){val s=V9FrameStats();repeat(99){s.add(16)};s.add(180);assertEquals(16,s.percentile95());s.clear();assertEquals(0,s.percentile95())}
 @Test fun sustainedStutter(){val s=V9FrameStats();repeat(90){s.add(16)};repeat(10){s.add(45)};assertEquals(45,s.percentile95());val p=RenderPolicy();repeat(2){p.sample(60,80,0,0,45)};assertEquals(1f,p.scale,.001f)}
 @Test fun noUnnecessaryDowngrade(){val p=RenderPolicy();repeat(4){p.sample(59,80,0,0,16)};assertTrue(p.scale>=1.2f)}
}
