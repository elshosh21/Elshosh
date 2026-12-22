package com.example.service

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.catalog.QuranCatalog
import com.example.model.AudioNowPlaying
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class YaqeenAudioController(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var tickerJob: Job? = null
    private var sleepJob: Job? = null

    private val _nowPlaying = MutableStateFlow(AudioNowPlaying())
    val nowPlaying: StateFlow<AudioNowPlaying> = _nowPlaying.asStateFlow()

    var autoPlayNextSurah: Boolean = true
    var onPositionCheckpoint: ((reciterId: String, surahNumber: Int, positionMs: Long) -> Unit)? = null
    var onSurahStarted: ((reciterId: String, surahNumber: Int) -> Unit)? = null

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _nowPlaying.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY) {
                val dur = controller?.duration?.coerceAtLeast(0L) ?: 0L
                _nowPlaying.update { it.copy(durationMs = dur) }
            } else if (playbackState == Player.STATE_ENDED) {
                val cur = _nowPlaying.value
                if (!cur.isLiveRadio && !cur.isAdhan && cur.surahNumber in 1..113 && autoPlayNextSurah) {
                    val reciter = QuranCatalog.reciterById(cur.reciterId)
                    val nextSurah = QuranCatalog.surahByNumber(cur.surahNumber + 1)
                    playSurah(
                        reciterId = reciter.id,
                        reciterName = reciter.name,
                        surahNumber = nextSurah.number,
                        surahName = nextSurah.arabicName,
                        audioUrl = reciter.buildSurahUrl(nextSurah.number),
                        startPositionMs = 0L
                    )
                } else {
                    _nowPlaying.update { it.copy(isPlaying = false, positionMs = 0L) }
                }
            }
        }
    }

    fun connect() {
        if (controller != null || controllerFuture != null) return
        val sessionToken = SessionToken(context, ComponentName(context, YaqeenAudioService::class.java))
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                controller = future.get().also {
                    it.addListener(playerListener)
                    startTicker()
                }
            } catch (_: Exception) {
                controllerFuture = null
            }
        }, MoreExecutors.directExecutor())
    }

    private fun ensureController(onReady: (MediaController) -> Unit) {
        val current = controller
        if (current != null) {
            onReady(current)
            return
        }
        connect()
        scope.launch {
            repeat(20) {
                delay(150)
                controller?.let {
                    onReady(it)
                    return@launch
                }
            }
        }
    }

    fun playSurah(
        reciterId: String,
        reciterName: String,
        surahNumber: Int,
        surahName: String,
        audioUrl: String,
        startPositionMs: Long = 0L,
        localFilePath: String? = null
    ) {
        val uri = if (!localFilePath.isNullOrBlank() && File(localFilePath).exists()) {
            Uri.fromFile(File(localFilePath))
        } else {
            Uri.parse(audioUrl)
        }
        _nowPlaying.value = AudioNowPlaying(
            title = "سورة $surahName",
            subtitle = reciterName,
            audioUrl = audioUrl,
            isLiveRadio = false,
            isAdhan = false,
            reciterId = reciterId,
            surahNumber = surahNumber,
            isPlaying = true,
            positionMs = startPositionMs
        )
        onSurahStarted?.invoke(reciterId, surahNumber)
        ensureController { mc ->
            val metadata = MediaMetadata.Builder()
                .setTitle("سورة $surahName")
                .setArtist(reciterName)
                .build()
            val mediaItem = MediaItem.Builder()
                .setUri(uri)
                .setMediaMetadata(metadata)
                .build()
            mc.setMediaItem(mediaItem, startPositionMs)
            mc.prepare()
            mc.play()
        }
    }

    fun playStream(title: String, subtitle: String, streamUrl: String, isLiveRadio: Boolean, isAdhan: Boolean = false) {
        _nowPlaying.value = AudioNowPlaying(
            title = title,
            subtitle = subtitle,
            audioUrl = streamUrl,
            isLiveRadio = isLiveRadio,
            isAdhan = isAdhan,
            isPlaying = true
        )
        ensureController { mc ->
            val metadata = MediaMetadata.Builder()
                .setTitle(title)
                .setArtist(subtitle)
                .build()
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(streamUrl))
                .setMediaMetadata(metadata)
                .build()
            mc.setMediaItem(mediaItem)
            mc.prepare()
            mc.play()
        }
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.isPlaying) {
            mc.pause()
            checkpointNow()
        } else {
            mc.play()
        }
    }

    fun pause() {
        controller?.pause()
        checkpointNow()
    }

    fun stop() {
        checkpointNow()
        controller?.stop()
        _nowPlaying.value = AudioNowPlaying()
    }

    fun seekTo(posMs: Long) {
        val mc = controller ?: return
        if (!_nowPlaying.value.isLiveRadio) {
            mc.seekTo(posMs.coerceAtLeast(0L))
            _nowPlaying.update { it.copy(positionMs = posMs.coerceAtLeast(0L)) }
        }
    }

    fun skipBy(seconds: Int) {
        val mc = controller ?: return
        if (_nowPlaying.value.isLiveRadio) return
        val target = (mc.currentPosition + seconds * 1000L).coerceIn(0L, mc.duration.coerceAtLeast(0L))
        mc.seekTo(target)
        _nowPlaying.update { it.copy(positionMs = target) }
    }

    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _nowPlaying.update { it.copy(sleepTimerMinutes = 0, sleepTimerRemainingSec = 0) }
            return
        }
        val totalSec = minutes * 60
        _nowPlaying.update { it.copy(sleepTimerMinutes = minutes, sleepTimerRemainingSec = totalSec) }
        sleepJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _nowPlaying.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            pause()
            _nowPlaying.update { it.copy(sleepTimerMinutes = 0, sleepTimerRemainingSec = 0) }
        }
    }

    suspend fun downloadSurahOffline(reciterId: String, surahNumber: Int, url: String): Result<Pair<String, Long>> =
        withContext(Dispatchers.IO) {
            try {
                val dir = File(context.filesDir, "quran_downloads").apply { mkdirs() }
                val outFile = File(dir, "${reciterId}_${surahNumber.toString().padStart(3, '0')}.mp3")
                val req = Request.Builder().url(url).build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext Result.failure(IllegalStateException("تعذر تنزيل السورة"))
                    val body = resp.body ?: return@withContext Result.failure(IllegalStateException("ملف فارغ"))
                    body.byteStream().use { input ->
                        FileOutputStream(outFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                Result.success(outFile.absolutePath to outFile.length())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun startTicker() {
        tickerJob?.cancel()
        var tickCount = 0
        tickerJob = scope.launch {
            while (true) {
                delay(1000L)
                val mc = controller ?: continue
                if (mc.isPlaying) {
                    val pos = mc.currentPosition.coerceAtLeast(0L)
                    val dur = mc.duration.coerceAtLeast(0L)
                    _nowPlaying.update { it.copy(positionMs = pos, durationMs = dur, isPlaying = true) }
                    tickCount++
                    if (tickCount % 10 == 0) checkpointNow()
                }
            }
        }
    }

    private fun checkpointNow() {
        val cur = _nowPlaying.value
        if (!cur.isLiveRadio && !cur.isAdhan && cur.reciterId.isNotBlank() && cur.surahNumber in 1..114) {
            onPositionCheckpoint?.invoke(cur.reciterId, cur.surahNumber, cur.positionMs)
        }
    }

    fun release() {
        tickerJob?.cancel()
        sleepJob?.cancel()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        controllerFuture = null
    }
}
