package dev.kurucan.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONObject

/** Bundled V9 sprites, already aligned to a shared floor pivot. GL-thread texture cache. */
class V9Library(private val context:Context){
    private val dir="minerva_v9"
    val clips:Map<String,V9Clip> = runCatching {
        val json=JSONObject(context.assets.open("$dir/manifest.json").bufferedReader().use{it.readText()})
        val data=json.getJSONObject("clips")
        data.keys().asSequence().associateWith { id ->
            require(id.matches(Regex("[a-z0-9_]+")))
            val v=data.getJSONObject(id)
            V9Clip(id,v.getString("name"),v.getString("category"),v.getString("mode"),v.getString("kind"),v.getDouble("fps").toFloat().coerceIn(1f,12f))
        }
    }.getOrDefault(emptyMap())
    var available=clips.containsKey("idle")&&clips.containsKey("sit_floor");private set
    private var idle=intArrayOf()
    private var active=intArrayOf()
    private var loaded=""
    private fun load(id:String):IntArray{
        val ids=mutableListOf<Int>()
        return try {
            val atlas=context.assets.open("$dir/atlases/$id.webp").use{BitmapFactory.decodeStream(it)}?:return intArrayOf()
            try{
                val w=V9LibraryGeometry.CELL_W;val h=V9LibraryGeometry.CELL_H
                require(atlas.width==w*4&&atlas.height==h*2)
                for(i in 0..7){
                    val cell=Bitmap.createBitmap(atlas,i%4*w,i/4*h,w,h)
                    try{ids.add(Gl.texture(cell))}finally{cell.recycle()}
                }
            }finally{atlas.recycle()}
            ids.toIntArray()
        }catch(e:Exception){ids.forEach(Gl::delete);intArrayOf()}
    }
    fun texture(id:String,frame:Int):Int{
        if(!available)return 0
        if(idle.isEmpty()){idle=load("idle");if(idle.isEmpty()){available=false;return 0}}
        if(id=="idle"||id !in clips)return idle[frame.coerceIn(0,7)]
        if(loaded!=id){
            val next=load(id)
            if(next.isEmpty())return idle[frame.coerceIn(0,7)]
            active.forEach(Gl::delete);active=next;loaded=id
        }
        return active.getOrElse(frame.coerceIn(0,7)){idle[0]}
    }
}
