package com.yanlab.app.presentation.ai.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.yanlab.app.domain.ai.model.AssistantMood
import com.yanlab.app.domain.ai.model.AssistantState
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun SmartAssistant(
    state: AssistantState,
    position: Pair<Float, Float>,
    modifier: Modifier = Modifier,
    onPositionChange: (Float, Float) -> Unit,
    onClick: () -> Unit
) {
    BoxWithConstraints(modifier = modifier) {
        val density = LocalDensity.current
        val maxWidthPx = max(1f, with(density) { maxWidth.toPx() })
        val maxHeightPx = max(1f, with(density) { maxHeight.toPx() })

        var dragOffset by remember { mutableStateOf(Offset.Zero) }

        val targetX = position.first.coerceIn(0.05f, 0.95f) * maxWidthPx + dragOffset.x
        val targetY = position.second.coerceIn(0.05f, 0.9f) * maxHeightPx + dragOffset.y

        val animatedX by animateFloatAsState(targetX, label = "assistantX")
        val animatedY by animateFloatAsState(targetY, label = "assistantY")

        val pointerModifier = Modifier.pointerInput(state.status) {
            detectDragGestures(
                onDragEnd = {
                    val newX = (animatedX / maxWidthPx).coerceIn(0.05f, 0.95f)
                    val newY = (animatedY / maxHeightPx).coerceIn(0.05f, 0.9f)
                    dragOffset = Offset.Zero
                    onPositionChange(newX, newY)
                }
            ) { _, dragAmount ->
                dragOffset += dragAmount
            }
        }

        Text(
            text = moodEmoji(state.mood),
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier
                .offset { IntOffset(animatedX.roundToInt(), animatedY.roundToInt()) }
                .padding(12.dp)
                .then(pointerModifier)
                .clickable(onClick = onClick)
        )
    }
}

private fun moodEmoji(mood: AssistantMood): String = when (mood) {
    AssistantMood.THINKING -> "🤔"
    AssistantMood.SPEAKING -> "🗣️"
    AssistantMood.ALERT -> "⚡"
    AssistantMood.SLEEPING -> "💤"
    AssistantMood.OFFLINE -> "🌙"
    else -> "😊"
}
