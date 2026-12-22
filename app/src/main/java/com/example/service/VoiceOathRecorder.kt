package com.example.service

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class VoiceOathRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L

    fun startRecording(prayerKey: String): Result<File> {
        return try {
            stopRecording()
            val dir = File(context.filesDir, "prayer_oaths").apply { mkdirs() }
            val file = File(dir, "oath_${prayerKey}_${System.currentTimeMillis()}.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(16000)
            r.setAudioEncodingBitRate(64000)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            outputFile = file
            startTimeMs = System.currentTimeMillis()
            Result.success(file)
        } catch (e: Exception) {
            releaseRecorder()
            Result.failure(e)
        }
    }

    fun stopRecording(): Pair<String, Int>? {
        val file = outputFile ?: return null
        val durationSec = (((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()).coerceAtLeast(1)
        try {
            recorder?.stop()
        } catch (_: Exception) {
            // Very short recording may fail stop()
        } finally {
            releaseRecorder()
        }
        return if (file.exists()) file.absolutePath to durationSec else null
    }

    fun releaseRecorder() {
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        outputFile = null
    }
}
