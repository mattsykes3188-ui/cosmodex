package dev.kurucan.vision

/** Stable side-by-side follow targets in session-local floor coordinates. */
object V9CompanionFollow {
    fun needsMove(actor:V9Navigation.Point,viewer:V9Navigation.Point,previous:V9Navigation.Point?):Boolean {
        val distance=V9Navigation.distance(actor,viewer)
        return previous==null||V9Navigation.distance(viewer,previous)>.65f||distance>2.8f||distance<.95f
    }
    fun target(actor:V9Navigation.Point,viewer:V9Navigation.Point,forward:V9Navigation.Point,obstacles:List<V9Navigation.Obstacle>):V9Navigation.Point? {
        val fx=forward.x-viewer.x;val fz=forward.z-viewer.z
        val len=kotlin.math.hypot(fx,fz)
        if(len<.01f||!len.isFinite())return null
        val x=fx/len;val z=fz/len
        val candidates=listOf(1f,-1f).flatMap{side->listOf(1.35f,1.75f).map{offset->
            V9Navigation.bounded(V9Navigation.Point(viewer.x+x*.85f-z*side*offset,viewer.z+z*.85f+x*side*offset))
        }}
        return candidates.distinct().filter{V9Navigation.distance(it,viewer)>=1.15f&&V9Navigation.distance(it,viewer)<=2.6f}
            .sortedBy{V9Navigation.distance(actor,it)}
            .firstOrNull{V9Navigation.route(actor,it,obstacles)!=null}
    }
}
