package dev.kurucan.vision

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.Future

/** Foreground-only playback with optional server speech and an offline Portuguese fallback.
 * All public methods are called on the main thread. */
class AssistantSpeech(context: Context, private val feedback: (String) -> Unit) {
    private val appContext = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadExecutor()
    private var task: Future<*>? = null
    private var player: MediaPlayer? = null
    private var audioFile: File? = null
    private var generation = 0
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

    fun speak(raw: String, ratePercent: Int, fishServer: AssistantClient.Config? = null) {
        if (closed) return
        stop()
        val text = raw.trim().take(minOf(2200, TextToSpeech.getMaxSpeechInputLength()))
        if (text.isEmpty()) return
        if (fishServer != null) {
            val current = generation
            task = worker.submit {
                val bytes = AssistantClient.synthesize(fishServer, text)
                main.post {
                    if (!closed && generation == current) {
                        if (bytes == null) {
                            feedback("Fish Audio indisponível; usando voz offline")
                            speakOffline(text, ratePercent)
                        } else playAudio(bytes, current)
                    }
                }
            }
            return
        }
        speakOffline(text, ratePercent)
    }

    private fun playAudio(bytes: ByteArray, current: Int) {
        try {
            val file = File.createTempFile("minerva-voice-", ".mp3", appContext.cacheDir)
            audioFile = file
            file.writeBytes(bytes)
            val media = MediaPlayer()
            player = media
            media.setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            media.setDataSource(file.absolutePath)
            media.setOnPreparedListener { if (!closed && generation == current) it.start() else stop() }
            media.setOnCompletionListener { stop() }
            media.setOnErrorListener { _, _, _ ->
                feedback("Não foi possível reproduzir a voz Fish Audio")
                stop()
                true
            }
            media.prepareAsync()
        } catch (_: Exception) {
            stop()
            feedback("Não foi possível reproduzir a voz Fish Audio")
        }
    }

    private fun speakOffline(text: String, ratePercent: Int) {
        if (!ready) {
            feedback(if (initializationFailed) "Motor de voz indisponível" else "Motor de voz iniciando. Tente reproduzir novamente")
            return
        }
        val tts = engine ?: return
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

    fun stop() {
        generation++
        task?.cancel(true)
        task = null
        runCatching { player?.release() }
        player = null
        audioFile?.delete()
        audioFile = null
        runCatching { engine?.stop() }
    }
    fun close() {
        closed = true
        stop()
        runCatching { engine?.shutdown() }
        engine = null
        worker.shutdownNow()
    }
}
