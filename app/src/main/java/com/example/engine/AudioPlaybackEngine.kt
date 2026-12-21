package com.example.engine

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import com.example.domain.model.BuiltInTone
import com.example.domain.model.MiniPlayerState
import com.example.domain.model.QuranReciter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class ImportedAudioResult(
    val internalPath: String,
    val displayName: String
)

/**
 * Production Audio Engine for Dhikr:
 * - Powered exclusively by OfflineRealAudioManager (real compressed Opus/OGG & MP3 via MediaPlayer).
 * - Zero robotic Android TextToSpeech fallback.
 * - Real Adhan & Quran Recitation Downloader & Offline Cache (filesDir/audio_cache/).
 */
class AudioPlaybackEngine(private val context: Context) {

    val offlineRealAudioManager = OfflineRealAudioManager(context.applicationContext)

    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var activeStreamOrDownloadJob: Job? = null

    val miniPlayerState: StateFlow<MiniPlayerState> = offlineRealAudioManager.miniPlayerState

    private val _downloadProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Int>> = _downloadProgress.asStateFlow()

    private val audioDir: File
        get() = File(context.filesDir, "custom_audio").apply { if (!exists()) mkdirs() }

    private val offlineCacheDir: File
        get() = File(context.filesDir, "audio_cache").apply { if (!exists()) mkdirs() }

    init {
        refreshCachedItemsState()
    }

    fun refreshCachedItemsState() {
        engineScope.launch(Dispatchers.IO) {
            val map = mutableMapOf<String, Int>()
            offlineCacheDir.listFiles()?.forEach { file ->
                if (file.isFile && file.length() > 1024L && file.name.endsWith(".mp3")) {
                    val id = file.name.removeSuffix(".mp3")
                    map[id] = 100
                }
            }
            _downloadProgress.value = map
        }
    }

    fun getCachedAudioFile(itemId: String): File {
        val safeId = itemId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return File(offlineCacheDir, "$safeId.mp3")
    }

    fun isCachedOffline(itemId: String): Boolean {
        val f = getCachedAudioFile(itemId)
        return f.exists() && f.length() > 1024L
    }

    fun getCachedFilePathOrNull(itemId: String): String? {
        val f = getCachedAudioFile(itemId)
        return if (f.exists() && f.length() > 1024L) f.absolutePath else null
    }

