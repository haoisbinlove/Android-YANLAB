package com.yanlab.app.presentation.planning

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.yanlab.app.presentation.planning.components.*

/**
 * 规划模块主屏幕
 * 
 * 布局结构：
 * 1. 顶部栏
 * 2. 今日统计区域
 * 3. 今日计划列表
 * 4. 本周统计区域
 * 5. 对话框（新增计划、启动确认）
 * 6. Snackbar提示
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanningScreen(
    viewModel: PlanningViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onIntent(PlanningIntent.ClearSnackbar)
        }
    }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Long
            )
            viewModel.onIntent(PlanningIntent.ClearError)
        }
    }
    
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "\uD83D\uDCAA 每日奋斗",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                    FocusTimerCard(
                        timerState = uiState.focusTimerState,
                        onStart = {
                            viewModel.onIntent(PlanningIntent.ResumeFocusTimer)
                        },
                        onPause = {
                            viewModel.onIntent(PlanningIntent.PauseFocusTimer)
                        },
                        onStop = {
                            viewModel.onIntent(PlanningIntent.StopFocusTimer)
                        },
                        modifier = Modifier.padding(16.dp)
                    )
                    
                    HorizontalDivider()
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "📒 今日计划",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        if (uiState.todayPlans.isEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "📝",
                                        style = MaterialTheme.typography.displayMedium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "还没有计划",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            uiState.todayPlans.forEach { plan ->
                                PlanItemCard(
                                    plan = plan,
                                    onPlanClick = { planId ->
                                        viewModel.onIntent(PlanningIntent.StartPlanClick(planId))
                                    },
                                    onMarkCompleted = { planId ->
                                        viewModel.onIntent(PlanningIntent.MarkPlanCompleted(planId))
                                    },
                                    onMarkMissed = { planId ->
                                        viewModel.onIntent(PlanningIntent.MarkPlanMissed(planId))
                                    },
                                    onDelete = { planId ->
                                        viewModel.onIntent(PlanningIntent.DeletePlan(planId))
                                    },
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }
                        
                        Button(
                            onClick = { viewModel.onIntent(PlanningIntent.ShowAddPlanDialog) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("新增计划")
                        }
                    }
                    
                    HorizontalDivider()
                    
                    TodayStatsSection(
                        totalPlans = uiState.todaySummary.totalPlans,
                        completedPlans = uiState.todaySummary.completedPlans,
                        totalTimeText = uiState.todaySummary.totalTimeText,
                        completionRateText = uiState.todaySummary.completionRateText,
                        focusBreakdown = uiState.todaySummary.focusBreakdown
                    )
                    
                    HorizontalDivider()
                    
                    WeeklyStatsSection(
                        weeklyStats = uiState.weeklySummary
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    
    if (uiState.isAddingPlan) {
        AddPlanDialog(
            onDismiss = {
                viewModel.onIntent(PlanningIntent.HideAddPlanDialog)
            },
            onConfirm = { title, targetMinutes, note ->
                viewModel.onIntent(
                    PlanningIntent.CreatePlan(
                        title = title,
                        targetMinutes = targetMinutes,
                        note = note
                    )
                )
            }
        )
    }
    
    if (uiState.showStartConfirmDialog && uiState.selectedPlanId != null) {
        val selectedPlan = uiState.todayPlans.find { it.id == uiState.selectedPlanId }
        selectedPlan?.let { plan ->
            StartConfirmDialog(
                planTitle = plan.title,
                onConfirm = {
                    viewModel.onIntent(PlanningIntent.ConfirmStartPlan(plan.id))
                },
                onDismiss = {
                    viewModel.onIntent(PlanningIntent.CancelStartPlan)
                }
            )
        }
    }
}
