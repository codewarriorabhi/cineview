package com.example.cineview.ui.screens.player

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.Tracks
import com.example.cineview.domain.usecase.GetVideoByIdUseCase
import com.example.cineview.domain.usecase.GetVideosUseCase
import com.example.cineview.domain.usecase.UpdatePlaybackPositionUseCase
import com.example.cineview.player.manager.PlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getVideoByIdUseCase: GetVideoByIdUseCase,
    private val getVideosUseCase: GetVideosUseCase,
    private val updatePlaybackPositionUseCase: UpdatePlaybackPositionUseCase,
    val playerManager: PlayerManager
) : ViewModel() {

    private val videoId: Long = checkNotNull(savedStateHandle["videoId"])

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState = _uiState.asStateFlow()

    private var controlsTimerJob: Job? = null

    init {
        loadVideosAndStart()
        observeErrors()
        observeTracks()
        observeSleepTimer()
        observeBuffering()
    }

    private fun loadVideosAndStart() {
        viewModelScope.launch {
            // Get all videos to enable "Next" functionality
            getVideosUseCase().collect { allVideos ->
                val currentVideo = allVideos.find { it.id == videoId }
                currentVideo?.let { video ->
                    playerManager.playVideos(allVideos, allVideos.indexOf(video))
                    _uiState.update { it.copy(video = video) }
                }
            }
        }
    }

    private fun observeBuffering() {
        viewModelScope.launch {
            playerManager.isBuffering.collect { isBuffering ->
                _uiState.update { it.copy(isBuffering = isBuffering) }
            }
        }
    }

    private fun observeTracks() {
        viewModelScope.launch {
            playerManager.tracks.collect { tracks ->
                _uiState.update { it.copy(tracks = tracks) }
            }
        }
    }

    private fun observeSleepTimer() {
        viewModelScope.launch {
            playerManager.sleepTimerRemaining.collect { remaining ->
                _uiState.update { it.copy(sleepTimerRemaining = remaining) }
            }
        }
    }

    private fun observeErrors() {
        viewModelScope.launch {
            playerManager.error.collect { error ->
                _uiState.update { it.copy(error = error) }
            }
        }
    }

    fun onTogglePlayPause() {
        if (playerManager.player.playbackState == Player.STATE_ENDED) {
            playerManager.seekTo(0)
            playerManager.play()
        } else {
            if (playerManager.player.isPlaying) {
                playerManager.pause()
            } else {
                playerManager.play()
            }
        }
        resetControlsTimer()
    }

    fun onSeek(position: Long) {
        playerManager.seekTo(position)
        resetControlsTimer()
    }

    fun onSeekForward() {
        onSeek(playerManager.player.currentPosition + 10000)
        showOverlay(GestureType.SEEK, "+10s")
    }

    fun onSeekBackward() {
        onSeek(playerManager.player.currentPosition - 10000)
        showOverlay(GestureType.SEEK, "-10s")
    }

    fun onBrightnessChange(delta: Float) {
        val newBrightness = (uiState.value.brightness - delta).coerceIn(0f, 1f)
        _uiState.update { it.copy(brightness = newBrightness) }
        showOverlay(GestureType.BRIGHTNESS, "${(newBrightness * 100).toInt()}%")
    }

    fun onVolumeChange(delta: Float) {
        val newVolume = (uiState.value.volume - delta).coerceIn(0f, 1f)
        _uiState.update { it.copy(volume = newVolume) }
        playerManager.player.volume = newVolume
        showOverlay(GestureType.VOLUME, "${(newVolume * 100).toInt()}%")
    }

    private var overlayJob: Job? = null
    private fun showOverlay(type: GestureType, value: String) {
        overlayJob?.cancel()
        _uiState.update { it.copy(activeGesture = type, gestureValue = value) }
        overlayJob = viewModelScope.launch {
            delay(1000)
            _uiState.update { it.copy(activeGesture = null, gestureValue = "") }
        }
    }

    fun onToggleControls() {
        _uiState.update { it.copy(showControls = !it.showControls) }
        if (_uiState.value.showControls) {
            resetControlsTimer()
        }
    }

    private fun resetControlsTimer() {
        controlsTimerJob?.cancel()
        controlsTimerJob = viewModelScope.launch {
            delay(3000)
            _uiState.update { it.copy(showControls = false) }
        }
    }

    fun onToggleResizeMode() {
        val modes = listOf(0, 3, 4)
        _uiState.update { state ->
            val nextIndex = (modes.indexOf(state.resizeMode) + 1) % modes.size
            state.copy(resizeMode = modes[nextIndex])
        }
        resetControlsTimer()
    }

    fun onRotate() {
        _uiState.update { it.copy(rotation = (it.rotation + 90f) % 360f) }
        resetControlsTimer()
    }

    fun onToggleLock() {
        _uiState.update { it.copy(isLocked = !it.isLocked, showControls = it.isLocked) }
    }

    fun onToggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun onSelectTrack(trackGroup: TrackGroup, trackIndex: Int) {
        playerManager.setTrackSelection(trackGroup, trackIndex)
    }

    fun onSetSleepTimer(minutes: Int) {
        playerManager.startSleepTimer(minutes)
    }

    fun onSetPlaybackSpeed(speed: Float) {
        playerManager.setPlaybackSpeed(speed)
        resetControlsTimer()
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            updatePlaybackPositionUseCase(videoId, playerManager.player.currentPosition)
        }
    }
}

enum class GestureType {
    VOLUME, BRIGHTNESS, SEEK
}

data class PlayerUiState(
    val video: com.example.cineview.domain.model.Video? = null,
    val isLocked: Boolean = false,
    val isFullscreen: Boolean = false,
    val isBuffering: Boolean = false,
    val showControls: Boolean = true,
    val brightness: Float = 0.5f,
    val volume: Float = 0.5f,
    val resizeMode: Int = 0,
    val rotation: Float = 0f,
    val error: String? = null,
    val tracks: Tracks? = null,
    val sleepTimerRemaining: Long? = null,
    val activeGesture: GestureType? = null,
    val gestureValue: String = ""
)
