package dev.kurucan.vision

/** Fixed histogram: no per-frame allocations, robust against isolated stalls. */
class V9FrameStats {
    private val bins=IntArray(201)
    private var count=0
    fun add(ms:Int){bins[ms.coerceIn(0,200)]++;count++}
    fun percentile95():Int{
        if(count==0)return 0
        val target=(count*95+99)/100
        var sum=0
        for(i in bins.indices){sum+=bins[i];if(sum>=target)return i}
        return 200
    }
    fun clear(){bins.fill(0);count=0}
}
