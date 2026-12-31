package dev.kurucan.vision

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

/** Independent audio-only interface. No Shizuku, camera, sensors or renderer. */
class WearableActivity : ComponentActivity() {
    private val main = Handler(Looper.getMainLooper())
    private lateinit var state: TextView
    private lateinit var answer: TextView
    private lateinit var start: Button
    private lateinit var bluetooth: android.widget.CheckBox
    private lateinit var sessionMode: android.widget.Spinner
    private lateinit var memory: android.widget.CheckBox
    private lateinit var metrics: TextView
    private lateinit var route: TextView
    private val tick = object : Runnable {
        override fun run() { renderState(); main.postDelayed(this, 350) }
    }
    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (allowed()) state.text = "Permissões prontas. Toque em iniciar."
        else state.text = "Autorize microfone e notificações para iniciar uma sessão."
    }
    private fun allowed() =
        checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED &&
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED &&
        getSystemService(NotificationManager::class.java).areNotificationsEnabled()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(30), dp(24), dp(30))
            setBackgroundColor(0xFF091421.toInt())
        }
        fun label(text: String, size: Float) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(Color.WHITE)
            setPadding(0, dp(8), 0, dp(8))
        }
        layout.addView(label("COSMODEX / WEARABLE", 13f))
        layout.addView(label("Link Assistant", 32f).apply { setTypeface(typeface, Typeface.BOLD) })
        layout.addView(label("Conecte seus fones Bluetooth nos ajustes do Android. Inicie uma sessão, fale seu comando e teste bloquear a tela. A rota de microfone depende do dispositivo.", 16f))
        bluetooth = android.widget.CheckBox(this).apply { text = "Solicitar áudio de comunicação Bluetooth"; setTextColor(Color.WHITE) }
        sessionMode = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(this@WearableActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Uma interação · 90 s", "Três interações · 3 min", "Cinco interações · 5 min"))
            contentDescription = "Duração máxima da sessão"
        }
        memory = android.widget.CheckBox(this).apply {
            text = "Usar contexto temporário nas perguntas à IA"; setTextColor(Color.WHITE)
        }
        metrics = label("Diagnóstico da sessão: aguardando", 14f)
        route = label("Rota de áudio: automática", 14f)
        layout.addView(bluetooth)
        layout.addView(label("Modo de sessão", 14f))
        layout.addView(sessionMode)
        layout.addView(memory)
        layout.addView(label("Opcional: até duas perguntas e respostas anteriores serão enviadas à IA junto à nova pergunta explícita. O contexto local é apagado ao encerrar.", 13f))
        layout.addView(route)
        state = label("Pronto para iniciar", 18f)
        answer = label("", 16f)
        layout.addView(state)
        start = Button(this).apply {
            text = "Iniciar sessão de voz"
            setOnClickListener {
                launchSession()
            }
        }
        layout.addView(start)
        layout.addView(Button(this).apply {
            text = "Encerrar sessão"
            setOnClickListener { stopService(Intent(this@WearableActivity, WearableService::class.java)) }
        })
        layout.addView(label("Experimente: Que horas são? Quanto tenho de bateria? Pergunte à IA: o que é Kotlin?", 15f))
        layout.addView(answer)
        layout.addView(metrics)
        layout.addView(label("O microfone desliga durante a resposta. Diga 'parar' para encerrar. Botão X ou L1 de um controle pode iniciar ou encerrar a sessão com este aplicativo visível.", 13f))
        setContentView(ScrollView(this).apply { isFillViewport = true; addView(layout) })
    }
    private fun launchSession() {
                if (WearableSession.active) return
                if (!allowed()) {
                    permissions.launch(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS))
                } else if (hasWindowFocus()) {
                    runCatching { startForegroundService(Intent(this@WearableActivity, WearableService::class.java).setAction(WearableService.START)
                        .putExtra(WearableService.PREFER_BT, bluetooth.isChecked)
                        .putExtra(WearableService.TURNS, listOf(1, 3, 5)[sessionMode.selectedItemPosition.coerceIn(0, 2)])
                        .putExtra(WearableService.CONTEXT, memory.isChecked)) }
                        .onFailure { state.text = "Não foi possível iniciar. Mantenha o aplicativo visível." }
                }
    }

    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        if (event.isFromSource(android.view.InputDevice.SOURCE_GAMEPAD) &&
            event.keyCode in listOf(android.view.KeyEvent.KEYCODE_BUTTON_X, android.view.KeyEvent.KEYCODE_BUTTON_L1)) {
            if (event.action == android.view.KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                if (WearableSession.active) stopService(Intent(this, WearableService::class.java)) else launchSession()
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }
    private fun renderState() {
        if (WearableSession.status.isNotBlank()) state.text = WearableSession.status
        answer.text = WearableSession.answer
        start.isEnabled = !WearableSession.active
        bluetooth.isEnabled = !WearableSession.active
        sessionMode.isEnabled = !WearableSession.active
        memory.isEnabled = !WearableSession.active
        metrics.text = WearableSession.metrics.ifBlank { "Diagnóstico da sessão: aguardando" }
        route.text = if (WearableSession.active) WearableSession.route else "Rota: " + if (bluetooth.isChecked) "Bluetooth solicitado ao iniciar" else "automática do Android"
    }
    override fun onStart() { super.onStart(); main.post(tick) }
    override fun onStop() { main.removeCallbacks(tick); super.onStop() }
}
