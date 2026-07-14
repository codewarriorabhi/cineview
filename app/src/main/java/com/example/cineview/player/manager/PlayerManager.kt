package com.example.cineview.player.manager

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import com.example.cineview.data.local.datastore.SettingsManager
import com.example.cineview.data.local.datastore.UserSettings
import com.example.cineview.domain.model.Video
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsManager: SettingsManager,
    val player: ExoPlayer
) {
    private var currentSettings: UserSettings? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration = _duration.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed = _playbackSpeed.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering = _isBuffering.asStateFlow()

    private val _tracks = MutableStateFlow<Tracks?>(null)
    val tracks = _tracks.asStateFlow()

    private val _sleepTimerRemaining = MutableStateFlow<Long?>(null)
    val sleepTimerRemaining = _sleepTimerRemaining.asStateFlow()

    private var sleepTimerJob: Job? = null
    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    init {
        scope.launch {
            settingsManager.settingsFlow.collectLatest {
                currentSettings = it
            }
        }

        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
                if (isPlaying) {
                    startProgressPolling()
                } else {
                    stopProgressPolling()
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                _isBuffering.value = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    _duration.value = player.duration
                    _currentPosition.value = player.currentPosition
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    if (currentSettings?.autoPlay == false) {
                        player.pause()
                    }
                }
            }

            override fun onPlayerError(e: PlaybackException) {
                _error.value = e.localizedMessage ?: "An unknown error occurred"
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                _currentPosition.value = newPosition.positionMs
            }

            override fun onTracksChanged(tracks: Tracks) {
                _tracks.value = tracks
            }
        })
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                _currentPosition.value = player.currentPosition
                delay(200)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        _currentPosition.value = player.currentPosition
    }

    fun setTrackSelection(trackGroup: TrackGroup, trackIndex: Int) {
        val parameters = player.trackSelectionParameters
            .buildUpon()
            .setOverrideForType(TrackSelectionOverride(trackGroup, trackIndex))
            .build()
        player.trackSelectionParameters = parameters
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes == 0) {
            _sleepTimerRemaining.value = null
            return
        }
        
        var millis = minutes * 60 * 1000L
        sleepTimerJob = scope.launch {
            while (millis > 0) {
                _sleepTimerRemaining.value = millis
                delay(1000)
                millis -= 1000
            }
            player.pause()
            _sleepTimerRemaining.value = null
        }
    }

    fun playVideos(videos: List<Video>, startIndex: Int) {
        val items = videos.map { video ->
            MediaItem.Builder()
                .setUri(video.uri)
                .setMediaMetadata(
                    androidx.media3.common.MediaMetadata.Builder()
                        .setTitle(video.title)
                        .setArtist(video.folderName)
                        .build()
                )
                .build()
        }
        player.setMediaItems(items, startIndex, videos[startIndex].lastPlayedPosition)
        player.prepare()
        player.play()
    }

    fun pause() = player.pause()
    fun play() = player.play()
    fun seekTo(position: Long) = player.seekTo(position)
    
    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        player.playbackParameters = PlaybackParameters(speed)
    }

    fun release() {
        player.release()
    }
}
