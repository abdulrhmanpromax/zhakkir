package com.example.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ServiceCompat
import com.example.domain.model.BuiltInTone
import com.example.engine.AudioPlaybackEngine
import com.example.worker.NotificationManagerHelper

/**
 * MediaPlayback Foreground Service compliant with Android 14-16+ & Google Play policies:
 * - Calls ServiceCompat.startForeground(..., FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK) immediately (<5s).
 * - Plays real Adhan audio, user custom MP3/M4A, or bundled real Islamic spoken Takbir/Dhikr (zero musical tones).
 * - Automatically stops itself once playback finishes.
 */
class DhikrAudioService : Service() {

    companion object {
        const val ACTION_PLAY = "com.example.service.ACTION_PLAY"
        const val ACTION_STOP = "com.example.service.ACTION_STOP"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_TONE_KEY = "extra_tone_key"
        const val EXTRA_CUSTOM_PATH = "extra_custom_path"
        const val EXTRA_SPOKEN_TEXT = "extra_spoken_text"
        const val EXTRA_RESPECT_SILENT = "extra_respect_silent"
        const val EXTRA_SPEECH_RATE = "extra_speech_rate"
    }

    private var audioEngine: AudioPlaybackEngine? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val autoStopRunnable = Runnable { stopSelf() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "تذكير ذَكِّر"
        val subtitle = intent?.getStringExtra(EXTRA_SUBTITLE) ?: "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ"
        val notif = NotificationManagerHelper.buildAudioServiceNotification(this, title, subtitle)

        val fgType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        ServiceCompat.startForeground(this, NotificationManagerHelper.AUDIO_SERVICE_NOTIF_ID, notif, fgType)

        val toneKey = intent?.getStringExtra(EXTRA_TONE_KEY) ?: BuiltInTone.MADINAH_CHIME.key
        val customPath = intent?.getStringExtra(EXTRA_CUSTOM_PATH)
        val respectSilent = intent?.getBooleanExtra(EXTRA_RESPECT_SILENT, true) ?: true

        val engine = audioEngine ?: AudioPlaybackEngine(applicationContext).also { audioEngine = it }
        mainHandler.removeCallbacks(autoStopRunnable)
        val timeoutMs = if (!customPath.isNullOrBlank()) 240_000L else 35_000L
        mainHandler.postDelayed(autoStopRunnable, timeoutMs)

        val playedCustom = !customPath.isNullOrBlank() && engine.playCustomFile(customPath, respectSilent) {
            mainHandler.post { stopSelf() }
        }
        if (!playedCustom) {
            val tone = BuiltInTone.fromKey(toneKey)
            engine.playBuiltInTone(tone, respectSilent = respectSilent) {
                mainHandler.post { stopSelf() }
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(autoStopRunnable)
        audioEngine?.shutdown()
        audioEngine = null
        super.onDestroy()
    }
}
