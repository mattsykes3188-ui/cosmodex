package dev.kurucan.vision

/** Explicit events from recognizer, assistant request and TTS, not inferred audio. */
object V9Conversation {
    enum class State { IDLE, LISTENING, THINKING, SPEAKING }
    fun gesture(expression:String):List<String> = when(expression){
        "happy"->listOf("success","heart","wave")
        "curious","concerned"->listOf("think")
        "shy"->listOf("shy")
        "greeting"->listOf("wave","rc28_aceno")
        else->emptyList()
    }
    fun clip(state:State):String?=when(state){
        State.IDLE->null
        State.LISTENING->"think"
        State.THINKING->"think"
        State.SPEAKING->"talk"
    }
}
