package com.yanlab.app.presentation.entertainment.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yanlab.app.domain.entertainment.model.MoodPostPreview

private val MoodCardWidth = 355.dp
private val MoodCardHeight = 130.dp
private val MoodListMaxHeight = MoodCardHeight * 3 + 60.dp

@Composable
fun MoodWallPreviewSection(
    moodPosts: List<MoodPostPreview>,
    onPublishClick: () -> Unit,
    onViewAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expandedStates = remember { mutableStateMapOf<String, Boolean>() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = "匿名心情墙",
            subtitle = "最近 ${moodPosts.size} 位小伙伴分享了心情",
            actionLabel = "写下心情",
            onActionClick = onPublishClick
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(
                    min = MoodCardHeight + 32.dp,
                    max = MoodListMaxHeight
                )
                .clip(RoundedCornerShape(24.dp))
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(end = 12.dp, bottom = 12.dp)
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
                            onToggleExpand = { expandedStates[post.id] = !expanded }
                        )
                    }
                }
            }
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
private fun MoodPostCard(
    post: MoodPostPreview,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .width(MoodCardWidth)
                .heightIn(min = MoodCardHeight)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (expanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                TextButton(
                    onClick = onToggleExpand,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(text = if (expanded) "收起" else "展开")
                }
            }

            Text(
                text = post.timeElapsedText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconText(icon = Icons.Default.Favorite, value = post.likes)
                IconText(icon = Icons.Default.Mood, value = post.comforts)
                IconText(icon = Icons.Default.SentimentSatisfied, text = "送安慰")
            }
        }
    }
}

@Composable
private fun IconText(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
