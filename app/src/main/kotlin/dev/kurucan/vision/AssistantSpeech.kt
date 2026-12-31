package dev.kurucan.vision

import android.content.Context
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Foreground-only playback. Uses only voices advertised as offline by the installed TTS engine.
 * All public methods are called on the main thread. */
class AssistantSpeech(context: Context, private val feedback: (String) -> Unit) {
    private val main = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var ready = false
    private var closed = false
    private var initializationFailed = false

    init {
        engine = runCatching {
            TextToSpeech(context.applicationContext) { status ->
                main.post {
                    if (!closed) {
                        ready = status == TextToSpeech.SUCCESS
                        initializationFailed = !ready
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
            if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "cosmodex-answer") == TextToSpeech.ERROR)
                feedback("Não foi possível reproduzir a resposta")
        } catch (_: Exception) {
            feedback("Voz indisponível. Confira os ajustes de síntese de voz")
        }
    }

    fun stop() { runCatching { engine?.stop() } }
    fun close() {
        closed = true
        stop()
        runCatching { engine?.shutdown() }
        engine = null
    }
}
