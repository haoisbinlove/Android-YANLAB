package com.yanlab.app.presentation.planning.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yanlab.app.presentation.planning.PlanStatusUi
import com.yanlab.app.presentation.planning.TodayPlanUiModel

/**
 * 计划卡片组件
 * 
 * 功能：
 * - 显示计划标题、目标时长、实际时长
 * - 三态勾选框（未开始/进行中/已完成/未完成）
 * - 进度条显示完成度
 * - 长按菜单（编辑、删除）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanItemCard(
    plan: TodayPlanUiModel,
    onPlanClick: (String) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onMarkMissed: (String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    
    Card(
        onClick = { if (!plan.isRunning) onPlanClick(plan.id) },
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = when (plan.status) {
                PlanStatusUi.COMPLETED -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                PlanStatusUi.MISSED -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 左侧：三态勾选框
            CompletionCheckBox(
                status = plan.status,
                enabled = !plan.isRunning,
                onCheckedChange = { completed ->
                    if (completed) {
                        onMarkCompleted(plan.id)
                    } else {
                        onMarkMissed(plan.id)
                    }
                }
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 中间：计划信息
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // 标题
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = if (plan.status == PlanStatusUi.MISSED) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // 时长信息
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${plan.actualMinutes}/${plan.targetMinutes}分钟",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // 完成率
                    Text(
                        text = "${plan.completionRate.toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            plan.completionRate >= 100f -> MaterialTheme.colorScheme.primary
                            plan.completionRate >= 50f -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    
                    // 运行中标签
                    if (plan.isRunning) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "进行中",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 进度条
                LinearProgressIndicator(
                    progress = { (plan.completionRate / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = when {
                        plan.status == PlanStatusUi.COMPLETED -> MaterialTheme.colorScheme.primary
                        plan.status == PlanStatusUi.MISSED -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.secondary
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                
                // 备注
                if (!plan.note.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = plan.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            // 右侧：更多菜单
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "更多"
                    )
                }
                
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("标记完成") },
                        onClick = {
                            onMarkCompleted(plan.id)
                            showMenu = false
                        },
                        enabled = plan.status != PlanStatusUi.COMPLETED
                    )
                    DropdownMenuItem(
                        text = { Text("标记未完成") },
                        onClick = {
                            onMarkMissed(plan.id)
                            showMenu = false
                        },
                        enabled = plan.status != PlanStatusUi.MISSED
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            onDelete(plan.id)
                            showMenu = false
                        }
                    )
                }
            }
        }
    }
}

