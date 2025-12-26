package com.yanlab.app.presentation.planning.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yanlab.app.presentation.planning.TodayPlanUiModel

/**
 * 今日计划列表组件
 * 
 * 功能：
 * - 显示今日所有计划
 * - 空状态提示
 * - 新增计划按钮
 */
@Composable
fun TodayPlanList(
    plans: List<TodayPlanUiModel>,
    onPlanClick: (String) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onMarkMissed: (String) -> Unit,
    onDelete: (String) -> Unit,
    onAddPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // 标题和新增按钮
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\uD83D\uDCD2 今日计划",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            FilledTonalButton(
                onClick = onAddPlan,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("新增")
            }
        }
        
        // 计划列表
        if (plans.isEmpty()) {
            // 空状态
            EmptyPlanState(
                onAddPlan = onAddPlan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = plans,
                    key = { it.id }
                ) { plan ->
                    PlanItemCard(
                        plan = plan,
                        onPlanClick = onPlanClick,
                        onMarkCompleted = onMarkCompleted,
                        onMarkMissed = onMarkMissed,
                        onDelete = onDelete
                    )
                }
            }
        }
    }
}

/**
 * 空状态组件
 */
@Composable
private fun EmptyPlanState(
    onAddPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "📝",
            style = MaterialTheme.typography.displayMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "还没有今日计划",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "点击「新增」按钮创建第一个计划",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = onAddPlan) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("新增计划")
        }
    }
}


