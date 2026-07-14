package com.example.cineview.ui.screens.player

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun GestureController(
    modifier: Modifier = Modifier,
    onDoubleTap: (Boolean) -> Unit, // true for right, false for left
    onSingleTap: () -> Unit,
    onVerticalDrag: (Float, Boolean) -> Unit, // distance, isLeft
    onHorizontalDrag: (Float) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onSingleTap() },
                    onDoubleTap = { offset ->
                        onDoubleTap(offset.x > size.width / 2)
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (Math.abs(dragAmount.x) > Math.abs(dragAmount.y)) {
                            onHorizontalDrag(dragAmount.x)
                        } else {
                            onVerticalDrag(dragAmount.y, change.position.x < size.width / 2)
                        }
                    }
                )
            }
    )
}
