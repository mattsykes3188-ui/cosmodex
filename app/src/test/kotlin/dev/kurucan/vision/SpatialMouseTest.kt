package dev.kurucan.vision

import org.junit.Assert.*
import org.junit.Test

class SpatialMouseTest {
    @Test fun edgesAndRelativeMovement() {
        val m = SpatialMouse()
        assertFalse(m.update(0f,0f,false,false,0,2400,1080,true).press)
        assertFalse(m.active)
        m.update(1200f,540f,false,true,0,2400,1080,true)
        assertTrue(m.active)
        assertEquals(0f,m.x,.001f)
        assertTrue(m.update(0f,0f,true,false,1,2400,1080,true).press)
        assertFalse(m.update(0f,0f,true,false,1,2400,1080,true).press)
        m.update(100f,-100f,true,true,1,2400,1080,true)
        assertTrue(m.x > 0 && m.y > 0)
        assertTrue(m.update(0f,0f,true,false,0,2400,1080,true).release)
        assertTrue(m.update(0f,0f,true,false,2,2400,1080,true).home)
        assertFalse(m.update(0f,0f,true,false,2,2400,1080,true).home)
        assertTrue(m.update(0f,0f,true,false,4,2400,1080,true).hands)
        m.clear()
        assertFalse(m.active)
    }
    @Test fun limitsAndFallback() {
        val m=SpatialMouse()
        m.update(99999f,-99999f,true,true,0,2400,1080,true)
        assertEquals(.92f,m.x,.001f)
        assertEquals(.78f,m.y,.001f)
        m.update(0f,1080f,false,true,0,2400,1080,true)
        assertEquals(-.92f,m.x,.001f)
        assertEquals(-.78f,m.y,.001f)
    }
}
