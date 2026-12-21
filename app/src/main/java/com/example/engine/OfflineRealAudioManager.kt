package com.example.engine

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.domain.model.AudioRepeatMode
import com.example.domain.model.MiniPlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class AudioManifestItem(
    val audioKey: String,
    val category: String,
    val titleAr: String,
    val textAr: String,
    val normalizedText: String,
    val assetPath: String
)

/**
 * Real Offline Audio Manager (100% Free of Robotic Android TTS):
 * - Plays compressed Opus/OGG or MP3 files exclusively via native MediaPlayer.
 * - Resolution priority:
 *   1. filesDir/audio/<audioKey>.{ogg,opus,mp3}
 *   2. filesDir/audio_cache/<audioKey>.mp3
 *   3. assets/audio/<audioKey>.{ogg,opus,mp3} (closing AssetFileDescriptor safely)
 * - Full AudioFocus integration to pause automatically during phone calls.
 * - Supports 1x / 3x / 5x / Infinite repeat and playback speed control (0.85x, 1.0x, 1.25x).
 */
class OfflineRealAudioManager(private val context: Context) {

    companion object {
        const val UNAVAILABLE_MESSAGE_AR = "القراءة الصوتية لهذا المقطع غير متوفرة حالياً"
        val SPEED_STEPS = listOf(0.85f, 1.0f, 1.25f)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var currentRepeatTarget: Int = 1
    private var currentRepeatDone: Int = 0
    private var currentSpeed: Float = 1.0f
    private var activeCompletionCallback: (() -> Unit)? = null

    @Volatile
    private var manifestLoaded = false
    private val manifestByKey = LinkedHashMap<String, AudioManifestItem>()
    private val manifestByExactText = LinkedHashMap<String, AudioManifestItem>()
    private val manifestByNormalizedText = LinkedHashMap<String, AudioManifestItem>()
    private val manifestList = ArrayList<AudioManifestItem>()

    private val _miniPlayerState = MutableStateFlow(MiniPlayerState())
    val miniPlayerState: StateFlow<MiniPlayerState> = _miniPlayerState.asStateFlow()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                pausePlaybackOnly()
            }
        }
    }

    private val progressTicker = object : Runnable {
        override fun run() {
            val mp = mediaPlayer ?: return
            try {
                if (mp.isPlaying) {
                    val dur = mp.duration.coerceAtLeast(1)
                    val pos = mp.currentPosition.coerceAtLeast(0)
                    val frac = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    _miniPlayerState.update { it.copy(isPlaying = true, progressFraction = frac) }
                    mainHandler.postDelayed(this, 200L)
                }
            } catch (_: Exception) {
            }
        }
    }

    private val userAudioDir: File
        get() = File(context.filesDir, "audio").apply { if (!exists()) mkdirs() }

    private val cacheAudioDir: File
        get() = File(context.filesDir, "audio_cache").apply { if (!exists()) mkdirs() }

    private val extractedAssetDir: File
        get() = File(context.cacheDir, "extracted_audio").apply { if (!exists()) mkdirs() }

    init {
        scope.launch(Dispatchers.IO) {
            ensureManifestLoaded()
        }
    }

    suspend fun ensureManifestLoaded() = withContext(Dispatchers.IO) {
        if (manifestLoaded) return@withContext
        synchronized(manifestByKey) {
            if (manifestLoaded) return@synchronized
            try {
                val raw = context.assets.open("audio/manifest.json").bufferedReader().use { it.readText() }
                val root = JSONObject(raw)
                val items = root.optJSONArray("items")
                if (items != null) {
                    for (i in 0 until items.length()) {
                        val obj = items.getJSONObject(i)
                        val key = obj.optString("audioKey").trim()
                        val cat = obj.optString("category").trim()
                        val title = obj.optString("titleAr").trim()
                        val text = obj.optString("textAr").trim()
                        val file = obj.optString("file", "audio/$key.ogg").trim()
                        if (key.isNotEmpty()) {
                            val norm = normalizeForMatch(text)
                            val item = AudioManifestItem(
                                audioKey = key,
                                category = cat,
                                titleAr = title,
                                textAr = text,
                                normalizedText = norm,
                                assetPath = file
                            )
                            manifestByKey[key] = item
                            if (text.isNotEmpty()) manifestByExactText[text] = item
                            if (norm.isNotEmpty()) manifestByNormalizedText[norm] = item
                            manifestList.add(item)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w("OfflineRealAudioManager", "Manifest load warning: ${e.message}")
            } finally {
                manifestLoaded = true
            }
        }
    }

    private fun normalizeForMatch(input: String): String {
        val stripped = ArabicTextGuard.normalizeForSearch(input)
        return stripped
            .replace(Regex("[﴿﴾«»•—\\(\\)\\[\\].,،؛:؟!\\n\\r]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    suspend fun resolveAudioKey(keyOrText: String): AudioManifestItem? {
        ensureManifestLoaded()
        val trimmed = keyOrText.trim()
        if (trimmed.isEmpty()) return null
        manifestByKey[trimmed]?.let { return it }
        manifestByExactText[trimmed]?.let { return it }
        val norm = normalizeForMatch(trimmed)
        manifestByNormalizedText[norm]?.let { return it }
        // Prefix / substring match for sections or combined quote+body
        if (norm.length >= 6) {
            manifestList.firstOrNull {
                it.normalizedText.contains(norm) || norm.contains(it.normalizedText)
            }?.let { return it }
        }
        return null
    }

    fun playByKeyOrText(
        keyOrText: String,
        titleAr: String? = null,
        subtitleAr: String = "استماع صوتي • بدون إنترنت",
        repeatCount: Int = 1,
        speed: Float = currentSpeed,
        onUnavailable: (String) -> Unit = {},
        onComplete: () -> Unit = {}
    ) {
        scope.launch {
            val resolved = resolveAudioKey(keyOrText)
            val candidateKey = resolved?.audioKey ?: keyOrText.trim().takeIf { it.matches(Regex("^[a-zA-Z0-9_\\-]+$")) }
            if (candidateKey == null) {
                onUnavailable(UNAVAILABLE_MESSAGE_AR)
                onComplete()
                return@launch
            }

            val displayTitle = titleAr?.takeIf { it.isNotBlank() }
                ?: resolved?.titleAr?.takeIf { it.isNotBlank() }
                ?: keyOrText.take(42)

            val started = startPlaybackForKey(
                audioKey = candidateKey,
                assetPath = resolved?.assetPath ?: "audio/$candidateKey.ogg",
                titleAr = displayTitle,
                subtitleAr = subtitleAr,
                repeatCount = repeatCount,
                speed = speed,
                onComplete = onComplete
            )
            if (!started) {
                onUnavailable(UNAVAILABLE_MESSAGE_AR)
                onComplete()
            }
        }
    }

    fun playLocalFile(
        filePath: String,
        trackId: String,
        titleAr: String,
        subtitleAr: String,
        repeatCount: Int = 1,
        speed: Float = currentSpeed,
        onUnavailable: (String) -> Unit = {},
        onComplete: () -> Unit = {}
    ): Boolean {
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) {
            onUnavailable(UNAVAILABLE_MESSAGE_AR)
            onComplete()
            return false
        }
        return playFromDataSource(
            trackId = trackId,
            titleAr = titleAr,
            subtitleAr = subtitleAr,
            repeatCount = repeatCount,
            speed = speed,
            onComplete = onComplete
        ) { mp ->
            mp.setDataSource(file.absolutePath)
        }
    }

    private suspend fun startPlaybackForKey(
        audioKey: String,
        assetPath: String,
        titleAr: String,
        subtitleAr: String,
        repeatCount: Int,
        speed: Float,
        onComplete: () -> Unit
    ): Boolean = withContext(Dispatchers.Main.immediate) {
        // 1. Check filesDir/audio/ first, then filesDir/audio_cache/
        val localCandidate = withContext(Dispatchers.IO) {
            findLocalAudioFile(audioKey)
        }
        if (localCandidate != null) {
            return@withContext playFromDataSource(
                trackId = audioKey,
                titleAr = titleAr,
                subtitleAr = subtitleAr,
                repeatCount = repeatCount,
                speed = speed,
                onComplete = onComplete
            ) { mp ->
                mp.setDataSource(localCandidate.absolutePath)
            }
        }

        // 2. Check assets/audio/ via openFd (closing AssetFileDescriptor safely in finally)
        val assetCandidates = listOf(
            assetPath,
            "audio/$audioKey.ogg",
            "audio/$audioKey.opus",
            "audio/$audioKey.mp3"
        ).distinct()

        for (candidate in assetCandidates) {
            var afd: AssetFileDescriptor? = null
            try {
                afd = context.assets.openFd(candidate)
                val validAfd = afd
                val played = playFromDataSource(
                    trackId = audioKey,
                    titleAr = titleAr,
                    subtitleAr = subtitleAr,
                    repeatCount = repeatCount,
                    speed = speed,
                    onComplete = onComplete
                ) { mp ->
                    mp.setDataSource(validAfd.fileDescriptor, validAfd.startOffset, validAfd.length)
                }
                if (played) return@withContext true
            } catch (_: Exception) {
                // Fallback if asset was compressed inside APK
                val extracted = withContext(Dispatchers.IO) {
                    extractAssetIfPresent(candidate, audioKey)
                }
                if (extracted != null) {
                    val played = playFromDataSource(
                        trackId = audioKey,
                        titleAr = titleAr,
                        subtitleAr = subtitleAr,
                        repeatCount = repeatCount,
                        speed = speed,
                        onComplete = onComplete
                    ) { mp ->
                        mp.setDataSource(extracted.absolutePath)
                    }
                    if (played) return@withContext true
                }
            } finally {
                try {
                    afd?.close()
                } catch (_: Exception) {
                }
            }
        }

        false
    }

    private fun findLocalAudioFile(audioKey: String): File? {
        val exts = listOf("ogg", "opus", "mp3", "m4a")
        for (ext in exts) {
            val f1 = File(userAudioDir, "$audioKey.$ext")
            if (f1.exists() && f1.length() > 256L) return f1
            val f2 = File(cacheAudioDir, "$audioKey.$ext")
            if (f2.exists() && f2.length() > 256L) return f2
        }
        return null
    }

    private fun extractAssetIfPresent(assetPath: String, audioKey: String): File? {
        return try {
            val ext = assetPath.substringAfterLast('.', "ogg")
            val target = File(extractedAssetDir, "$audioKey.$ext")
            if (target.exists() && target.length() > 256L) return target
            context.assets.open(assetPath).use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            }
            if (target.exists() && target.length() > 256L) target else null
        } catch (_: Exception) {
            null
        }
    }

    private fun playFromDataSource(
        trackId: String,
        titleAr: String,
        subtitleAr: String,
        repeatCount: Int,
        speed: Float,
        onComplete: () -> Unit,
        configureSource: (MediaPlayer) -> Unit
    ): Boolean {
        stopInternal(resetUi = false)
        requestAudioFocus()

        val initialMode = when {
            repeatCount < 0 -> AudioRepeatMode.INFINITE
            repeatCount >= 5 -> AudioRepeatMode.FIVE
            repeatCount >= 3 -> AudioRepeatMode.THREE
            else -> _miniPlayerState.value.repeatMode
        }
        currentRepeatTarget = initialMode.targetCount
        currentRepeatDone = 0
        currentSpeed = speed.coerceIn(0.6f, 1.6f)
        activeCompletionCallback = onComplete

        return try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            configureSource(mp)
            mp.prepare()
            applyPlaybackSpeed(mp, currentSpeed)

            mp.setOnCompletionListener { player ->
                currentRepeatDone += 1
                val target = currentRepeatTarget
                if (target == -1 || currentRepeatDone < target) {
                    try {
                        player.seekTo(0)
                        player.start()
                        _miniPlayerState.update {
                            it.copy(
                                isPlaying = true,
                                currentRepeatIteration = currentRepeatDone + 1,
                                progressFraction = 0f
                            )
                        }
                        mainHandler.post(progressTicker)
                    } catch (_: Exception) {
                        finishPlaybackCleanly(player)
                    }
                } else {
                    finishPlaybackCleanly(player)
                }
            }

            mp.setOnErrorListener { player, _, _ ->
                finishPlaybackCleanly(player)
                true
            }

            mp.start()
            mediaPlayer = mp
            _miniPlayerState.value = MiniPlayerState(
                isActive = true,
                isPlaying = true,
                isLoading = false,
                isLooping = initialMode != AudioRepeatMode.ONCE,
                repeatMode = initialMode,
                currentRepeatIteration = 1,
                playbackSpeed = currentSpeed,
                trackId = trackId,
                titleAr = titleAr,
                subtitleAr = subtitleAr,
                progressFraction = 0f,
                isOfflineCached = true,
                statusNoteAr = "بدون إنترنت"
            )
            mainHandler.post(progressTicker)
            true
        } catch (e: Exception) {
            Log.w("OfflineRealAudioManager", "Playback failed for $trackId: ${e.message}")
            stopInternal(resetUi = true)
            false
        }
    }

    private fun applyPlaybackSpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val wasPlaying = mp.isPlaying
                mp.playbackParams = PlaybackParams().setSpeed(speed.coerceIn(0.6f, 1.5f))
                if (!wasPlaying) {
                    mp.pause()
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun finishPlaybackCleanly(player: MediaPlayer) {
        mainHandler.removeCallbacks(progressTicker)
        try {
            player.release()
        } catch (_: Exception) {
        }
        if (mediaPlayer === player) {
            mediaPlayer = null
        }
        abandonAudioFocus()
        _miniPlayerState.update {
            it.copy(isPlaying = false, progressFraction = 1f)
        }
        val cb = activeCompletionCallback
        activeCompletionCallback = null
        cb?.invoke()
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                pausePlaybackOnly()
            } else {
                requestAudioFocus()
                mp.start()
                _miniPlayerState.update { it.copy(isPlaying = true) }
                mainHandler.post(progressTicker)
            }
        } catch (_: Exception) {
        }
    }

    private fun pausePlaybackOnly() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
            }
        } catch (_: Exception) {
        }
        mainHandler.removeCallbacks(progressTicker)
        _miniPlayerState.update { it.copy(isPlaying = false) }
    }

    fun seekForward10s() {
        val mp = mediaPlayer ?: return
        try {
            val dur = mp.duration.coerceAtLeast(1)
            val target = (mp.currentPosition + 10_000).coerceAtMost(dur - 200)
            if (target >= 0) {
                mp.seekTo(target)
                val frac = (target.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                _miniPlayerState.update { it.copy(progressFraction = frac) }
            }
        } catch (_: Exception) {
        }
    }

    fun seekToFraction(fraction: Float) {
        val mp = mediaPlayer ?: return
        try {
            val dur = mp.duration.coerceAtLeast(1)
            val target = (dur * fraction.coerceIn(0f, 1f)).toInt()
            mp.seekTo(target)
            _miniPlayerState.update { it.copy(progressFraction = fraction.coerceIn(0f, 1f)) }
        } catch (_: Exception) {
        }
    }

    fun cycleRepeatMode() {
        val nextMode = _miniPlayerState.value.repeatMode.next()
        currentRepeatTarget = nextMode.targetCount
        _miniPlayerState.update {
            it.copy(
                repeatMode = nextMode,
                isLooping = nextMode != AudioRepeatMode.ONCE
            )
        }
    }

    fun cyclePlaybackSpeed() {
        val idx = SPEED_STEPS.indexOfFirst { kotlin.math.abs(it - currentSpeed) < 0.05f }
        val nextSpeed = SPEED_STEPS[(idx + 1) % SPEED_STEPS.size]
        setPlaybackSpeed(nextSpeed)
    }

    fun setPlaybackSpeed(speed: Float) {
        currentSpeed = speed.coerceIn(0.6f, 1.5f)
        mediaPlayer?.let { applyPlaybackSpeed(it, currentSpeed) }
        _miniPlayerState.update { it.copy(playbackSpeed = currentSpeed) }
    }

    fun updateMiniPlayerState(transform: (MiniPlayerState) -> MiniPlayerState) {
        _miniPlayerState.update(transform)
    }

    private fun requestAudioFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setOnAudioFocusChangeListener(focusChangeListener, mainHandler)
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    focusChangeListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        } catch (_: Exception) {
        }
    }

    fun stopAll() {
        stopInternal(resetUi = true)
    }

    private fun stopInternal(resetUi: Boolean) {
        mainHandler.removeCallbacks(progressTicker)
        activeCompletionCallback = null
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            try {
                if (mp.isPlaying) mp.stop()
            } catch (_: Exception) {
            }
            try {
                mp.release()
            } catch (_: Exception) {
            }
        }
        abandonAudioFocus()
        if (resetUi) {
            _miniPlayerState.update {
                MiniPlayerState(
                    isActive = false,
                    repeatMode = it.repeatMode,
                    playbackSpeed = currentSpeed
                )
            }
        }
    }
}
