package dev.kurucan.vision
import org.junit.Assert.*
import org.junit.Test
class V9MenuStyleTest{
 @Test fun separatePalettes(){
  assertTrue(SpatialStyle.companionMenu("MINERVA · Destinos"))
  assertFalse(SpatialStyle.companionMenu("SISTEMA"))
  assertTrue(SpatialStyle.menuAccent(true)[1]>SpatialStyle.menuAccent(true)[2])
  assertArrayEquals(SpatialStyle.accent(),SpatialStyle.menuAccent(false),0f)
  assertArrayEquals(SpatialStyle.selected(),SpatialStyle.menuControl(false,true),0f)
 }
 @Test fun selectedContrast(){assertTrue(SpatialStyle.menuControl(true,true)[1]>SpatialStyle.menuControl(true,false)[1]);assertNotSame(SpatialStyle.menuSurface(true),SpatialStyle.menuSurface(true))}
}
