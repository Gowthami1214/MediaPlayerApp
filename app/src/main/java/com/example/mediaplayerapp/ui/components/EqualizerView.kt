package com.example.mediaplayerapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun EqualizerView(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 5,
    barWidth: Dp = 4.dp,
    barSpacing: Dp = 3.dp,
    maxHeight: Dp = 24.dp
) {
    val barColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    // Create an infinite transition for animating bar heights
    val transition = rememberInfiniteTransition(label = "Equalizer")

    // Heights will animate between 0.15f and 1.0f of maxHeight if playing
    val animFractions = List(barCount) { index ->
        val duration = 600 + (index * 150)
        val delay = index * 100
        
        if (isPlaying) {
            transition.animateFloat(
                initialValue = 0.15f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(duration, delayMillis = delay, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$index"
            )
        } else {
            remember { mutableFloatStateOf(0.15f) }
        }
    }

    Box(
        modifier = modifier
            .width((barWidth + barSpacing) * barCount - barSpacing)
            .height(maxHeight),
        contentAlignment = Alignment.BottomCenter
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    onDrawWithContent {
                        val wPx = barWidth.toPx()
                        val spacingPx = barSpacing.toPx()
                        val maxHPx = maxHeight.toPx()

                        for (i in 0 until barCount) {
                            val fraction = animFractions[i].value
                            val barHPx = maxHPx * fraction
                            val x = i * (wPx + spacingPx)
                            val y = maxHPx - barHPx

                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(secondaryColor, barColor),
                                    startY = y,
                                    endY = maxHPx
                                ),
                                topLeft = Offset(x, y),
                                size = Size(wPx, barHPx),
                                cornerRadius = CornerRadius(wPx / 2, wPx / 2)
                            )
                        }
                    }
                }
        )
    }
}
