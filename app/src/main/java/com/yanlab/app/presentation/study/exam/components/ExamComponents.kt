package com.yanlab.app.presentation.study.exam.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yanlab.app.domain.study.model.CheckInRecord
import com.yanlab.app.domain.study.model.ExamType
import com.yanlab.app.domain.study.model.QuestionBank
import java.text.SimpleDateFormat
import java.util.*

/**
 * 考试类型切换器
 * 
 * 使用 SegmentedButton 切换公务员/事业单位
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamTypeSwitcher(
    selectedType: ExamType,
    onSelectType: (ExamType) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(
        modifier = modifier.fillMaxWidth()
    ) {
        ExamType.values().forEachIndexed { index, type ->
            SegmentedButton(
                selected = selectedType == type,
                onClick = { onSelectType(type) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = ExamType.values().size
                ),
                icon = {
                    if (selectedType == type) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            ) {
                Text(type.displayName)
            }
        }
    }
}

/**
 * 连续打卡徽章
 * 
 * 显示「🔥 已连续 X 天」
 */
@Composable
fun CheckInStreakBadge(
    consecutiveDays: Int,
    hasCheckedToday: Boolean,
    onCheckIn: () -> Unit,
    onCheckedBadgeClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (consecutiveDays > 0) {
                Color(0xFFFF9800)  // Orange
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (consecutiveDays > 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
                
                Column {
                    Text(
                        text = if (consecutiveDays > 0) "已连续打卡" else "开始打卡挑战",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (consecutiveDays > 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (consecutiveDays > 0) "$consecutiveDays 天" else "坚持每日刷题",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (consecutiveDays > 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (!hasCheckedToday) {
                Button(
                    onClick = onCheckIn,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("打卡")
                }
            } else {
                Surface(
                    modifier = Modifier.clickable(onClick = onCheckedBadgeClick),
                    color = Color(0xFF4CAF50),  // Green
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "✓ 今日已打卡",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

/**
 * 打卡日历
 * 
 * 显示最近30天的打卡记录
 */
@Composable
fun CheckInCalendar(
    checkInRecords: List<CheckInRecord>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "打卡日历",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            // 获取最近30天
            val calendar = Calendar.getInstance()
            val today = calendar.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            fun dayKey(timestamp: Long): Int {
                val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
                return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
            }
            
            // 将打卡记录转换为日期集合
            val checkInDayKeys = checkInRecords.map { dayKey(it.date) }.toSet()

            val monthCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            val firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
            val leadingEmpty = (firstDayOfWeek + 5) % 7 // Monday-first

            val cells = buildList<Long?> {
                repeat(leadingEmpty) { add(null) }
                for (day in 1..daysInMonth) {
                    monthCal.set(Calendar.DAY_OF_MONTH, day)
                    add(monthCal.timeInMillis)
                }
                while (size % 7 != 0) add(null)
            }
            
            // 7列网格
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                userScrollEnabled = false
            ) {
                items(cells.size) { index ->
                    val date = cells[index]
                    if (date == null) {
                        Box(modifier = Modifier.size(40.dp))
                    } else {
                        val isCheckedIn = dayKey(date) in checkInDayKeys
                        val isToday = isSameDay(date, today)
                        CheckInDayCell(
                            date = date,
                            isCheckedIn = isCheckedIn,
                            isToday = isToday
                        )
                    }
                }
            }
            
            // 图例
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem(color = Color(0xFF4CAF50), text = "已打卡")
                LegendItem(color = MaterialTheme.colorScheme.outline, text = "未打卡")
            }
        }
    }
}

/**
 * 单个打卡日期格子
 */
@Composable
private fun CheckInDayCell(
    date: Long,
    isCheckedIn: Boolean,
    isToday: Boolean
) {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = date
    val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
    
    val backgroundColor by animateColorAsState(
        targetValue = when {
            isCheckedIn -> Color(0xFF4CAF50)  // Green
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        label = "background_color"
    )
    
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (isToday) {
                    Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = dayOfMonth.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = if (isCheckedIn) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * 图例项
 */
@Composable
private fun LegendItem(color: Color, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 题库卡片
 * 
 * 显示题库信息和进度
 */
@Composable
fun QuestionBankCard(
    bank: QuestionBank,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 标题
            Text(
                text = bank.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            // 描述
            Text(
                text = bank.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            // 标签
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 难度标签
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = bank.difficulty.displayName,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                
                // 题量标签
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${bank.totalQuestions} 题",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            Divider()
            
            // 进度和正确率
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "进度",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${bank.completedQuestions} / ${bank.totalQuestions}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "正确率",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(bank.correctRate * 100).toInt()}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            bank.correctRate >= 0.8f -> Color(0xFF4CAF50)  // Green
                            bank.correctRate >= 0.6f -> Color(0xFFFF9800)  // Orange
                            else -> Color(0xFFF44336)  // Red
                        }
                    )
                }
            }
            
            // 线性进度条
            LinearProgressIndicator(
                progress = if (bank.totalQuestions > 0) {
                    bank.completedQuestions.toFloat() / bank.totalQuestions
                } else {
                    0f
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            // 最后更新时间
            Text(
                text = "更新于 ${formatDate(bank.lastUpdated)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 判断两个时间戳是否为同一天
 */
private fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 }
    
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

/**
 * 格式化日期
 */
private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
