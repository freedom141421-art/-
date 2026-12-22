package com.example.media

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.util.UUID

/**
 * Handles real on-device voice recording (AAC/M4A) and playback with graceful
 * fallback when hardware microphone or audio decoder is unavailable.
 */
class VoiceRecorderHelper(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startTimeMs: Long = 0L

    private var player: MediaPlayer? = null
    private var playingMessageId: String? = null

    fun startRecording(): Boolean {
        stopRecording(discard = true)
        return try {
            val dir = File(context.filesDir, "voices").apply { mkdirs() }
            val file = File(dir, "voice_${UUID.randomUUID()}.m4a")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(64_000)
            mr.setAudioSamplingRate(22_050)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            currentFile = file
            startTimeMs = System.currentTimeMillis()
            true
        } catch (e: Exception) {
            Log.w(TAG, "Real MediaRecorder unavailable: ${e.message}")
            recorder?.release()
            recorder = null
            currentFile?.delete()
            currentFile = null
            false
        }
    }

    /** Returns Pair(absolutePath, durationSec) if recorded successfully, or null. */
    fun stopRecording(discard: Boolean = false): Pair<String, Int>? {
        val mr = recorder ?: return null
        val file = currentFile
        val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt().coerceIn(1, 60)
        recorder = null
        currentFile = null
        return try {
            mr.stop()
            mr.release()
            if (discard || file == null || !file.exists() || file.length() == 0L) {
                file?.delete()
                null
            } else {
                file.absolutePath to elapsedSec
            }
        } catch (e: Exception) {
            Log.w(TAG, "Stop recording failed: ${e.message}")
            runCatching { mr.release() }
            file?.delete()
            null
        }
    }

    fun playVoice(
        messageId: String,
        path: String?,
        onStateChanged: (String?) -> Unit,
    ) {
        if (playingMessageId == messageId) {
            stopPlayback()
            onStateChanged(null)
            return
        }
        stopPlayback()
        if (path.isNullOrBlank() || !File(path).exists()) {
            // No local audio file (e.g. demo voice clip or mic unavailable fallback)
            playingMessageId = messageId
            onStateChanged(messageId)
            return
        }
        try {
            val mp = MediaPlayer().apply {
                setDataSource(path)
                setOnCompletionListener {
                    stopPlayback()
                    onStateChanged(null)
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    onStateChanged(null)
                    true
                }
                prepare()
                start()
            }
            player = mp
            playingMessageId = messageId
            onStateChanged(messageId)
        } catch (e: Exception) {
            Log.w(TAG, "Playback error: ${e.message}")
            stopPlayback()
            onStateChanged(null)
        }
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        playingMessageId = null
    }

    fun release() {
        stopRecording(discard = true)
        stopPlayback()
    }

    private companion object {
        const val TAG = "VoiceRecorderHelper"
    }
}
