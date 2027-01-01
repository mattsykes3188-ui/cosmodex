package dev.kurucan.vision

/** Disambiguates a single mouse tap from a double tap without swallowing drags. */
class V9DirectInteraction {
    enum class Action { NONE, MENU, AFFECTION }
    private var pendingAt:Long?=null
    private var x=0f
    private var y=0f
    private var nextAffection=0
    fun tap(now:Long,u:Float,v:Float):Action{
        val previous=pendingAt
        if(previous!=null&&now-previous in 0L..280L&&kotlin.math.hypot(u-x,v-y)<=.24f){
            cancel();return Action.AFFECTION
        }
        pendingAt=now;x=u;y=v
        return Action.NONE
    }
    fun tick(now:Long,eligible:Boolean):Action{
        if(!eligible){cancel();return Action.NONE}
        val start=pendingAt?:return Action.NONE
        if(now-start<280L)return Action.NONE
        cancel();return Action.MENU
    }
    fun cancel(){pendingAt=null}
    fun affection(available:Set<String>):String?{
        val ids=listOf("heart","hug","kiss","love").filter{it in available}
        if(ids.isEmpty())return null
        return ids[nextAffection++%ids.size]
    }
}
