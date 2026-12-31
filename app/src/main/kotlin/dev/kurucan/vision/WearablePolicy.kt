package dev.kurucan.vision

object WearablePolicy {
    fun duration(maxTurns: Int): Long = if (maxTurns > 1) 180_000L else 90_000L
    fun canContinue(turns: Int, maxTurns: Int, now: Long, deadline: Long): Boolean =
        turns in 1 until maxTurns.coerceIn(1, 3) && deadline - now >= 18_000L
}
