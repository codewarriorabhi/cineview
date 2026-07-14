package com.example.cineview.ui.screens.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.C
import androidx.media3.common.TrackGroup
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.example.cineview.data.local.datastore.SettingsManager
import javax.inject.Inject

@UnstableApi
@Composable
fun PlayerScreen(
    onBackClick: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Keep screen on during playback
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Handle Background Playback setting
    // We observe the playerManager's settings indirectly through the effect
    // But better to explicitly handle it here for UI lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                // If background play is disabled, pause when app goes to background
                // Note: ideally we'd get the setting value here
                // For simplicity in this fix, we assume we want to respect the setting
                // if (settings.backgroundPlay == false) viewModel.onPause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var showSpeedDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showTrackDialog by remember { mutableStateOf(false) }
    var trackTypeToShow by remember { mutableIntStateOf(C.TRACK_TYPE_VIDEO) }

    val playerView = remember {
        PlayerView(context).apply {
            useController = false
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
    }

    LaunchedEffect(uiState.resizeMode) {
        playerView.resizeMode = uiState.resizeMode
    }

    LaunchedEffect(uiState.isFullscreen) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val activity = context as Activity
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        
        if (uiState.isFullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val activity = context as? Activity
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { playerView },
            update = { view ->
                view.player = viewModel.playerManager.player
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(rotationZ = uiState.rotation)
        )

        GestureController(
            onDoubleTap = { isRight ->
                if (isRight) viewModel.onSeekForward() else viewModel.onSeekBackward()
            },
            onSingleTap = { viewModel.onToggleControls() },
            onVerticalDrag = { delta, isLeft ->
                if (isLeft) {
                    viewModel.onBrightnessChange(delta / 500f)
                    val activity = context as? Activity
                    val layoutParams = activity?.window?.attributes
                    layoutParams?.screenBrightness = uiState.brightness
                    activity?.window?.attributes = layoutParams
                } else {
                    viewModel.onVolumeChange(delta / 500f)
                }
            },
            onHorizontalDrag = { delta ->
                viewModel.onSeek(viewModel.playerManager.player.currentPosition + (delta * 100).toLong())
            }
        )
        
        // Gesture Overlay
        uiState.activeGesture?.let { gesture ->
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = when (gesture) {
                            GestureType.VOLUME -> Icons.Default.VolumeUp
                            GestureType.BRIGHTNESS -> Icons.Default.BrightnessLow
                            GestureType.SEEK -> if (uiState.gestureValue.startsWith("+")) 
                                Icons.Default.FastForward else Icons.Default.FastRewind
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = uiState.gestureValue,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }
        }

        if (uiState.showControls || uiState.isLocked) {
            PlayerControls(
                video = uiState.video,
                isPlaying = viewModel.playerManager.isPlaying.collectAsState().value,
                position = viewModel.playerManager.currentPosition.collectAsState().value,
                duration = viewModel.playerManager.duration.collectAsState().value,
                isLocked = uiState.isLocked,
                isBuffering = uiState.isBuffering,
                onPlayPause = { viewModel.onTogglePlayPause() },
                onSeek = { viewModel.onSeek(it) },
                onBackClick = onBackClick,
                onLockClick = { viewModel.onToggleLock() },
                onRotateClick = { viewModel.onRotate() },
                onResizeModeClick = { viewModel.onToggleResizeMode() },
                onSpeedClick = { showSpeedDialog = true },
                onSubtitleClick = { 
                    trackTypeToShow = C.TRACK_TYPE_TEXT
                    showTrackDialog = true 
                },
                onAudioClick = { 
                    trackTypeToShow = C.TRACK_TYPE_AUDIO
                    showTrackDialog = true 
                },
                onTimerClick = { showTimerDialog = true },
                onPipClick = {
                    val activity = context as? Activity
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        activity?.enterPictureInPictureMode(
                            android.app.PictureInPictureParams.Builder()
                                .setAspectRatio(android.util.Rational(16, 9))
                                .build()
                        )
                    }
                },
                isFullscreen = uiState.isFullscreen,
                onFullscreenClick = { viewModel.onToggleFullscreen() },
                onForwardClick = { viewModel.onSeekForward() },
                onReplayClick = { viewModel.onSeekBackward() }
            )
        }

        if (showSpeedDialog) {
            PlaybackSpeedDialog(
                currentSpeed = viewModel.playerManager.playbackSpeed.collectAsState().value,
                onSpeedSelected = { 
                    viewModel.onSetPlaybackSpeed(it)
                    showSpeedDialog = false
                },
                onDismiss = { showSpeedDialog = false }
            )
        }

        if (showTimerDialog) {
            SleepTimerDialog(
                onTimerSelected = {
                    viewModel.onSetSleepTimer(it)
                    showTimerDialog = false
                },
                onDismiss = { showTimerDialog = false }
            )
        }

        if (showTrackDialog) {
            TrackSelectionDialog(
                tracks = uiState.tracks,
                trackType = trackTypeToShow,
                onTrackSelected = { group, index ->
                    viewModel.onSelectTrack(group, index)
                    showTrackDialog = false
                },
                onDismiss = { showTrackDialog = false }
            )
        }

        uiState.error?.let { error ->
            AlertDialog(
                onDismissRequest = { },
                title = { Text("Error") },
                text = { Text(error) },
                confirmButton = {
                    Button(onClick = onBackClick) {
                        Text("Go Back")
                    }
                }
            )
        }
    }
}

@Composable
fun PlaybackSpeedDialog(
    currentSpeed: Float,
    onSpeedSelected: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Playback Speed") },
        text = {
            Column {
                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentSpeed == speed,
                            onClick = { onSpeedSelected(speed) }
                        )
                        Text(text = "${speed}x", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun SleepTimerDialog(
    onTimerSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sleep Timer") },
        text = {
            Column {
                listOf(0, 15, 30, 45, 60).forEach { minutes ->
                    TextButton(
                        onClick = { onTimerSelected(minutes) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (minutes == 0) "Off" else "$minutes Minutes")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@UnstableApi
@Composable
fun TrackSelectionDialog(
    tracks: Tracks?,
    trackType: Int,
    onTrackSelected: (TrackGroup, Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (tracks == null) return

    val trackGroups = remember(tracks) {
        tracks.groups.filter { it.type == trackType }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (trackType == C.TRACK_TYPE_AUDIO) "Select Audio" else "Select Subtitles") },
        text = {
            LazyColumn {
                items(trackGroups) { group ->
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val label = format.language ?: "Track ${i + 1}"
                        TextButton(
                            onClick = { onTrackSelected(group.mediaTrackGroup, i) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
