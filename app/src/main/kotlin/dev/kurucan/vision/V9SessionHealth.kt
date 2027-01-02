package dev.kurucan.vision

/** Local diagnostic suggestions, never automatically change user settings. */
object V9SessionHealth {
    fun advice(heat:Int,lowMemory:Boolean,batterySaving:Boolean,connected:Boolean,fps:Int,p95:Int):String=when{
        heat>=2->"Temperatura alta · interrompa a sessão e deixe esfriar"
        heat==1->"Temperatura elevada · reduza a carga"
        lowMemory->"RAM baixa · feche aplicativos dispensáveis"
        !connected->"Shizuku desconectado · reconecte antes de abrir apps"
        batterySaving->"Economia de bateria ativa"
        fps<=0->"Aguardando medição"
        fps<52||p95>35->"Fluidez reduzida · experimente o perfil econômico"
        else->"Nenhum alerta nos indicadores atuais"
    }
}
