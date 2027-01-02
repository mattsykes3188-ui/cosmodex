package dev.kurucan.vision

/** Battery-aware cap, independent of the stronger thermal and memory safeguards. */
object V9BatteryPolicy {
    fun active(enabled:Boolean,percent:Int,charging:Boolean,systemSaver:Boolean,previous:Boolean):Boolean {
        if(!enabled)return false
        if(systemSaver)return true
        if(charging||percent !in 0..100)return false
        return percent <= if(previous)25 else 20
    }
    fun renderMode(requested:Int,saving:Boolean)=if(saving)2 else requested
    fun rain(intensity:Float,saving:Boolean)=if(saving)0f else intensity
}
