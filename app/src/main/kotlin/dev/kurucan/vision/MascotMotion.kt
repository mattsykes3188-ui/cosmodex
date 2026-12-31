package dev.kurucan.vision

object MascotMotion {
    const val WIDTH=320
    const val HEIGHT=576
    const val FRAMES=8
    enum class Clip(val title:String,val stepMs:Long,val holdMs:Long,val reverse:Boolean) {
        SIT("Sentar",200,2400,true),
        CHEER("Comemorar",170,600,false),
        STRETCH("Alongar",240,500,false),
        SLEEP("Bocejar",250,2500,true),
        GREET("Saudar",180,350,false)
    }
    fun duration(c:Clip)=c.stepMs*FRAMES+c.holdMs+if(c.reverse) c.stepMs*(FRAMES-1) else 0L
    fun frame(c:Clip,elapsed:Long):Int {
        val t=elapsed.coerceAtLeast(0L)
        if(t>=duration(c)) return 0
        val forward=c.stepMs*FRAMES
        if(t<forward) return (t/c.stepMs).toInt()
        if(t<forward+c.holdMs || !c.reverse) return FRAMES-1
        return (FRAMES-2-((t-forward-c.holdMs)/c.stepMs).toInt()).coerceIn(0,FRAMES-1)
    }
}
