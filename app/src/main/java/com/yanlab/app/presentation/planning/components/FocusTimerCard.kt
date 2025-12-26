package com.yanlab.app.presentation.planning.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yanlab.app.presentation.planning.FocusTimerState

/**
 * 专注番茄钟卡片
 * 
 * 设计：
 * - 大圆形渐变计时器
 * - 显示剩余时间
 * - 显示关联的计划名称
 * - 开始/暂停/停止按钮
 */
@Composable
fun FocusTimerCard(
    timerState: FocusTimerState,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 标题
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "今日目标",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            when (timerState) {
                is FocusTimerState.Idle -> {
                    // 空闲状态：显示开始提示
                    IdleTimerView(onStart = onStart)
                }
                
                is FocusTimerState.Running -> {
                    // 运行中：显示大圆形计时器
                    RunningTimerView(
                        planTitle = timerState.planTitle,
                        remainingSeconds = timerState.remainingSeconds,
                        totalSeconds = timerState.totalSeconds,
                        onPause = onPause,
                        onStop = onStop
                    )
                }
                
                is FocusTimerState.Paused -> {
                    // 暂停中：显示暂停状态
                    PausedTimerView(
                        planTitle = timerState.planTitle,
                        remainingSeconds = timerState.remainingSeconds,
                        totalSeconds = timerState.totalSeconds,
                        onStart = onStart,
                        onStop = onStop
                    )
                }
                
                is FocusTimerState.Completed -> {
                    // 已完成：显示完成信息
                    CompletedTimerView(
                        planTitle = timerState.planTitle,
                        actualMinutes = timerState.actualMinutes
                    )
                }
            }
        }
    }
}

/**
 * 空闲状态视图
 */
@Composable
private fun IdleTimerView(
    onStart: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "🎯",
            style = MaterialTheme.typography.displayLarge
        )
        
        Text(
            text = "点击计划开始专注",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 运行中视图
 */
@Composable
private fun RunningTimerView(
    planTitle: String,
    remainingSeconds: Int,
    totalSeconds: Int,
    onPause: () -> Unit,
    onStop: () -> Unit
) {
    val progress = if (totalSeconds > 0) {
        remainingSeconds.toFloat() / totalSeconds
    } else 0f
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 计划名称
        Text(
            text = planTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
        
        // 大圆形计时器
        Box(
            modifier = Modifier.size(220.dp),
            contentAlignment = Alignment.Center
        ) {
            // 渐变圆环
            CircularProgressTimer(
                progress = progress,
                modifier = Modifier.fillMaxSize()
            )
            
            // 时间显示
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatTime(remainingSeconds),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Text(
                    text = "专注中",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        // 控制按钮
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(
                onClick = onStop,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = "停止"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("停止")
            }
            
            Button(
                onClick = onPause,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "暂停"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("暂停")
            }
        }
    }
}

/**
 * 暂停状态视图
 */
@Composable
private fun PausedTimerView(
    planTitle: String,
    remainingSeconds: Int,
    totalSeconds: Int,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    val progress = if (totalSeconds > 0) {
        remainingSeconds.toFloat() / totalSeconds
    } else 0f
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = planTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        
        Box(
            modifier = Modifier.size(220.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressTimer(
                progress = progress,
                modifier = Modifier.fillMaxSize(),
                isPaused = true
            )
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formatTime(remainingSeconds),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                
                Text(
                    text = "已暂停",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(onClick = onStop) {
                Icon(imageVector = Icons.Default.Stop, contentDescription = "停止")
                Spacer(modifier = Modifier.width(8.dp))
                Text("停止")
            }
            
            Button(onClick = onStart) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "继续")
                Spacer(modifier = Modifier.width(8.dp))
                Text("继续")
            }
        }
    }
}

/**
 * 完成状态视图
 */
@Composable
private fun CompletedTimerView(
    planTitle: String,
    actualMinutes: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "🎉",
            style = MaterialTheme.typography.displayLarge
        )
        
        Text(
            text = "太棒了！已完成",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = planTitle,
            style = MaterialTheme.typography.bodyLarge
        )
        
        Text(
            text = "专注了 $actualMinutes 分钟",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 圆形进度计时器
 */
@Composable
private fun CircularProgressTimer(
    progress: Float,
    modifier: Modifier = Modifier,
    isPaused: Boolean = false
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    
    val gradientColors = if (isPaused) {
        listOf(secondaryColor, secondaryColor.copy(alpha = 0.5f))
    } else {
        listOf(primaryColor, primaryColor.copy(alpha = 0.5f))
    }
    
    Canvas(modifier = modifier) {
        val strokeWidth = 24.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val topLeft = Offset(
            (size.width - radius * 2) / 2,
            (size.height - radius * 2) / 2
        )
        
        // 背景圆环
        drawArc(
            color = surfaceColor,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        // 进度圆环（渐变）
        drawArc(
            brush = Brush.sweepGradient(gradientColors),
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = topLeft,
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

/**
 * 格式化时间（秒 -> MM:SS）
 */
private fun formatTime(seconds: Int): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(minutes, secs)
}



