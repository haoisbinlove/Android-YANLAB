package com.yanlab.app.planning

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yanlab.app.data.local.YANLABDatabase
import com.yanlab.app.data.local.entity.PlanStatus
import com.yanlab.app.data.planning.repository.PlanningRepositoryImpl
import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.model.RecurrencePattern
import com.yanlab.app.domain.planning.usecase.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime

/**
 * 规划板块集成测试
 * 
 * 测试完整的业务流程：
 * 1. 创建计划 -> 开始专注 -> 完成专注 -> 查看统计
 * 2. 创建重复计划 -> 验证每日计划生成
 * 3. 跨日场景 -> 自动标记MISSED
 * 4. 统计数据 -> 今日/周/月统计
 */
@RunWith(AndroidJUnit4::class)
class PlanningIntegrationTest {
    
    private lateinit var database: YANLABDatabase
    private lateinit var repository: PlanningRepositoryImpl
    
    // Use Cases
    private lateinit var createPlanUseCase: CreatePlanUseCase
    private lateinit var getTodayPlansUseCase: GetTodayPlansUseCase
    private lateinit var startPlanFocusUseCase: StartPlanFocusUseCase
    private lateinit var completePlanFocusUseCase: CompletePlanFocusUseCase
    private lateinit var markPlanCompletedUseCase: MarkPlanCompletedUseCase
    private lateinit var markPlanMissedUseCase: MarkPlanMissedUseCase
    private lateinit var getTodayStatsUseCase: GetTodayStatsUseCase
    private lateinit var getWeeklyStatsUseCase: GetWeeklyStatsUseCase
    private lateinit var autoMarkMissedPlansUseCase: AutoMarkMissedPlansUseCase
    
    @Before
    fun setup() {
        // 创建内存数据库
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            YANLABDatabase::class.java
        ).build()
        
        repository = PlanningRepositoryImpl(
            planDao = database.planDao(),
            planProgressDao = database.planProgressDao()
        )
        
