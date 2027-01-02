package dev.kurucan.vision

/** Extra acquisition budget for the S24 profile, never throttles an interactive monitor. */
object V9S24Budget {
    fun interval(base:Long,tuned:Boolean,visible:Boolean,priority:Boolean,heat:Int,saving:Boolean):Long {
        if(!tuned||priority||base==0L)return base
        val floor=when{
            !visible&&(heat>=1||saving)->150L
            !visible->100L
            heat>=2->100L
            heat==1||saving->67L
            else->33L
        }
        return maxOf(base,floor)
    }
}
