package dev.kurucan.vision

/** Explicit events from recognizer, assistant request and TTS, not inferred audio. */
object V9Conversation {
    enum class State { IDLE, LISTENING, THINKING, SPEAKING }
    fun clip(state:State):String?=when(state){
        State.IDLE->null
        State.LISTENING,State.THINKING->"think"
        State.SPEAKING->"talk"
    }
}
