package com.example.cineview.ui.screens.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cineview.domain.model.Video
import com.example.cineview.ui.components.SnakeTimeline

@Composable
fun PlayerControls(
    video: Video?,
    isPlaying: Boolean,
    position: Long,
    duration: Long,
    isLocked: Boolean,
    isBuffering: Boolean,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onBackClick: () -> Unit,
    onLockClick: () -> Unit,
    onRotateClick: () -> Unit,
    onResizeModeClick: () -> Unit,
    onSpeedClick: () -> Unit,
    onSubtitleClick: () -> Unit,
    onAudioClick: () -> Unit,
    onTimerClick: () -> Unit,
    onPipClick: () -> Unit,
    isFullscreen: Boolean,
    onFullscreenClick: () -> Unit,
    onForwardClick: () -> Unit,
    onReplayClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    if (isLocked) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.CenterStart
        ) {
            LockToggleButton(
                isLocked = true,
                onUnlock = onLockClick,
                modifier = Modifier.padding(24.dp)
            )
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f))
    ) {
        // --- TOP SECTION ---
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Title Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = video?.title ?: "",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .basicMarquee(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Sub-header Icons Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onTimerClick) {
                    Icon(Icons.Default.Timer, contentDescription = "Sleep Timer", tint = Color.White)
                }
                IconButton(onClick = onSubtitleClick) {
                    Icon(Icons.Default.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                }
                IconButton(onClick = onAudioClick) {
                    Icon(Icons.Default.Audiotrack, contentDescription = "Audio Tracks", tint = Color.White)
                }
                
                LockToggleButton(
                    isLocked = false,
                    onLock = onLockClick
                )
            }
        }

        // --- CENTER CONTROLS ---
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(48.dp)
        ) {
            // Replay 10s
            IconButton(
                onClick = onReplayClick,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.Replay10,
                    contentDescription = "Replay 10s",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Play/Pause
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }

            // Forward 10s
            IconButton(
                onClick = onForwardClick,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.Forward10,
                    contentDescription = "Forward 10s",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // --- BOTTOM CONTROLS ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Bottom Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onRotateClick) {
                    Icon(Icons.Default.RotateRight, contentDescription = "Rotate", tint = Color.White)
                }
                IconButton(onClick = onResizeModeClick) {
                    Icon(Icons.Default.AspectRatio, contentDescription = "Resize", tint = Color.White)
                }
                IconButton(onClick = onFullscreenClick) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = Color.White
                    )
                }
                IconButton(onClick = onPipClick) {
                    Icon(Icons.Default.PictureInPicture, contentDescription = "PiP", tint = Color.White)
                }
                IconButton(onClick = onSpeedClick) {
                    Icon(Icons.Default.Speed, contentDescription = "Speed", tint = Color.White)
                }
            }

            // Custom Snake Timeline
            SnakeTimeline(
                position = position,
                duration = duration,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                onSeek = onSeek,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
fun LockToggleButton(
    isLocked: Boolean,
    onLock: () -> Unit = {},
    onUnlock: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var progress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000),
        label = "LockProgress"
    )

    LaunchedEffect(progress) {
        if (progress >= 1f) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (isLocked) onUnlock() else onLock()
            progress = 0f
        }
    }

    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.4f))
            .pointerInput(isLocked) {
                detectTapGestures(
                    onPress = {
                        progress = 1f
                        tryAwaitRelease()
                        progress = 0f
                    },
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = if (isLocked) Color.Green else Color.White,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = 4.dp.toPx())
            )
        }
        Icon(
            imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
            contentDescription = if (isLocked) "Unlock" else "Lock",
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}
