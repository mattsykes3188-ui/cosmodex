package dev.kurucan.vision

/** Session-only recovery snapshot. Never relaunch applications without explicit confirmation. */
class V9Recovery {
    var snapshot:WorkspaceSnapshot?=null
        private set
    fun capture(candidate:WorkspaceSnapshot?){
        if(candidate!=null&&candidate.valid())snapshot=candidate
    }
    fun clear(){snapshot=null}
}