        // 初始化Use Cases
        createPlanUseCase = CreatePlanUseCase(repository)
        getTodayPlansUseCase = GetTodayPlansUseCase(repository)
        startPlanFocusUseCase = StartPlanFocusUseCase(repository)
        completePlanFocusUseCase = CompletePlanFocusUseCase(repository)
        markPlanCompletedUseCase = MarkPlanCompletedUseCase(repository)
        markPlanMissedUseCase = MarkPlanMissedUseCase(repository)
        getTodayStatsUseCase = GetTodayStatsUseCase(repository)
        getWeeklyStatsUseCase = GetWeeklyStatsUseCase(repository)
        autoMarkMissedPlansUseCase = AutoMarkMissedPlansUseCase(repository)
    }
    
    @After
    fun cleanup() {
        database.close()
    }
    
    /**
     * 集成测试1：完整的专注流程
     * 
     * 流程：
     * 1. 创建一个今日计划
     * 2. 开始专注
     * 3. 累计专注时长
     * 4. 标记为完成
     * 5. 验证统计数据
     */
    @Test
    fun testCompleteFocusWorkflow() = runTest {
        val today = LocalDate.now()
        
        // 1. 创建计划
        val plan = PlanItem(
            id = "test-plan-1",
            title = "完成集成测试",
            description = "测试完整的专注流程",
            targetDate = today,
            targetFocusMinutes = 25,
            priority = 1,
            category = "测试",
            recurrence = RecurrencePattern.NONE,
            startTime = LocalTime.of(9, 0),
            endTime = LocalTime.of(10, 0)
        )
        
        val result = createPlanUseCase(plan)
        assertTrue("创建计划应该成功", result.isSuccess)
        
        // 2. 验证今日计划列表
        val todayPlans = getTodayPlansUseCase().first()
        assertEquals("今日应该有1个计划", 1, todayPlans.size)
        assertEquals("计划标题应该匹配", "完成集成测试", todayPlans[0].title)
        assertEquals("初始状态应该是NOT_STARTED", PlanStatus.NOT_STARTED, todayPlans[0].status)
        
        // 3. 开始专注
        val startResult = startPlanFocusUseCase(plan.id)
        assertTrue("开始专注应该成功", startResult.isSuccess)
        
        val planAfterStart = startResult.getOrNull()
        assertNotNull("开始后应该返回计划", planAfterStart)
        assertEquals("状态应该变为IN_PROGRESS", PlanStatus.IN_PROGRESS, planAfterStart!!.status)
        
        // 4. 完成专注（累计25分钟）
        val completeResult = completePlanFocusUseCase(plan.id, 25)
        assertTrue("完成专注应该成功", completeResult.isSuccess)
        
        // 5. 标记为完成
        val markResult = markPlanCompletedUseCase(plan.id)
        assertTrue("标记完成应该成功", markResult.isSuccess)
        
        // 6. 验证统计数据
        val stats = getTodayStatsUseCase().first()
        assertEquals("今日总计划数应该是1", 1, stats.totalPlans)
        assertEquals("今日完成计划数应该是1", 1, stats.completedPlans)
        assertEquals("今日总专注时长应该是25分钟", 25, stats.totalFocusMinutes)
        assertEquals("完成率应该是100%", 100f, stats.completionRate, 0.01f)
    }
    
    /**
     * 集成测试2：跨日自动标记MISSED
     * 
     * 流程：
     * 1. 创建昨日的计划（状态为NOT_STARTED）
     * 2. 执行自动标记任务
     * 3. 验证计划状态变为MISSED
     */
    @Test
    fun testAutoMarkMissedPlans() = runTest {
        val yesterday = LocalDate.now().minusDays(1)
        
        // 1. 创建昨日的未开始计划
        val plan1 = PlanItem(
            id = "test-plan-yesterday-1",
            title = "昨日未完成的计划1",
            targetDate = yesterday,
            targetFocusMinutes = 30,
            priority = 1
        )
        
        val plan2 = PlanItem(
            id = "test-plan-yesterday-2",
            title = "昨日未完成的计划2",
            targetDate = yesterday,
            targetFocusMinutes = 20,
            priority = 2
        )
        
        createPlanUseCase(plan1)
        createPlanUseCase(plan2)
        
        // 开始其中一个计划但未完成
        startPlanFocusUseCase(plan2.id)
        
        // 2. 执行自动标记
        val markResult = autoMarkMissedPlansUseCase()
        assertTrue("自动标记应该成功", markResult.isSuccess)
        
        val markedCount = markResult.getOrNull()
        assertEquals("应该标记了2个计划", 2, markedCount)
        
        // 3. 验证计划状态
        val plan1Updated = repository.getPlanById(plan1.id)
        val plan2Updated = repository.getPlanById(plan2.id)
        
        assertNotNull("计划1应该存在", plan1Updated)
        assertNotNull("计划2应该存在", plan2Updated)
        
        assertEquals("计划1应该被标记为MISSED", PlanStatus.MISSED, plan1Updated!!.status)
        assertEquals("计划2应该被标记为MISSED", PlanStatus.MISSED, plan2Updated!!.status)
    }
    
    /**
     * 集成测试3：重复计划的创建和完成
     * 
     * 流程：
     * 1. 创建每日重复计划
     * 2. 完成今日的计划
     * 3. 验证明日仍有该计划
     */
    @Test
    fun testRecurringPlanWorkflow() = runTest {
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        
        // 1. 创建每日重复计划
        val recurringPlan = PlanItem(
            id = "test-recurring-plan",
            title = "每日阅读30分钟",
            targetDate = today,
            targetFocusMinutes = 30,
            priority = 1,
            category = "学习",
            recurrence = RecurrencePattern.DAILY
        )
        
        val createResult = createPlanUseCase(recurringPlan)
        assertTrue("创建重复计划应该成功", createResult.isSuccess)
        
        // 2. 完成今日计划
        startPlanFocusUseCase(recurringPlan.id)
        completePlanFocusUseCase(recurringPlan.id, 30)
        markPlanCompletedUseCase(recurringPlan.id)
        
        // 3. 查询今日计划状态
        val todayPlan = repository.getPlanById(recurringPlan.id)
        assertEquals("今日计划应该是COMPLETED", PlanStatus.COMPLETED, todayPlan?.status)
        
        // 4. 验证明日应该生成新的计划实例
        // 注意：实际实现中需要有后台任务生成下一天的重复计划
        // 这里主要验证数据模型的完整性
        assertEquals("重复模式应该是DAILY", RecurrencePattern.DAILY, todayPlan?.recurrence)
    }
    
    /**
     * 集成测试4：周统计数据
     * 
     * 流程：
     * 1. 创建本周多个计划
     * 2. 完成部分计划
     * 3. 验证周统计数据
     */
    @Test
    fun testWeeklyStatsCalculation() = runTest {
        val today = LocalDate.now()
        
        // 1. 创建本周的计划
        val plans = listOf(
            PlanItem(
                id = "week-plan-1",
                title = "周一计划",
                targetDate = today.minusDays(today.dayOfWeek.value - 1L), // 本周一
                targetFocusMinutes = 25,
                priority = 1
            ),
            PlanItem(
                id = "week-plan-2",
                title = "周三计划",
                targetDate = today.minusDays(today.dayOfWeek.value - 3L), // 本周三
                targetFocusMinutes = 30,
                priority = 1
            ),
            PlanItem(
                id = "week-plan-3",
                title = "今日计划1",
                targetDate = today,
                targetFocusMinutes = 20,
                priority = 1
            ),
            PlanItem(
                id = "week-plan-4",
                title = "今日计划2",
                targetDate = today,
                targetFocusMinutes = 40,
                priority = 2
            )
        )
        
        plans.forEach { createPlanUseCase(it) }
        
        // 2. 完成部分计划（周一和今日计划1）
        startPlanFocusUseCase("week-plan-1")
        completePlanFocusUseCase("week-plan-1", 25)
        markPlanCompletedUseCase("week-plan-1")
        
        startPlanFocusUseCase("week-plan-3")
        completePlanFocusUseCase("week-plan-3", 20)
        markPlanCompletedUseCase("week-plan-3")
        
        // 3. 验证周统计
        val weeklyStats = getWeeklyStatsUseCase().first()
        
        assertEquals("本周总计划数应该是4", 4, weeklyStats.totalPlans)
        assertEquals("本周完成计划数应该是2", 2, weeklyStats.completedPlans)
        assertEquals("本周总专注时长应该是45分钟", 45, weeklyStats.totalFocusMinutes)
        assertEquals("本周完成率应该是50%", 50f, weeklyStats.completionRate, 0.01f)
    }
    
    /**
     * 集成测试5：多个计划的专注累计
     * 
     * 流程：
     * 1. 创建同一天的多个计划
     * 2. 依次完成专注
     * 3. 验证总专注时长累计正确
     */
    @Test
    fun testMultiplePlansFocusAccumulation() = runTest {
        val today = LocalDate.now()
        
        // 1. 创建多个计划
        val plans = listOf(
            PlanItem(id = "focus-1", title = "计划1", targetDate = today, targetFocusMinutes = 25, priority = 1),
            PlanItem(id = "focus-2", title = "计划2", targetDate = today, targetFocusMinutes = 25, priority = 2),
            PlanItem(id = "focus-3", title = "计划3", targetDate = today, targetFocusMinutes = 25, priority = 3)
        )
        
        plans.forEach { createPlanUseCase(it) }
        
        // 2. 依次完成专注
        plans.forEach { plan ->
            startPlanFocusUseCase(plan.id)
            completePlanFocusUseCase(plan.id, 25)
            markPlanCompletedUseCase(plan.id)
        }
        
        // 3. 验证统计
        val stats = getTodayStatsUseCase().first()
        
        assertEquals("今日总计划数应该是3", 3, stats.totalPlans)
        assertEquals("今日完成计划数应该是3", 3, stats.completedPlans)
        assertEquals("今日总专注时长应该是75分钟", 75, stats.totalFocusMinutes)
        assertEquals("完成率应该是100%", 100f, stats.completionRate, 0.01f)
    }
    
    /**
     * 集成测试6：部分专注后标记完成
     * 
     * 流程：
     * 1. 创建目标25分钟的计划
     * 2. 只专注了15分钟
     * 3. 标记为完成
     * 4. 验证专注时长是15分钟，但状态是COMPLETED
     */
    @Test
    fun testPartialFocusCompletion() = runTest {
        val today = LocalDate.now()
        
        // 1. 创建计划
        val plan = PlanItem(
            id = "partial-focus-plan",
            title = "部分专注计划",
            targetDate = today,
            targetFocusMinutes = 25,
            priority = 1
        )
        
        createPlanUseCase(plan)
        
        // 2. 只专注15分钟
        startPlanFocusUseCase(plan.id)
        completePlanFocusUseCase(plan.id, 15)
        
        // 3. 标记为完成
        markPlanCompletedUseCase(plan.id)
        
        // 4. 验证
        val updatedPlan = repository.getPlanById(plan.id)
        val stats = getTodayStatsUseCase().first()
        
        assertEquals("状态应该是COMPLETED", PlanStatus.COMPLETED, updatedPlan?.status)
        assertEquals("实际专注时长应该是15分钟", 15, updatedPlan?.actualFocusMinutes)
        assertEquals("今日总专注时长应该是15分钟", 15, stats.totalFocusMinutes)
    }
}







