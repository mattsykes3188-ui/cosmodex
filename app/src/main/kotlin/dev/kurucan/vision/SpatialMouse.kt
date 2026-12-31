package dev.kurucan.vision

/** GL-thread cursor model. Android button masks: primary 1, secondary 2, tertiary 4. */
class SpatialMouse {
    var active = false; private set
    var x = 0f; private set
    var y = 0f; private set
    private var buttons = 0
    val primaryDown get() = buttons and 1 != 0
    val secondaryDown get() = buttons and 2 != 0
    data class Edges(val press: Boolean, val release: Boolean, val home: Boolean, val hands: Boolean)

    fun update(px: Float, py: Float, relative: Boolean, move: Boolean, mask: Int,
               width: Int, height: Int, stereo: Boolean, scroll: Boolean = false): Edges {
        if (!active && !move && mask == 0 && !scroll) return Edges(false,false,false,false)
        active = true
        val w = width.coerceAtLeast(1).toFloat()
        val h = height.coerceAtLeast(1).toFloat()
        val boundX = if (stereo) 0.92f else 0.65f * w/h
        val boundY = if (stereo) 0.78f else 0.65f
        if (move && px.isFinite() && py.isFinite()) {
            if (relative) {
                x = (x + px/h*1.7f).coerceIn(-boundX,boundX)
                y = (y - py/h*1.7f).coerceIn(-boundY,boundY)
            } else {
                x = ((px/w*2f-1f)*boundX).coerceIn(-boundX,boundX)
                y = ((1f-py/h*2f)*boundY).coerceIn(-boundY,boundY)
            }
        }
        val rising = mask and buttons.inv()
        val falling = buttons and mask.inv()
        buttons = mask and 7
        return Edges(rising and 1 != 0, falling and 1 != 0, rising and 2 != 0, rising and 4 != 0)
    }
    fun releaseButtons() { buttons = 0 }
    fun clear() { active=false; buttons=0; x=0f; y=0f }
}
