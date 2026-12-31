package dev.kurucan.vision

object WorldCatalog {
    const val BEACH = 0
    const val CAMERA = 3
    const val CINEMA = 5
    val virtual = listOf(BEACH, CINEMA)
    fun normalize(id: Int) = if (id == CAMERA || id == CINEMA) id else BEACH
}
