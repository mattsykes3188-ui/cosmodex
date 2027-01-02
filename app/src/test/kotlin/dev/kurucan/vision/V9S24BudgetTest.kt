package dev.kurucan.vision
import org.junit.Test
import org.junit.Assert.*
class V9S24BudgetTest {
 @Test fun protectsInteractiveMonitors(){
  assertEquals(0L,V9S24Budget.interval(0,true,true,true,2,true))
  assertEquals(0L,V9S24Budget.interval(0,true,true,false,0,false))
  assertEquals(33L,V9S24Budget.interval(33,true,true,false,0,false))
  assertEquals(67L,V9S24Budget.interval(50,true,true,false,1,false))
  assertEquals(100L,V9S24Budget.interval(67,true,true,false,2,false))
  assertEquals(150L,V9S24Budget.interval(100,true,false,false,2,true))
  assertEquals(67L,V9S24Budget.interval(67,false,true,false,2,true))
 }
}
