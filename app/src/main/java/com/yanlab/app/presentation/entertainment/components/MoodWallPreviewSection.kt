package com.yanlab.app.presentation.entertainment.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.yanlab.app.domain.entertainment.model.MoodPostPreview
import kotlin.math.max

private val MoodCardWidth = 355.dp
private val MoodCardMinHeight = 130.dp
private val MoodCardSpacing = 12.dp
private val MoodCardShape = RoundedCornerShape(20.dp)
private val MoodCardHorizontalPadding = 16.dp
private val ExpandButtonWidth = 64.dp
private val ScrollbarWidth = 6.dp
private val ScrollbarPadding = 8.dp
private val MoodListMinHeight = MoodCardMinHeight + 32.dp
private val MoodListMaxHeight = MoodCardMinHeight * 3 + MoodCardSpacing * 2 + 48.dp

@Composable
fun MoodWallPreviewSection(
    moodPosts: List<MoodPostPreview>,
    onPublishClick: () -> Unit,
    onViewAllClick: () -> Unit,
    onToggleLike: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val expandedStates = remember { mutableStateMapOf<String, Boolean>() }
    val listState = rememberLazyListState()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val subtitle = if (moodPosts.isEmpty()) {
            "最近还没有小伙伴分享心情"
        } else {
            "最近${moodPosts.size}位小伙伴分享了心情"
        }

        SectionHeader(
            title = "💬 匿名心情墙",
            subtitle = subtitle,
            actionLabel = "写下心情",
            onActionClick = onPublishClick
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = MoodListMinHeight, max = MoodListMaxHeight)
                .clip(RoundedCornerShape(24.dp))
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(MoodCardSpacing),
                contentPadding = PaddingValues(
                    end = ScrollbarWidth + ScrollbarPadding,
                    bottom = MoodCardSpacing
                )
            ) {
                items(moodPosts) { post ->
                    val expanded = expandedStates[post.id] == true
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        MoodPostCard(
                            post = post,
                            expanded = expanded,
                            onToggleExpand = { target ->
                                if (target) {
                                    expandedStates[post.id] = true
                                } else {
                                    expandedStates.remove(post.id)
                                }
                            },
                            onToggleLike = onToggleLike
                        )
                    }
                }
            }

            MoodVerticalScrollbar(
                listState = listState,
                itemCount = moodPosts.size,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = ScrollbarPadding)
            )
        }

        TextButton(
            onClick = onViewAllClick,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("展示全部心情")
        }
    }
}

@Composable
fun MoodPostCard(
    post: MoodPostPreview,
    expanded: Boolean,
    onToggleExpand: (Boolean) -> Unit,
    onToggleLike: (String) -> Unit = {}
) {
    val textStyle = MaterialTheme.typography.bodyLarge
    val textColor = MaterialTheme.colorScheme.onSurface
    val segments = rememberMoodTextSegments(
        text = post.content,
        textStyle = textStyle
    )
    val canExpand = segments.remainder.isNotEmpty()

    if (!canExpand && expanded) {
        LaunchedEffect(post.id) {
            onToggleExpand(false)
        }
    }

    Card(
        modifier = Modifier.width(MoodCardWidth),
        shape = MoodCardShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = MoodCardMinHeight)
                .animateContentSize()
                .padding(
                    horizontal = MoodCardHorizontalPadding,
                    vertical = MoodCardHorizontalPadding
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MoodPostText(
                segments = segments,
                expanded = expanded,
                canExpand = canExpand,
                onToggleExpand = onToggleExpand,
                textStyle = textStyle,
                textColor = textColor
            )

            Text(
                text = post.timeElapsedText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LikeIconText(
                    liked = post.liked,
                    likes = post.likes,
                    onClick = { onToggleLike(post.id) }
                )
                IconText(icon = Icons.Default.Mood, value = post.comforts)
            }
        }
    }
}

