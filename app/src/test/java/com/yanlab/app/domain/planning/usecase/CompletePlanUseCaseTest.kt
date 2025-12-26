package com.yanlab.app.domain.planning.usecase

import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.repository.FakePlanningRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * CompletePlanUseCase 单元测试
 * 
 * 测试覆盖：
 * 1. 成功累加专注时长
 * 2. 达到目标时长返回true
 * 3. 未达到目标时长返回false
 * 4. 计划不存在失败
 * 5. 累加多次专注
 */
class CompletePlanUseCaseTest {
    
    private lateinit var fakeRepository: FakePlanningRepository
    private lateinit var useCase: CompletePlanUseCase
    
    @Before
    fun setup() {
        fakeRepository = FakePlanningRepository()
        useCase = CompletePlanUseCase(fakeRepository)
    }
    
    @After
    fun teardown() {
        fakeRepository.clear()
    }
    
    // ===== 测试1：成功累加专注时长 =====
    @Test
    fun `invoke should increment focus time successfully`() = runBlocking {
        // Given
        val plan = createTestPlan(targetMinutes = 60)
        fakeRepository.addPlan(plan)
        
        // When
        val result = useCase(plan.id, actualMinutes = 25)
        
        // Then
        assert(result.isSuccess)
        val progress = fakeRepository.getProgress(plan.id, LocalDate.now())
        assert(progress?.actualFocusMinutes == 25)
    }
    
    // ===== 测试2：达到目标时长返回true =====
    @Test
    fun `invoke with enough minutes should return true`() = runBlocking {
        // Given
        val plan = createTestPlan(targetMinutes = 60)
        fakeRepository.addPlan(plan)
        
        // When - 完成60分钟
        val result = useCase(plan.id, actualMinutes = 60)
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == true)  // 已达到目标
    }
    
    // ===== 测试3：未达到目标时长返回false =====
    @Test
    fun `invoke with insufficient minutes should return false`() = runBlocking {
        // Given
        val plan = createTestPlan(targetMinutes = 60)
        fakeRepository.addPlan(plan)
        
        // When - 只完成25分钟
        val result = useCase(plan.id, actualMinutes = 25)
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == false)  // 未达到目标
    }
    
    // ===== 测试4：累加多次专注 =====
    @Test
    fun `invoke multiple times should accumulate minutes`() = runBlocking {
        // Given
        val plan = createTestPlan(targetMinutes = 60)
        fakeRepository.addPlan(plan)
        
        // When - 分三次完成：25 + 25 + 15 = 65
        useCase(plan.id, actualMinutes = 25)
        useCase(plan.id, actualMinutes = 25)
        val result = useCase(plan.id, actualMinutes = 15)
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == true)  // 累计65分钟，已达标
        
        val progress = fakeRepository.getProgress(plan.id, LocalDate.now())
        assert(progress?.actualFocusMinutes == 65)
    }
    
    // ===== 测试5：边界测试：正好达到目标 =====
    @Test
    fun `invoke with exact target minutes should return true`() = runBlocking {
        // Given
        val plan = createTestPlan(targetMinutes = 60)
        fakeRepository.addPlan(plan)
        
        // When - 分两次：40 + 20 = 60
        useCase(plan.id, actualMinutes = 40)
        val result = useCase(plan.id, actualMinutes = 20)
        
        // Then
        assert(result.isSuccess)
        assert(result.getOrNull() == true)
        
        val progress = fakeRepository.getProgress(plan.id, LocalDate.now())
        assert(progress?.actualFocusMinutes == 60)
    }
    
    // ===== 测试6：Repository异常处理 =====
    @Test
    fun `invoke should handle repository error`() = runBlocking {
        // Given
        val plan = createTestPlan()
        fakeRepository.addPlan(plan)
        fakeRepository.shouldThrowError = true
        
        // When
        val result = useCase(plan.id, actualMinutes = 25)
        
        // Then
        assert(result.isFailure)
    }
    
    // ===== 辅助方法 =====
    
    private fun createTestPlan(targetMinutes: Int = 60): PlanItem {
        return PlanItem(
            title = "测试计划",
            targetFocusMinutes = targetMinutes,
            plannedDate = LocalDate.now(),
            createdAt = Instant.now()
        )
    }
}



