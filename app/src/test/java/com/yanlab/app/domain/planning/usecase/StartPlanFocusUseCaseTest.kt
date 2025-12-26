package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.model.PlanDailyStatus
import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.repository.FakePlanningRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * StartPlanFocusUseCase 单元测试
 * 
 * 测试覆盖：
 * 1. 成功启动计划
 * 2. 状态更新为IN_PROGRESS
 * 3. 计划不存在失败
 * 4. 已进行中的计划不重复更新
 */
class StartPlanFocusUseCaseTest {
    
    private lateinit var fakeRepository: FakePlanningRepository
    private lateinit var useCase: StartPlanFocusUseCase
    
    @Before
    fun setup() {
        fakeRepository = FakePlanningRepository()
        useCase = StartPlanFocusUseCase(fakeRepository)
    }
    
    @After
    fun teardown() {
        fakeRepository.clear()
    }
    
    // ===== 测试1：成功启动计划 =====
    @Test
    fun `invoke should return plan successfully`() = runBlocking {
        // Given
        val plan = createTestPlan()
        fakeRepository.addPlan(plan)
        
        // When
        val result = useCase(plan.id)
        
        // Then
        assert(result.isSuccess)
        val returnedPlan = result.getOrNull()
        assert(returnedPlan?.id == plan.id)
        assert(returnedPlan?.title == plan.title)
    }
    
    // ===== 测试2：状态更新为IN_PROGRESS =====
    @Test
    fun `invoke should update status to IN_PROGRESS`() = runBlocking {
        // Given
        val plan = createTestPlan()
        fakeRepository.addPlan(plan)
        
        // 验证初始状态为NOT_STARTED
        val initialProgress = fakeRepository.getProgress(plan.id, LocalDate.now())
        assert(initialProgress?.status == PlanDailyStatus.NOT_STARTED)
        
        // When
        useCase(plan.id)
        
        // Then
        val updatedProgress = fakeRepository.getProgress(plan.id, LocalDate.now())
        assert(updatedProgress?.status == PlanDailyStatus.IN_PROGRESS)
    }
    
    // ===== 测试3：计划不存在失败 =====
    @Test
    fun `invoke with non-existent plan should fail`() = runBlocking {
        // Given
        val nonExistentId = "non-existent-id"
        
        // When
        val result = useCase(nonExistentId)
        
        // Then
        assert(result.isFailure)
        assert(result.exceptionOrNull()?.message?.contains("计划不存在") == true)
    }
    
    // ===== 测试4：Repository异常处理 =====
    @Test
    fun `invoke should handle repository error`() = runBlocking {
        // Given
        val plan = createTestPlan()
        fakeRepository.addPlan(plan)
        fakeRepository.shouldThrowError = true
        
        // When
        val result = useCase(plan.id)
        
        // Then
        assert(result.isFailure)
    }
    
    // ===== 辅助方法 =====
    
    private fun createTestPlan(): PlanItem {
        return PlanItem(
            title = "测试计划",
            targetFocusMinutes = 60,
            plannedDate = LocalDate.now(),
            createdAt = Instant.now()
        )
    }
}



