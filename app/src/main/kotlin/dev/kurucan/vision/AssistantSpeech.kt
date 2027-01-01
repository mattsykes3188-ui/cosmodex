package dev.kurucan.vision

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/** Foreground-only playback. Uses only voices advertised as offline by the installed TTS engine.
 * All public methods are called on the main thread. */
class AssistantSpeech(context: Context, private val feedback: (String) -> Unit, private val speaking: (Boolean) -> Unit = {}) {
    private val main = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var ready = false
    private var closed = false
    private var initializationFailed = false
    private var serial=0L
    private var activeId:String?=null
    private fun event(id:String?,active:Boolean){main.post{if(!closed&&id!=null&&id==activeId){if(!active)activeId=null;speaking(active)}}}

    init {
        engine = runCatching {
            TextToSpeech(context.applicationContext) { status ->
                main.post {
                    if (!closed) {
                        ready = status == TextToSpeech.SUCCESS
                        initializationFailed = !ready
                        if(ready)engine?.setOnUtteranceProgressListener(object:UtteranceProgressListener(){
                            override fun onStart(utteranceId:String?)=event(utteranceId,true)
                            override fun onDone(utteranceId:String?)=event(utteranceId,false)
                            override fun onError(utteranceId:String?)=event(utteranceId,false)
                            override fun onStop(utteranceId:String?,interrupted:Boolean)=event(utteranceId,false)
                        })
                        if (ready) engine?.setAudioAttributes(AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
                    }
                }
            }
        }.getOrElse { initializationFailed = true; null }
    }

    fun speak(raw: String, ratePercent: Int) {
        if (closed) return
        if (!ready) {
            feedback(if (initializationFailed) "Motor de voz indisponível" else "Motor de voz iniciando. Tente reproduzir novamente")
            return
        }
        val tts = engine ?: return
        val text = raw.trim().take(minOf(2200, TextToSpeech.getMaxSpeechInputLength()))
        if (text.isEmpty()) return
        try {
            val voice = tts.voices.orEmpty()
                .filter { !it.isNetworkConnectionRequired && it.locale.language == "pt" &&
                    !it.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) }
                .sortedWith(compareByDescending<android.speech.tts.Voice> { it.locale.country == "BR" }
                    .thenByDescending { it.quality }).firstOrNull()
            if (voice == null || tts.setVoice(voice) != TextToSpeech.SUCCESS) {
                feedback("Instale uma voz portuguesa offline nos ajustes de síntese de voz do Android")
                return
            }
            tts.setSpeechRate(ratePercent.coerceIn(75, 125) / 100f)
            val id="cosmodex-answer-"+(++serial)
            activeId=id;speaking(false)
            if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.ERROR){
                activeId=null;feedback("Não foi possível reproduzir a resposta")
            }
        } catch (_: Exception) {
            feedback("Voz indisponível. Confira os ajustes de síntese de voz")
        }
    }

    fun stop() { activeId=null;speaking(false);runCatching { engine?.stop() } }
    fun close() {
        closed = true
        stop()
        runCatching { engine?.shutdown() }
        engine = null
    }
}
