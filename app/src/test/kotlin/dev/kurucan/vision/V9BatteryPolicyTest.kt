package dev.kurucan.vision
import org.junit.Test
import org.junit.Assert.*
class V9BatteryPolicyTest{
 @Test fun lowChargeHysteresis(){
  assertTrue(V9BatteryPolicy.active(true,20,false,false,false))
  assertFalse(V9BatteryPolicy.active(true,21,false,false,false))
  assertTrue(V9BatteryPolicy.active(true,25,false,false,true))
  assertFalse(V9BatteryPolicy.active(true,26,false,false,true))
  assertFalse(V9BatteryPolicy.active(true,10,true,false,true))
  assertFalse(V9BatteryPolicy.active(true,-1,false,false,true))
 }
 @Test fun respectsSystemAndUser(){
  assertTrue(V9BatteryPolicy.active(true,80,true,true,false))
  assertFalse(V9BatteryPolicy.active(false,5,false,true,true))
  assertEquals(2,V9BatteryPolicy.renderMode(1,true))
  assertEquals(1,V9BatteryPolicy.renderMode(1,false))
  assertEquals(0f,V9BatteryPolicy.rain(1f,true),0f)
 }
}
