package com.yanlab.app.presentation.study.learning.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yanlab.app.domain.study.model.LearningItem
import kotlin.math.PI

/**
 * 学习内容卡片
 * 
 * 包含：
 * - 环形进度条（中间显示百分比）
 * - 渐变线性进度条
 * - 完成徽章（100%）
 * - 收藏按钮
 */
@Composable
fun LearningCard(
    item: LearningItem,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 标题和收藏按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = if (item.isFavorite) "取消收藏" else "收藏",
                        tint = if (item.isFavorite) {
                            Color(0xFFE91E63)  // Pink
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            
            // 描述
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            // 标签和难度
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 类别标签
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = item.category.displayName,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                // 难度标签
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = item.difficulty.displayName,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                
                // 章节数
                if (item.chapterCount > 0) {
                    Text(
                        text = "${item.chapterCount} 章节",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // 进度展示区域
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 环形进度条（带百分比）
                CircularProgressWithText(
                    progress = item.progress,
                    modifier = Modifier.size(80.dp)
                )
                
                // 右侧进度信息
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 渐变线性进度条
                    GradientLinearProgress(
                        progress = item.progress,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    // 完成徽章或进度文字
                    if (item.progress >= 1.0f) {
                        CompleteBadge()
                    } else {
                        Text(
                            text = "已完成 ${(item.progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * 环形进度条（中间显示百分比）
 * 
 * 使用渐变色：粉色 → 黄色
 */
@Composable
fun CircularProgressWithText(
    progress: Float,
    modifier: Modifier = Modifier
) {
    // 动画进度
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1000),
        label = "progress_animation"
    )
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // 背景圆环
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            
            // 背景圆环（灰色）
            drawArc(
                color = Color(0xFFE0E0E0),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            
            // 进度圆环（渐变色：粉 → 黄）
            if (animatedProgress > 0f) {
                val sweepAngle = 360f * animatedProgress
                
                // 渐变画笔
                val gradient = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFFFF6B9D),  // Pink
                        Color(0xFFFFA07A),  // Light Coral
                        Color(0xFFFFD700)   // Gold
                    ),
                    center = Offset(size.width / 2, size.height / 2)
                )
                
                drawArc(
                    brush = gradient,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        
        // 中心百分比文字
        Text(
            text = "${(animatedProgress * 100).toInt()}%",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (animatedProgress >= 1.0f) {
                Color(0xFF4CAF50)  // Green for 100%
            } else {
                MaterialTheme.colorScheme.primary
            }
        )
    }
}

/**
 * 渐变线性进度条
 * 
 * 使用水平渐变：粉色 → 紫色 → 蓝色
 */
@Composable
fun GradientLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier
) {
    // 动画进度
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1000),
        label = "linear_progress_animation"
    )
    
    Box(
        modifier = modifier.height(8.dp)
    ) {
        // 背景条
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFE0E0E0),
            shape = RoundedCornerShape(4.dp)
        ) {}
        
        // 进度条（渐变）
        if (animatedProgress > 0f) {
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress),
                color = Color.Transparent,
                shape = RoundedCornerShape(4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gradient = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFF6B9D),  // Pink
                            Color(0xFFBA68C8),  // Purple
                            Color(0xFF42A5F5)   // Blue
                        )
                    )
                    
                    drawRect(brush = gradient)
                }
            }
        }
    }
}

/**
 * 完成徽章
 * 
 * 进度达到 100% 时显示
 */
@Composable
fun CompleteBadge() {
    Surface(
        color = Color(0xFF4CAF50),  // Green
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "✓",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "已完成",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

