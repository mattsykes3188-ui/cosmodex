package dev.kurucan.vision

/** Lightweight spatial shell palette. Fresh arrays because elements animate their own colors. */
object SpatialStyle {
    fun surface()=floatArrayOf(.055f,.070f,.088f,.985f)
    fun inset()=floatArrayOf(.038f,.050f,.066f,.98f)
    fun separator()=floatArrayOf(.22f,.29f,.35f,.55f)
    fun chromeVisible(active:Boolean,held:Boolean)=active || held
    fun control()=floatArrayOf(.095f,.122f,.150f,.97f)
    fun selected()=floatArrayOf(.115f,.285f,.37f,1f)
    fun accent()=floatArrayOf(.35f,.76f,.96f,1f)
    fun muted()=floatArrayOf(.43f,.53f,.62f,.9f)
    const val MENU_PAGE=5
    fun pages(count:Int)=((count.coerceAtLeast(1)+MENU_PAGE-1)/MENU_PAGE)
    fun range(count:Int,page:Int):IntRange {
        val start=page.coerceIn(0,pages(count)-1)*MENU_PAGE
        return start until minOf(count,start+MENU_PAGE)
    }
}
