package com.sortinghat.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.sortinghat.app.data.FortuneLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Robust chained audio player for the Sorting Hat sequence:
 * 1. sfx_suspense
 * 2. Character voice line (R.raw.{audioResName})
 * 3. sfx_fanfare (if fortune.isGift is true)
 *
 * Fully offline, safe against missing resources, and clean lifecycle management.
 */
class SortingAudioPlayer(
    private val context: Context
) {
    companion object {
        private const val TAG = "SortingAudioPlayer"
        private const val RES_SUSPENSE = "sfx_suspense"
        private const val RES_FANFARE = "sfx_fanfare"
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentPlayer: MediaPlayer? = null
    private var isCancelled = false

    private val _stage = MutableStateFlow(PlaybackStage.IDLE)
    val stage: StateFlow<PlaybackStage> = _stage.asStateFlow()

    private val _lastErrorMessage = MutableStateFlow<String?>(null)
    val lastErrorMessage: StateFlow<String?> = _lastErrorMessage.asStateFlow()

    /**
     * Triggers the full chained sequence for the given [fortune].
     *
     * @param fortune The selected fortune line to play.
     * @param onComplete Invoked when the entire chain finishes playing or stops.
     */
    fun playSequence(
        fortune: FortuneLine,
        onComplete: (() -> Unit)? = null
    ) {
        // Stop any active playback before starting a new sequence
        stop()
        isCancelled = false
        _lastErrorMessage.value = null

        playSuspenseStage(fortune, onComplete)
    }

    private fun playSuspenseStage(fortune: FortuneLine, onComplete: (() -> Unit)?) {
        if (isCancelled) return

        _stage.value = PlaybackStage.SUSPENSE
        val resId = getRawResourceId(RES_SUSPENSE)

        if (resId != 0) {
            playRawResource(
                resId = resId,
                resName = RES_SUSPENSE,
                onFinished = {
                    if (!isCancelled) {
                        playVoiceLineStage(fortune, onComplete)
                    }
                },
                onErrorFallback = {
                    // Resource error, continue sequence gracefully
                    if (!isCancelled) {
                        playVoiceLineStage(fortune, onComplete)
                    }
                }
            )
        } else {
            Log.w(TAG, "Suspense audio '$RES_SUSPENSE' not found, advancing to voice line.")
            _lastErrorMessage.value = "Gerilim sesi ($RES_SUSPENSE) bulunamadı."
            playVoiceLineStage(fortune, onComplete)
        }
    }

    private fun playVoiceLineStage(fortune: FortuneLine, onComplete: (() -> Unit)?) {
        if (isCancelled) return

        _stage.value = PlaybackStage.VOICE_LINE
        val resId = getRawResourceId(fortune.audioResName)

        if (resId != 0) {
            playRawResource(
                resId = resId,
                resName = fortune.audioResName,
                onFinished = {
                    if (!isCancelled) {
                        handlePostVoiceLine(fortune, onComplete)
                    }
                },
                onErrorFallback = {
                    if (!isCancelled) {
                        handlePostVoiceLine(fortune, onComplete)
                    }
                }
            )
        } else {
            Log.w(TAG, "Voice line audio '${fortune.audioResName}' not found in res/raw.")
            _lastErrorMessage.value = "Replik sesi (${fortune.audioResName}) bulunamadı."
            handlePostVoiceLine(fortune, onComplete)
        }
    }

    private fun handlePostVoiceLine(fortune: FortuneLine, onComplete: (() -> Unit)?) {
        if (isCancelled) return

        if (fortune.isGift) {
            playFanfareStage(onComplete)
        } else {
            finishSequence(onComplete)
        }
    }

    private fun playFanfareStage(onComplete: (() -> Unit)?) {
        if (isCancelled) return

        _stage.value = PlaybackStage.FANFARE
        val resId = getRawResourceId(RES_FANFARE)

        if (resId != 0) {
            playRawResource(
                resId = resId,
                resName = RES_FANFARE,
                onFinished = {
                    finishSequence(onComplete)
                },
                onErrorFallback = {
                    finishSequence(onComplete)
                }
            )
        } else {
            Log.w(TAG, "Fanfare audio '$RES_FANFARE' not found.")
            _lastErrorMessage.value = "Fanfar sesi ($RES_FANFARE) bulunamadı."
            finishSequence(onComplete)
        }
    }

    private fun playRawResource(
        resId: Int,
        resName: String,
        onFinished: () -> Unit,
        onErrorFallback: () -> Unit
    ) {
        releaseCurrentPlayer()

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                val afd = context.resources.openRawResourceFd(resId)
                if (afd == null) {
                    throw IllegalStateException("Failed to open AssetFileDescriptor for $resName")
                }
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
            }

            currentPlayer = player

            player.setOnCompletionListener {
                releaseCurrentPlayer()
                mainHandler.post { onFinished() }
            }

            player.setOnErrorListener { mp, what, extra ->
                Log.e(TAG, "MediaPlayer error playing '$resName': what=$what, extra=$extra")
                releaseCurrentPlayer()
                _lastErrorMessage.value = "Ses oynatma hatası ($resName)"
                mainHandler.post { onErrorFallback() }
                true
            }

            player.start()
        } catch (e: Exception) {
            Log.e(TAG, "Exception initializing MediaPlayer for '$resName'", e)
            releaseCurrentPlayer()
            _lastErrorMessage.value = "Ses yüklenemedi: $resName"
            mainHandler.post { onErrorFallback() }
        }
    }

    private fun finishSequence(onComplete: (() -> Unit)?) {
        releaseCurrentPlayer()
        _stage.value = PlaybackStage.IDLE
        mainHandler.post { onComplete?.invoke() }
    }

    /**
     * Instantly halts any ongoing playback and resets state to [PlaybackStage.IDLE].
     */
    fun stop() {
        isCancelled = true
        releaseCurrentPlayer()
        _stage.value = PlaybackStage.IDLE
    }

    /**
     * Cleans up all resources. Call during Activity onDestroy.
     */
    fun release() {
        stop()
    }

    private fun releaseCurrentPlayer() {
        try {
            currentPlayer?.let { player ->
                if (player.isPlaying) {
                    player.stop()
                }
                player.reset()
                player.release()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error releasing MediaPlayer", e)
        } finally {
            currentPlayer = null
        }
    }

    private fun getRawResourceId(resName: String): Int {
        return try {
            context.resources.getIdentifier(resName, "raw", context.packageName)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resolve resource ID for: $resName", e)
            0
        }
    }
}
