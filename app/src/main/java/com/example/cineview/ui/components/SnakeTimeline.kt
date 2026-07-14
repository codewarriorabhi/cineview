package com.example.cineview.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SnakeTimeline(
    modifier: Modifier = Modifier,
    position: Long,
    duration: Long,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onSeek: (Long) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var isDragging by remember { mutableStateOf(false) }
    var dragPosition by remember { mutableLongStateOf(0L) }
    
    // Animation for the "snake" movement effect
    val infiniteTransition = rememberInfiniteTransition(label = "snake_movement")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    // Breathing effect for buffering
    val breathingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    // Tongue animation
    val tongueLength by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tongue"
    )

    val currentPos = if (isDragging) dragPosition else position
    val progress = if (duration > 0) currentPos.toFloat() / duration else 0f
    
    val premiumRed = Color(0xFFE53935)
    val headColor = Color(0xFFFF5252)
    val glowColor = premiumRed.copy(alpha = 0.6f)

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .pointerInput(duration) {
                    detectTapGestures(
                        onPress = { offset ->
                            isDragging = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val newPos = (offset.x / size.width).coerceIn(0f, 1f) * duration
                            dragPosition = newPos.toLong()
                            try {
                                awaitRelease()
                            } finally {
                                isDragging = false
                                onSeek(dragPosition)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    )
                }
                .pointerInput(duration) {
                    detectDragGestures(
                        onDragStart = { 
                            isDragging = true 
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onDragEnd = {
                            isDragging = false
                            onSeek(dragPosition)
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDragCancel = { isDragging = false },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val width = size.width
                            val deltaProgress = dragAmount.x / width
                            val newProgress = (dragPosition.toFloat() / duration + deltaProgress).coerceIn(0f, 1f)
                            dragPosition = (newProgress * duration).toLong()
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerY = size.height / 2
                val trackHeight = 6.dp.toPx()
                val width = size.width
                val amplitude = 4.dp.toPx()
                
                // 1. Draw Background Track
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.15f),
                    topLeft = Offset(0f, centerY - trackHeight / 2),
                    size = Size(width, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2)
                )

                // 2. Draw Snake Body (Path with sine wave)
                val snakeEndX = width * progress
                if (progress > 0) {
                    val bodyPath = Path()
                    bodyPath.moveTo(0f, centerY)
                    
                    val segments = 100
                    val step = snakeEndX / segments
                    
                    for (i in 1..segments) {
                        val x = i * step
                        // S-curve frequency based on phase
                        val y = centerY + sin(x * 0.05f + phase) * amplitude * (if (isPlaying) 1f else 0.1f)
                        bodyPath.lineTo(x, y.toFloat())
                    }

                    drawPath(
                        path = bodyPath,
                        color = premiumRed,
                        style = Stroke(width = trackHeight, cap = StrokeCap.Round)
                    )

                    // 3. Draw Scales/Dots on Body
                    val dotSpacing = 20.dp.toPx()
                    var currentDotX = (phase * 10) % dotSpacing
                    while (currentDotX < snakeEndX - 10.dp.toPx()) {
                        if (currentDotX > 5.dp.toPx()) {
                            val dotY = centerY + sin(currentDotX * 0.05f + phase) * amplitude * (if (isPlaying) 1f else 0.1f)
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.4f),
                                radius = 1.5.dp.toPx(),
                                center = Offset(currentDotX, dotY.toFloat())
                            )
                        }
                        currentDotX += dotSpacing
                    }
                }

                // 4. Draw Snake Head
                if (duration > 0) {
                    val headX = snakeEndX
                    val headY = centerY + sin(headX * 0.05f + phase) * amplitude * (if (isPlaying) 1f else 0.1f)
                    
                    val headWidth = 14.dp.toPx()
                    val headHeight = 18.dp.toPx()

                    // Glow effect (Stronger if buffering)
                    val currentGlowAlpha = if (isBuffering) breathingAlpha else 0.4f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = currentGlowAlpha), Color.Transparent),
                            center = Offset(headX, headY.toFloat()),
                            radius = 24.dp.toPx()
                        ),
                        radius = 24.dp.toPx(),
                        center = Offset(headX, headY.toFloat())
                    )

                    // Tongue (only if moving/playing)
                    if (isPlaying || isDragging) {
                        val tonguePath = Path().apply {
                            moveTo(headX, headY.toFloat())
                            lineTo(headX + 10.dp.toPx() + tongueLength.dp.toPx(), headY.toFloat() - 4.dp.toPx())
                            moveTo(headX, headY.toFloat())
                            lineTo(headX + 10.dp.toPx() + tongueLength.dp.toPx(), headY.toFloat() + 4.dp.toPx())
                        }
                        drawPath(
                            path = tonguePath,
                            color = Color.Red,
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Head Shape (Diamond/Arrow)
                    val headPath = Path().apply {
                        moveTo(headX + headWidth/2, headY.toFloat()) // Tip
                        lineTo(headX - headWidth/2, headY.toFloat() - headHeight/2)
                        lineTo(headX - headWidth/3, headY.toFloat())
                        lineTo(headX - headWidth/2, headY.toFloat() + headHeight/2)
                        close()
                    }
                    drawPath(path = headPath, color = headColor)

                    // Eyes
                    drawCircle(
                        color = Color.Black,
                        radius = 2.dp.toPx(),
                        center = Offset(headX - 2.dp.toPx(), headY.toFloat() - 3.dp.toPx())
                    )
                    drawCircle(
                        color = Color.Black,
                        radius = 2.dp.toPx(),
                        center = Offset(headX - 2.dp.toPx(), headY.toFloat() + 3.dp.toPx())
                    )
                }
            }

            // Preview time while dragging
            if (isDragging) {
                Surface(
                    color = Color.Black.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (progress * 200).dp.coerceAtMost(300.dp))
                ) {
                    Text(
                        text = formatTime(dragPosition),
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Time Labels
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(currentPos),
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
            val remainingTime = duration - currentPos
            Text(
                text = "-${formatTime(remainingTime)}",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    
    return if (hours > 0) {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
