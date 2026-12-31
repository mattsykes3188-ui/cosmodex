package dev.kurucan.vision

/** Lightweight spatial shell palette. Fresh arrays because elements animate their own colors. */
object SpatialStyle {
    fun surface()=floatArrayOf(.035f,.052f,.075f,.98f)
    fun control()=floatArrayOf(.085f,.12f,.16f,.94f)
    fun selected()=floatArrayOf(.10f,.30f,.43f,1f)
    fun accent()=floatArrayOf(.35f,.76f,.96f,1f)
    fun muted()=floatArrayOf(.43f,.53f,.62f,.9f)
    const val MENU_PAGE=5
    fun pages(count:Int)=((count.coerceAtLeast(1)+MENU_PAGE-1)/MENU_PAGE)
    fun range(count:Int,page:Int):IntRange {
        val start=page.coerceIn(0,pages(count)-1)*MENU_PAGE
        return start until minOf(count,start+MENU_PAGE)
    }
}
