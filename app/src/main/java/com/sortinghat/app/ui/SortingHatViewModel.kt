package com.sortinghat.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sortinghat.app.audio.PlaybackStage
import com.sortinghat.app.audio.SortingAudioPlayer
import com.sortinghat.app.data.FortuneLine
import com.sortinghat.app.data.FortuneRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * UI State for the SortingHat screen.
 */
data class SortingHatUiState(
    val currentFortune: FortuneLine? = null,
    val playbackStage: PlaybackStage = PlaybackStage.IDLE,
    val sortCount: Int = 0,
    val giftCount: Int = 0,
    val statusNotification: String? = null
) {
    val isPlaying: Boolean
        get() = playbackStage != PlaybackStage.IDLE
}

/**
 * ViewModel managing fortune selection, audio playback coordination, and session statistics.
 */
class SortingHatViewModel(
    application: Application,
    private val repository: FortuneRepository,
    private val audioPlayer: SortingAudioPlayer
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repository = FortuneRepository(),
        audioPlayer = SortingAudioPlayer(application)
    )

    private val _state = MutableStateFlow(SortingHatUiState())

    val uiState: StateFlow<SortingHatUiState> = combine(
        _state,
        audioPlayer.stage,
        audioPlayer.lastErrorMessage
    ) { state, stage, errorMsg ->
        state.copy(
            playbackStage = stage,
            statusNotification = errorMsg ?: state.statusNotification
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SortingHatUiState()
    )

    /**
     * Triggers the fortune selection and starts the audio chain sequence.
     * Safe against rapid repeated clicks while playback is active.
     */
    fun triggerSort() {
        if (_state.value.playbackStage != PlaybackStage.IDLE) {
            return
        }

        val fortune = repository.getRandomFortune()
        _state.update { current ->
            current.copy(
                currentFortune = fortune,
                sortCount = current.sortCount + 1,
                giftCount = if (fortune.isGift) current.giftCount + 1 else current.giftCount,
                statusNotification = null
            )
        }

        audioPlayer.playSequence(fortune)
    }

    /**
     * Emergency stop: instantly halts all playing audio.
     */
    fun stopAudio() {
        audioPlayer.stop()
    }

    /**
     * Clears any transient status banner message.
     */
    fun dismissNotification() {
        _state.update { it.copy(statusNotification = null) }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
