package com.yanlab.app.presentation.planning.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yanlab.app.presentation.planning.PlanStatusUi

/**
 * 三态勾选框组件
 * 
 * 状态：
 * - NOT_STARTED: 空框（灰色边框）
 * - IN_PROGRESS: 空框（蓝色边框）
 * - COMPLETED: 绿色勾✓
 * - MISSED: 红色叉×
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompletionCheckBox(
    status: PlanStatusUi,
    enabled: Boolean = true,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = status,
            label = "CheckboxAnimation"
        ) { currentStatus ->
            when (currentStatus) {
                PlanStatusUi.COMPLETED -> {
                    // 已完成：绿色勾
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        onClick = { if (enabled) onCheckedChange?.invoke(false) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "已完成",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                PlanStatusUi.MISSED -> {
                    // 未完成：红色叉
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        onClick = { if (enabled) onCheckedChange?.invoke(true) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "未完成",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                
                PlanStatusUi.IN_PROGRESS -> {
                    // 进行中：蓝色边框
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        onClick = { if (enabled) onCheckedChange?.invoke(true) }
                    ) {}
                }
                
                PlanStatusUi.NOT_STARTED -> {
                    // 未开始：灰色边框
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface,
                        onClick = { if (enabled) onCheckedChange?.invoke(true) }
                    ) {}
                }
            }
        }
    }
}



