package dev.kurucan.vision

/** Quiet-time scheduler. No automatic reactions to private app content. */
class MascotRoutine {
    companion object {
        const val FIRST_WAIT=18000L
        const val QUIET_MS=4000L
        const val REST_HOLD=12000L
        val activities=listOf(MascotMotion.Clip.WALK,MascotMotion.Clip.FLOOR_SIT,MascotMotion.Clip.STRETCH,MascotMotion.Clip.SLEEP)
        fun duration(clip:MascotMotion.Clip,automatic:Boolean):Long =
            MascotMotion.duration(clip)+if(automatic && clip==MascotMotion.Clip.FLOOR_SIT) REST_HOLD else 0L
        fun frame(clip:MascotMotion.Clip,t:Long,automatic:Boolean):Int {
            if(!automatic || clip!=MascotMotion.Clip.FLOOR_SIT) return MascotMotion.frame(clip,t)
            val holdStart=clip.stepMs*8+clip.holdMs
            return if(t in holdStart until holdStart+REST_HOLD) 7 else MascotMotion.frame(clip,if(t>=holdStart+REST_HOLD) t-REST_HOLD else t)
        }
    }
    private var wait=FIRST_WAIT
    private var index=0
    fun reset() { wait=FIRST_WAIT;index=0 }
    fun defer() { wait=FIRST_WAIT }
    fun tick(dt:Long,eligible:Boolean,allowed:(MascotMotion.Clip)->Boolean):MascotMotion.Clip? {
        if(!eligible) return null
        wait=(wait-dt.coerceIn(0L,100L)).coerceAtLeast(0L)
        if(wait>0L) return null
        repeat(activities.size) {
            val c=activities[index%activities.size]
            index=(index+1)%activities.size
            if(allowed(c)) { wait=24000L+index*4000L;return c }
        }
        wait=FIRST_WAIT
        return null
    }
}
