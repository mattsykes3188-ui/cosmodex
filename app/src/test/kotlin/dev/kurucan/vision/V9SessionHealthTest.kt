package dev.kurucan.vision
import org.junit.Test
import org.junit.Assert.*
class V9SessionHealthTest{
 @Test fun heatHasPriority(){assertTrue(V9SessionHealth.advice(2,true,true,false,30,80).startsWith("Temperatura alta"))}
 @Test fun missingDataNotHealthy(){assertEquals("Aguardando medição",V9SessionHealth.advice(0,false,false,true,0,0))}
 @Test fun diagnosesStutter(){assertTrue(V9SessionHealth.advice(0,false,false,true,60,45).startsWith("Fluidez reduzida"))}
 @Test fun healthySample(){assertEquals("Nenhum alerta nos indicadores atuais",V9SessionHealth.advice(0,false,false,true,60,16))}
}
