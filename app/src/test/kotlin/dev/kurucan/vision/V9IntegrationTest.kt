package dev.kurucan.vision

import org.junit.Assert.*
import org.junit.Test

class V9IntegrationTest {
    private fun monitor(id:String,slot:Int)=SavedMonitor(
        WindowPlacement(id,0f,0f,2f,720,1200,1f,false),slot,1f,0f,0f)

    @Test fun recoveryKeepsValidLayoutAndReservesSlots(){
        val saved=WorkspaceSnapshot(listOf(monitor("a/A",2),monitor("b/B",1)),2)
        val recovery=V9Recovery()
        assertTrue(saved.valid())
        recovery.capture(saved)
        recovery.capture(WorkspaceSnapshot(listOf(monitor("a/A",1),monitor("b/B",1))))
        assertEquals(saved,recovery.snapshot)
        val snapshot=checkNotNull(recovery.snapshot)
        assertFalse(snapshot.canRestore(setOf("a/A"),emptySet()))
        assertTrue(snapshot.canRestore(setOf("a/A","b/B","c/C"),setOf("c/C")))
        assertEquals(mapOf("a/A" to 2,"b/B" to 1,"c/C" to 3),WorkspaceSlots.assign(snapshot,mapOf("c/C" to 1)))
        recovery.clear()
        assertNull(recovery.snapshot)
    }

    @Test fun energyHeatAndMemoryPoliciesCompose(){
        val saving=V9BatteryPolicy.active(true,19,false,false,false)
        val mode=V9BatteryPolicy.renderMode(1,saving)
        val render=RenderPolicy()
        render.tune(true)
        render.memory(true)
        repeat(20){render.sample(60,16,mode,2,16)}
        assertEquals(.70f,render.scale,.001f)
        assertEquals(2,V9SpriteBudget.sample(2,true))
        assertEquals(0f,V9BatteryPolicy.rain(1f,saving),0f)
        val secondary=MonitorBudget.intervalMs(true,true,false,2,true)
        assertEquals(100L,V9S24Budget.interval(secondary,true,true,false,2,saving))
        val priority=MonitorBudget.intervalMs(true,true,true,2,true)
        assertEquals(0L,V9S24Budget.interval(priority,true,true,true,2,saving))
    }

    @Test fun voiceSetupAndWorldCatalog(){
        assertEquals(V9Setup.Mode.MOUSE_VR,V9Setup.recommended(true,true))
        assertEquals(V9Setup.Mode.TOUCH,V9Setup.recommended(false,false))
        assertTrue(WorldCatalog.LOFT in WorldCatalog.virtual)
        assertNotNull(WakePhrase.command("Minerva, mudar para o loft"))
        assertNull(WakePhrase.command("Minerva, não salve minha sessão"))
    }
}