    fun isNetworkConnected(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun downloadTrackToOfflineCache(
        itemId: String,
        remoteUrls: List<String>
    ): File? = withContext(Dispatchers.IO) {
        val targetFile = getCachedAudioFile(itemId)
        if (targetFile.exists() && targetFile.length() > 1024L) {
            _downloadProgress.update { it + (itemId to 100) }
            return@withContext targetFile
        }
        if (remoteUrls.isEmpty() || !isNetworkConnected()) {
            return@withContext null
        }

        _downloadProgress.update { it + (itemId to 4) }
        val tempFile = File(offlineCacheDir, "${targetFile.name}.tmp")

        for (urlStr in remoteUrls) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(urlStr)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    instanceFollowRedirects = true
                    setRequestProperty("User-Agent", "DhikrAndroidApp/4.0")
                }
                connection.connect()
                val code = connection.responseCode
                if (code in 200..299) {
                    val totalLength = connection.contentLength.coerceAtLeast(1)
                    var downloaded = 0L
                    connection.inputStream.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(8 * 1024)
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                output.write(buffer, 0, bytesRead)
                                downloaded += bytesRead
                                if (totalLength > 1024) {
                                    val pct = ((downloaded * 95L) / totalLength).toInt().coerceIn(5, 95)
                                    _downloadProgress.update { it + (itemId to pct) }
                                }
                            }
                            output.flush()
                        }
                    }
                    if (tempFile.exists() && tempFile.length() > 1024L) {
                        if (targetFile.exists()) targetFile.delete()
                        tempFile.renameTo(targetFile)
                        _downloadProgress.update { it + (itemId to 100) }
                        return@withContext targetFile
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w("AudioPlaybackEngine", "Download attempt failed for $urlStr: ${e.message}")
            } finally {
                try {
                    connection?.disconnect()
                } catch (_: Exception) {
                }
            }
        }

        if (tempFile.exists()) tempFile.delete()
        _downloadProgress.update { it - itemId }
        null
    }

    /**
     * Plays an Adhan or Religious Audio track from local cache if available,
     * downloads and caches if online, or plays the bundled real offline audio segment if present.
     */
    fun playCatalogAudio(
        itemId: String,
        titleAr: String,
        subtitleAr: String,
        remoteUrls: List<String>,
        fallbackTone: BuiltInTone,
        fallbackSpokenTextAr: String? = null,
        respectSilent: Boolean = false,
        onStatusToast: (String) -> Unit = {}
    ) {
        if (respectSilent && isDeviceSilent()) {
            onStatusToast("الجهاز في الوضع الصامت")
            return
        }
        stopAll()

        val cachedFile = getCachedAudioFile(itemId)
        if (cachedFile.exists() && cachedFile.length() > 1024L) {
            offlineRealAudioManager.playLocalFile(
                filePath = cachedFile.absolutePath,
                trackId = itemId,
                titleAr = titleAr,
                subtitleAr = "$subtitleAr • محفوظ بدون إنترنت",
                onUnavailable = onStatusToast
            )
            return
        }

        activeStreamOrDownloadJob = engineScope.launch {
            offlineRealAudioManager.updateMiniPlayerState {
                it.copy(
                    isActive = true,
                    isPlaying = false,
                    isLoading = true,
                    trackId = itemId,
                    titleAr = titleAr,
                    subtitleAr = subtitleAr,
                    isOfflineCached = false,
                    statusNoteAr = "جارٍ التحميل..."
                )
            }

            val downloaded = downloadTrackToOfflineCache(itemId, remoteUrls)
            if (downloaded != null && downloaded.exists()) {
                offlineRealAudioManager.playLocalFile(
                    filePath = downloaded.absolutePath,
                    trackId = itemId,
                    titleAr = titleAr,
                    subtitleAr = "$subtitleAr • محفوظ بدون إنترنت",
                    onUnavailable = onStatusToast
                )
            } else {
                // Check if bundled in assets/audio/ via OfflineRealAudioManager (never robotic TTS)
                val lookupCandidate = fallbackSpokenTextAr?.takeIf { it.isNotBlank() } ?: fallbackTone.key
                val resolved = offlineRealAudioManager.resolveAudioKey(lookupCandidate)
                    ?: offlineRealAudioManager.resolveAudioKey(fallbackTone.key)
                if (resolved != null) {
                    offlineRealAudioManager.playByKeyOrText(
                        keyOrText = resolved.audioKey,
                        titleAr = titleAr,
                        subtitleAr = "استماع صوتي • بدون إنترنت",
                        onUnavailable = onStatusToast
                    )
                } else {
                    stopAll()
                    onStatusToast(OfflineRealAudioManager.UNAVAILABLE_MESSAGE_AR)
                }
            }
        }
    }

    fun playQuranAyahRecitation(
        surahNumber: Int,
        surahNameAr: String,
        ayahNumber: Int,
        ayahTextUthmani: String,
        reciter: QuranReciter = QuranReciter.MINSHAWY,
        respectSilent: Boolean = false,
        onStatusToast: (String) -> Unit = {}
    ) {
        val itemId = ReligiousAudioCatalog.buildAyahCacheId(reciter, surahNumber, ayahNumber)
        val url = ReligiousAudioCatalog.buildEveryAyahUrl(reciter, surahNumber, ayahNumber)
        if (respectSilent && isDeviceSilent()) {
            onStatusToast("الجهاز في الوضع الصامت")
            return
        }
        stopAll()

        val cachedFile = getCachedAudioFile(itemId)
        if (cachedFile.exists() && cachedFile.length() > 1024L) {
            offlineRealAudioManager.playLocalFile(
                filePath = cachedFile.absolutePath,
                trackId = itemId,
                titleAr = "سورة $surahNameAr • الآية $ayahNumber",
                subtitleAr = "${reciter.labelAr} • بدون إنترنت",
                onUnavailable = onStatusToast
            )
            return
        }

        activeStreamOrDownloadJob = engineScope.launch {
            offlineRealAudioManager.updateMiniPlayerState {
                it.copy(
                    isActive = true,
                    isPlaying = false,
                    isLoading = true,
                    trackId = itemId,
                    titleAr = "سورة $surahNameAr • الآية $ayahNumber",
                    subtitleAr = reciter.labelAr,
                    isOfflineCached = false,
                    statusNoteAr = "جارٍ تحميل التلاوة..."
                )
            }
            val downloaded = downloadTrackToOfflineCache(itemId, listOf(url))
            if (downloaded != null && downloaded.exists()) {
                offlineRealAudioManager.playLocalFile(
                    filePath = downloaded.absolutePath,
                    trackId = itemId,
                    titleAr = "سورة $surahNameAr • الآية $ayahNumber",
                    subtitleAr = "${reciter.labelAr} • بدون إنترنت",
                    onUnavailable = onStatusToast
                )
            } else {
                stopAll()
                onStatusToast("يرجى الاتصال بالإنترنت مرة واحدة لتحميل تلاوة هذه الآية وحفظها على جهازك")
            }
        }
    }

    fun togglePlayPause() {
        offlineRealAudioManager.togglePlayPause()
    }

    fun seekForward10s() {
        offlineRealAudioManager.seekForward10s()
    }

    fun seekToFraction(fraction: Float) {
        offlineRealAudioManager.seekToFraction(fraction)
    }

    fun toggleLooping() {
        offlineRealAudioManager.cycleRepeatMode()
    }

    fun cyclePlaybackSpeed() {
        offlineRealAudioManager.cyclePlaybackSpeed()
    }

    suspend fun importCustomAudio(uri: Uri, keyPrefix: String): ImportedAudioResult? = withContext(Dispatchers.IO) {
        try {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            val displayName = queryDisplayName(uri) ?: "ملف صوتي مخصص.mp3"
            val ext = displayName.substringAfterLast('.', "m4a")
                .lowercase(Locale.US)
                .takeIf { it in listOf("mp3", "m4a", "wav", "ogg", "aac", "opus") } ?: "m4a"
            val destFile = File(audioDir, "${keyPrefix}_${System.currentTimeMillis()}.$ext")

            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null

            if (destFile.length() == 0L) {
                destFile.delete()
                return@withContext null
            }
            ImportedAudioResult(destFile.absolutePath, displayName)
        } catch (_: Exception) {
            null
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun isDeviceSilent(): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return am.ringerMode != AudioManager.RINGER_MODE_NORMAL
    }

    /**
     * Plays the bundled real offline Islamic vocal remembrance phrase (Takbir / Salawat / Dhikr)
     * from assets/audio/<tone.key>.ogg via OfflineRealAudioManager.
     */
    fun playBuiltInTone(tone: BuiltInTone, respectSilent: Boolean = false, onComplete: () -> Unit = {}) {
        if (respectSilent && isDeviceSilent()) {
            onComplete()
            return
        }
        offlineRealAudioManager.playByKeyOrText(
            keyOrText = tone.key,
            titleAr = tone.labelAr,
            subtitleAr = "ذكر وتكبير مسموع • بدون موسيقى",
            repeatCount = 1,
            onComplete = onComplete
        )
    }

    fun playCustomFile(path: String, respectSilent: Boolean = false, onComplete: () -> Unit = {}): Boolean {
        if (respectSilent && isDeviceSilent()) {
            onComplete()
            return true
        }
        val file = File(path)
        if (!file.exists() || file.length() == 0L) return false
        return offlineRealAudioManager.playLocalFile(
            filePath = file.absolutePath,
            trackId = file.name,
            titleAr = "ملف صوتي مخصص",
            subtitleAr = file.name,
            onComplete = onComplete
        )
    }

    /**
     * Plays real bundled offline audio from assets/audio/ or filesDir/audio/ via OfflineRealAudioManager.
     * Never falls back to robotic Android TextToSpeech; if an audio segment is not bundled yet,
     * invokes onUnavailable with the calm notice "القراءة الصوتية لهذا المقطع غير متوفرة حالياً".
     */
    fun speakArabic(
        text: String,
        speechRate: Float = 1.0f,
        repeatCount: Int = 1,
        respectSilent: Boolean = false,
        onUnavailable: (String) -> Unit = {},
        onComplete: () -> Unit = {}
    ) {
        if (respectSilent && isDeviceSilent()) {
            onComplete()
            return
        }
        offlineRealAudioManager.playByKeyOrText(
            keyOrText = text,
            titleAr = null,
            subtitleAr = "استماع صوتي • بدون إنترنت",
            repeatCount = repeatCount,
            speed = speechRate.coerceIn(0.75f, 1.35f),
            onUnavailable = onUnavailable,
            onComplete = onComplete
        )
    }

    fun stopAll() {
        activeStreamOrDownloadJob?.cancel()
        activeStreamOrDownloadJob = null
        offlineRealAudioManager.stopAll()
    }

    fun shutdown() {
        stopAll()
    }
}
