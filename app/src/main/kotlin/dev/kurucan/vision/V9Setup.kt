package dev.kurucan.vision

/** Explicit presets: input and display preferences only. No permissions or system changes. */
object V9Setup {
    enum class Mode(val title:String,val stereo:Boolean,val hands:Boolean,val dwell:Boolean){
        MOUSE_VR("Óculos VR + mouse",true,false,false),
        GAZE_VR("Óculos VR + olhar",true,false,true),
        TOUCH("Celular + toque",false,false,false)
    }
    fun recommended(mouse:Boolean,stereo:Boolean)=if(!stereo)Mode.TOUCH else if(mouse)Mode.MOUSE_VR else Mode.GAZE_VR
}
