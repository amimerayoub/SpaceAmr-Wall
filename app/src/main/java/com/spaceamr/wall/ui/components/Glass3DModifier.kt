package com.spaceamr.wall.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.launch

/**
 * 3D tilt interaction modifier.
 * On drag/touch move → applies perspective rotation (4–6 degrees).
 * Spring physics return to neutral position.
 * Returns tilt offset for dynamic light reflection placement.
 */
fun Modifier.glass3DTilt(
    maxTiltDegrees: Float = 5f,
    enabled: Boolean = true,
    onTiltChanged: ((Float, Float) -> Unit)? = null
): Modifier = composed {
    if (!enabled) return@composed this

    val scope = rememberCoroutineScope()
    val tiltX = remember { Animatable(0f) }
    val tiltY = remember { Animatable(0f) }
    var size by remember { mutableStateOf(IntSize.Zero) }

    this
        .onSizeChanged { size = it }
        .pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = {
                    scope.launch {
                        launch {
                            tiltX.animateTo(
                                0f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        }
                        launch {
                            tiltY.animateTo(
                                0f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        }
                    }
                    onTiltChanged?.invoke(0f, 0f)
                },
                onDragCancel = {
                    scope.launch {
                        launch { tiltX.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }
                        launch { tiltY.animateTo(0f, spring(stiffness = Spring.StiffnessLow)) }
                    }
                    onTiltChanged?.invoke(0f, 0f)
                }
            ) { change, dragAmount ->
                change.consume()
                if (size.width > 0 && size.height > 0) {
                    val normalizedX = (dragAmount.x / size.width) * maxTiltDegrees * 2f
                    val normalizedY = (dragAmount.y / size.height) * maxTiltDegrees * 2f

                    scope.launch {
                        launch {
                            tiltY.animateTo(
                                (tiltY.value + normalizedX).coerceIn(-maxTiltDegrees, maxTiltDegrees),
                                spring(stiffness = Spring.StiffnessHigh)
                            )
                        }
                        launch {
                            tiltX.animateTo(
                                (tiltX.value - normalizedY).coerceIn(-maxTiltDegrees, maxTiltDegrees),
                                spring(stiffness = Spring.StiffnessHigh)
                            )
                        }
                    }
                    onTiltChanged?.invoke(tiltX.value, tiltY.value)
                }
            }
        }
        .graphicsLayer {
            rotationX = tiltX.value
            rotationY = tiltY.value
            cameraDistance = 12f * density
        }
}

/**
 * Smooth parallax offset based on scroll position.
 */
fun Modifier.parallaxOffset(
    scrollOffset: Float,
    intensity: Float = 0.15f
): Modifier = graphicsLayer {
    translationY = scrollOffset * intensity
}
