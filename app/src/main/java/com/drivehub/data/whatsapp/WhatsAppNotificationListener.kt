package com.drivehub.data.whatsapp

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class WhatsAppMessage(
    val id: String = System.currentTimeMillis().toString(),
    val sender: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isGroup: Boolean = false
)

class WhatsAppNotificationListener : NotificationListenerService() {

    companion object {
        private const val TAG = "WhatsAppListener"

        private val _latestMessage = MutableStateFlow<WhatsAppMessage?>(null)
        val latestMessage: StateFlow<WhatsAppMessage?> = _latestMessage.asStateFlow()

        private val _messageHistory = MutableStateFlow<List<WhatsAppMessage>>(emptyList())
        val messageHistory: StateFlow<List<WhatsAppMessage>> = _messageHistory.asStateFlow()

        var isTtsEnabled: Boolean = true
    }

    private var tts: TextToSpeech? = null

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("pt", "BR")
                tts?.setSpeechRate(1.05f)
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return

        val packageName = sbn.packageName
        if (packageName != "com.whatsapp" && packageName != "com.whatsapp.w4b") return

        val notification = sbn.notification ?: return
        val extras = notification.extras

        val title = extras.getString(Notification.EXTRA_TITLE) ?: return
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: return

        // Filtra notificações inúteis
        val lowerText = text.lowercase()
        if (lowerText.contains("está digitando") ||
            lowerText.contains("online") ||
            lowerText.contains("gravando áudio") ||
            text.isBlank()) return

        val isGroup = title.contains(":") || title.contains("(")

        val message = WhatsAppMessage(
            sender = title,
            message = text,
            isGroup = isGroup
        )

        _latestMessage.value = message

        val currentHistory = _messageHistory.value.toMutableList()
        currentHistory.add(0, message)
        _messageHistory.value = currentHistory.take(50)

        if (isTtsEnabled) {
            speak(message)
        }

        Log.d(TAG, "Nova mensagem de ${message.sender}: ${message.message}")
    }

    private fun speak(msg: WhatsAppMessage) {
        val textToSpeak = if (msg.isGroup) {
            "Mensagem no grupo ${msg.sender}: ${msg.message}"
        } else {
            "Mensagem de ${msg.sender}: ${msg.message}"
        }
        tts?.speak(textToSpeak, TextToSpeech.QUEUE_ADD, null, msg.id)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
