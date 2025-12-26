package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.model.PlanDailyStatus
import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.model.PlanProgress
import com.yanlab.app.domain.planning.repository.FakePlanningRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * AutoMarkMissedPlansUseCase 单元测试
 * 
 * 测试覆盖：
 * 1. 成功标记昨日未完成计划
 * 2. 返回正确的标记数量
 * 3. 只标记NOT_STARTED和IN_PROGRESS状态
 * 4. 已完成的计划不被标记
 * 5. 空列表返回0
 */
class AutoMarkMissedPlansUseCaseTest {
    
    private lateinit var fakeRepository: FakePlanningRepository
    private lateinit var useCase: AutoMarkMissedPlansUseCase
    
    @Before
    fun setup() {
        fakeRepository = FakePlanningRepository()
        useCase = AutoMarkMissedPlansUseCase(fakeRepository)
    }
    
    @After
    fun teardown() {
        fakeRepository.clear()
    }
    
    // ===== 测试1：成功标记昨日未完成计划 =====
    @Test
    fun `invoke should mark yesterday unfinished plans as MISSED`() = runBlocking {
        // Given
        val yesterday = LocalDate.now().minusDays(1)
        val plan = createTestPlan(plannedDate = yesterday)
        fakeRepository.addPlan(plan)
        
        // When
        val result = useCase()
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == 1)  // 标记了1个计划
        
        val progress = fakeRepository.getProgress(plan.id, yesterday)
        assert(progress?.status == PlanDailyStatus.MISSED)
    }
    
    // ===== 测试2：返回正确的标记数量 =====
    @Test
    fun `invoke should return correct count of marked plans`() = runBlocking {
        // Given
        val yesterday = LocalDate.now().minusDays(1)
        
        // 添加3个昨日未完成计划
        val plan1 = createTestPlan(id = "plan-1", plannedDate = yesterday)
        val plan2 = createTestPlan(id = "plan-2", plannedDate = yesterday)
        val plan3 = createTestPlan(id = "plan-3", plannedDate = yesterday)
        
        fakeRepository.addPlan(plan1)
        fakeRepository.addPlan(plan2)
        fakeRepository.addPlan(plan3)
        
        // When
        val result = useCase()
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == 3)  // 标记了3个计划
    }
    
    // ===== 测试3：只标记NOT_STARTED和IN_PROGRESS状态 =====
    @Test
    fun `invoke should only mark NOT_STARTED and IN_PROGRESS plans`() = runBlocking {
        // Given
        val yesterday = LocalDate.now().minusDays(1)
        
        val plan1 = createTestPlan(id = "plan-1", plannedDate = yesterday)
        fakeRepository.addPlan(plan1)
        
        val plan2 = createTestPlan(id = "plan-2", plannedDate = yesterday)
        fakeRepository.addPlan(plan2)
        
        // 将plan2设置为IN_PROGRESS
        val progress2 = fakeRepository.getProgress(plan2.id, yesterday)!!
        fakeRepository.addProgress(progress2.copy(status = PlanDailyStatus.IN_PROGRESS))
        
        // When
        val result = useCase()
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == 2)  // 两个都被标记
    }
    
    // ===== 测试4：已完成的计划不被标记 =====
    @Test
    fun `invoke should not mark COMPLETED plans`() = runBlocking {
        // Given
        val yesterday = LocalDate.now().minusDays(1)
        
        // 未完成计划
        val plan1 = createTestPlan(id = "plan-1", plannedDate = yesterday)
        fakeRepository.addPlan(plan1)
        
        // 已完成计划
        val plan2 = createTestPlan(id = "plan-2", plannedDate = yesterday)
        fakeRepository.addPlan(plan2)
        val progress2 = fakeRepository.getProgress(plan2.id, yesterday)!!
        fakeRepository.addProgress(progress2.copy(status = PlanDailyStatus.COMPLETED))
        
        // When
        val result = useCase()
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == 1)  // 只标记了1个（plan1）
        
        val progress1 = fakeRepository.getProgress(plan1.id, yesterday)
        val progress2After = fakeRepository.getProgress(plan2.id, yesterday)
        assert(progress1?.status == PlanDailyStatus.MISSED)
        assert(progress2After?.status == PlanDailyStatus.COMPLETED)  // 保持完成状态
    }
    
    // ===== 测试5：空列表返回0 =====
    @Test
    fun `invoke with no plans should return zero`() = runBlocking {
        // Given - 没有添加任何计划
        
        // When
        val result = useCase()
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == 0)
    }
    
    // ===== 测试6：今日计划不被标记 =====
    @Test
    fun `invoke should not mark today plans`() = runBlocking {
        // Given
        val today = LocalDate.now()
        val todayPlan = createTestPlan(plannedDate = today)
        fakeRepository.addPlan(todayPlan)
        
        // When
        val result = useCase()
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == 0)  // 今日计划不被标记
        
        val progress = fakeRepository.getProgress(todayPlan.id, today)
        assert(progress?.status == PlanDailyStatus.NOT_STARTED)  // 保持原状态
    }
    
    // ===== 辅助方法 =====
    
    private fun createTestPlan(
        id: String = "test-plan",
        plannedDate: LocalDate = LocalDate.now()
    ): PlanItem {
        return PlanItem(
            id = id,
            title = "测试计划$id",
            targetFocusMinutes = 60,
            plannedDate = plannedDate,
            createdAt = Instant.now()
        )
    }
}