@Composable
private fun LikeIconText(
    liked: Boolean,
    likes: Int,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = if (liked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = if (liked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )
        Text(
            text = likes.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MoodPostText(
    segments: MoodTextSegments,
    expanded: Boolean,
    canExpand: Boolean,
    onToggleExpand: (Boolean) -> Unit,
    textStyle: TextStyle,
    textColor: Color
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (segments.firstLine.isNotEmpty()) {
            Text(
                text = segments.firstLine,
                style = textStyle,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }

        when {
            canExpand -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (segments.secondLine.isNotEmpty()) {
                        Text(
                            text = segments.secondLine,
                            style = textStyle,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = true)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f, fill = true))
                    }

                    Text(
                        text = if (expanded) "收起" else "展开",
                        style = textStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .width(ExpandButtonWidth)
                            .clickable { onToggleExpand(!expanded) }
                            .padding(vertical = 2.dp)
                    )
                }

                if (expanded && segments.remainder.isNotEmpty()) {
                    Text(
                        text = segments.remainder,
                        style = textStyle,
                        color = textColor
                    )
                }
            }

            segments.secondLine.isNotEmpty() -> {
                Text(
                    text = segments.secondLine,
                    style = textStyle,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MoodVerticalScrollbar(
    listState: LazyListState,
    itemCount: Int,
    modifier: Modifier = Modifier
) {
    if (itemCount == 0) return
    if (!listState.canScrollForward && !listState.canScrollBackward) return

    val density = LocalDensity.current
    val spacingPx = with(density) { MoodCardSpacing.roundToPx() }
    val itemHeightPx = with(density) { MoodCardMinHeight.roundToPx() }
    val estimatedContentHeightPx =
        max(itemCount * (itemHeightPx + spacingPx) - spacingPx, itemHeightPx)
    val layoutInfo = listState.layoutInfo
    val viewportHeightPx = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    if (viewportHeightPx <= 0) return

    val totalContentHeightPx = max(estimatedContentHeightPx, viewportHeightPx)
    val totalScrollablePx = (totalContentHeightPx - viewportHeightPx).coerceAtLeast(0)
    if (totalScrollablePx == 0) return

    val averageItemExtent = itemHeightPx + spacingPx
    val rawScrollPx =
        listState.firstVisibleItemIndex * averageItemExtent + listState.firstVisibleItemScrollOffset
    val scrollPx = rawScrollPx.coerceIn(0, totalScrollablePx)

    val minHandleHeightPx = with(density) { 24.dp.toPx() }
    val handleHeightPx =
        (viewportHeightPx.toFloat() / totalContentHeightPx.toFloat()) * viewportHeightPx.toFloat()
    val clampedHandleHeightPx = handleHeightPx.coerceIn(minHandleHeightPx, viewportHeightPx.toFloat())
    val maxHandleOffset = (viewportHeightPx - clampedHandleHeightPx).coerceAtLeast(0f)
    val handleOffset =
        if (totalScrollablePx == 0) 0f else (scrollPx.toFloat() / totalScrollablePx.toFloat()) * maxHandleOffset

    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    val handleColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)

    Canvas(
        modifier = modifier.width(ScrollbarWidth)
    ) {
        val corner = CornerRadius(x = size.width / 2f, y = size.width / 2f)
        drawRoundRect(
            color = trackColor,
            cornerRadius = corner
        )
        drawRoundRect(
            color = handleColor,
            topLeft = Offset(x = 0f, y = handleOffset),
            size = Size(width = size.width, height = clampedHandleHeightPx),
            cornerRadius = corner
        )
    }
}

@Composable
private fun rememberMoodTextSegments(
    text: String,
    textStyle: TextStyle
): MoodTextSegments {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val firstLineWidthPx = with(density) {
        (MoodCardWidth - MoodCardHorizontalPadding * 2).roundToPx().coerceAtLeast(0)
    }
    val secondLineWidthPx = with(density) {
        (MoodCardWidth - MoodCardHorizontalPadding * 2 - ExpandButtonWidth).roundToPx()
            .coerceAtLeast(0)
    }

    return remember(text, textStyle, firstLineWidthPx, secondLineWidthPx) {
        computeMoodTextSegments(
            text = text,
            textStyle = textStyle,
            measurer = textMeasurer,
            firstLineWidthPx = firstLineWidthPx,
            secondLineWidthPx = secondLineWidthPx
        )
    }
}

private fun computeMoodTextSegments(
    text: String,
    textStyle: TextStyle,
    measurer: androidx.compose.ui.text.TextMeasurer,
    firstLineWidthPx: Int,
    secondLineWidthPx: Int
): MoodTextSegments {
    if (text.isBlank() || firstLineWidthPx <= 0) {
        val cleaned = text.trim()
        return MoodTextSegments(
            firstLine = cleaned,
            secondLine = "",
            remainder = ""
        )
    }

    val sanitized = text.replace("\r\n", "\n").trimStart('\n', '\r')
    if (sanitized.isEmpty()) {
        return MoodTextSegments("", "", "")
    }

    val firstResult = measurer.measure(
        text = AnnotatedString(sanitized),
        style = textStyle,
        constraints = Constraints(maxWidth = firstLineWidthPx),
        maxLines = 1
    )
    val firstEnd = if (firstResult.lineCount > 0) {
        firstResult.getLineEnd(0, visibleEnd = true)
    } else {
        sanitized.length
    }

    val firstLine = sanitized.substring(0, firstEnd).trimEnd('\n', '\r')
    var remainder = sanitized.substring(firstEnd)
        .trimStart('\n', '\r', ' ')

    if (remainder.isEmpty()) {
        return MoodTextSegments(firstLine = firstLine, secondLine = "", remainder = "")
    }

    if (secondLineWidthPx <= 0) {
        return MoodTextSegments(
            firstLine = firstLine,
            secondLine = "",
            remainder = remainder
        )
    }

    val secondResult = measurer.measure(
        text = AnnotatedString(remainder),
        style = textStyle,
        constraints = Constraints(maxWidth = secondLineWidthPx),
        maxLines = 1
    )
    val secondEnd = if (secondResult.lineCount > 0) {
        secondResult.getLineEnd(0, visibleEnd = true)
    } else {
        remainder.length
    }

    val secondLine = remainder.substring(0, secondEnd).trimEnd('\n', '\r')
    remainder = remainder.substring(secondEnd).trimStart('\n', '\r', ' ')

    return MoodTextSegments(
        firstLine = firstLine,
        secondLine = secondLine,
        remainder = remainder
    )
}

private data class MoodTextSegments(
    val firstLine: String,
    val secondLine: String,
    val remainder: String
)

@Composable
private fun IconText(
    icon: ImageVector,
    value: Int? = null,
    text: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text ?: value?.toString().orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
