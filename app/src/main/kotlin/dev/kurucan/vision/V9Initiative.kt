package dev.kurucan.vision

/** Bounded local initiative: no cloud requests, no background microphone, no invented perception. */
class V9Initiative {
    enum class Event { ARRIVAL, MUSIC, QUIET }
    private var entered=false
    private var musicBefore=false
    private var quietSince:Long?=null
    private var nextAllowed=0L
    private var musicPending=false
    private var arrivalPending=false
    private var quietDelivered=false
    fun tick(now:Long,enabled:Boolean,eligible:Boolean,music:Boolean,quiet:Boolean):Event?{
        if(!enabled){entered=false;musicBefore=music;quietSince=null;musicPending=false;arrivalPending=false;quietDelivered=false;return null}
        if(!entered){entered=true;arrivalPending=true;nextAllowed=maxOf(nextAllowed,now+8000L)}
        if(music&&!musicBefore)musicPending=true
        if(!music)musicPending=false
        musicBefore=music
        if(!quiet){quietSince=null;quietDelivered=false}
        else if(quietSince==null)quietSince=now
        if(!eligible||now<nextAllowed)return null
        val event=when{
            musicPending&&music->{musicPending=false;arrivalPending=false;Event.MUSIC}
            arrivalPending&&!music->{arrivalPending=false;Event.ARRIVAL}
            !music&&quiet&&!quietDelivered&&now-(quietSince?:now)>=180000L->{quietDelivered=true;Event.QUIET}
            else->null
        }
        if(event!=null)nextAllowed=now+120000L
        return event
    }
    companion object{
        fun text(event:Event)=when(event){
            Event.ARRIVAL->"Oi! Estou por aqui se precisar de mim."
            Event.MUSIC->"Tem música tocando! Vou entrar no ritmo."
            Event.QUIET->"Se precisar de ajuda, é só me chamar."
        }
    }
}
