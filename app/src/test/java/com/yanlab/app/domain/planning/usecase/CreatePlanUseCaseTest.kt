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
 * CreatePlanUseCase 单元测试
 * 
 * 测试覆盖：
 * 1. 成功创建计划
 * 2. 标题为空失败
 * 3. 目标时长≤0失败
 * 4. 重复计划名称失败
 * 5. Repository异常处理
 */
class CreatePlanUseCaseTest {
    
    private lateinit var fakeRepository: FakePlanningRepository
    private lateinit var useCase: CreatePlanUseCase
    
    @Before
    fun setup() {
        fakeRepository = FakePlanningRepository()
        useCase = CreatePlanUseCase(fakeRepository)
    }
    
    @After
    fun teardown() {
        fakeRepository.clear()
    }
    
    // ===== 测试1：成功创建计划 =====
    @Test
    fun `invoke with valid input should create plan successfully`() = runBlocking {
        // Given
        val title = "测试计划"
        val targetMinutes = 60
        
        // When
        val result = useCase(title, targetMinutes)
        
        // Then
        assert(result.isSuccess)
        val planId = result.getOrNull()
        assert(planId != null)
        
        val savedPlan = fakeRepository.getPlanById(planId!!)
        assert(savedPlan != null)
        assert(savedPlan?.title == title)
        assert(savedPlan?.targetFocusMinutes == targetMinutes)
    }
    
    // ===== 测试2：标题为空失败 =====
    @Test
    fun `invoke with blank title should fail`() = runBlocking {
        // Given
        val title = "   "  // 空白标题
        val targetMinutes = 60
        
        // When
        val result = useCase(title, targetMinutes)
        
        // Then
        assert(result.isFailure)
        assert(result.exceptionOrNull() is IllegalArgumentException)
    }
    
    // ===== 测试3：目标时长≤0失败 =====
    @Test
    fun `invoke with invalid target minutes should fail`() = runBlocking {
        // Given
        val title = "测试计划"
        val targetMinutes = 0  // 无效时长
        
        // When
        val result = useCase(title, targetMinutes)
        
        // Then
        assert(result.isFailure)
        assert(result.exceptionOrNull() is IllegalArgumentException)
    }
    
    // ===== 测试4：重复计划名称失败 =====
    @Test
    fun `invoke with duplicate title on same date should fail`() = runBlocking {
        // Given
        val title = "重复计划"
        val targetMinutes = 60
        val today = LocalDate.now()
        
        // 先创建一个计划
        val existingPlan = PlanItem(
            title = title,
            targetFocusMinutes = targetMinutes,
            plannedDate = today,
            createdAt = Instant.now()
        )
        fakeRepository.addPlan(existingPlan)
        
        // When - 尝试创建同名计划
        val result = useCase(title, targetMinutes, today)
        
        // Then
        assert(result.isFailure)
        assert(result.exceptionOrNull()?.message?.contains("同名计划") == true)
    }
    
    // ===== 测试5：不同日期可以创建同名计划 =====
    @Test
    fun `invoke with same title on different date should succeed`() = runBlocking {
        // Given
        val title = "每日计划"
        val targetMinutes = 60
        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        
        // 今天创建一个计划
        val todayPlan = PlanItem(
            title = title,
            targetFocusMinutes = targetMinutes,
            plannedDate = today,
            createdAt = Instant.now()
        )
        fakeRepository.addPlan(todayPlan)
        
        // When - 明天创建同名计划
        val result = useCase(title, targetMinutes, tomorrow)
        
        // Then
        assert(result.isSuccess)
    }
    
    // ===== 测试6：标题自动trim =====
    @Test
    fun `invoke should trim title whitespace`() = runBlocking {
        // Given
        val title = "  测试计划  "
        val targetMinutes = 60
        
        // When
        val result = useCase(title, targetMinutes)
        
        // Then
        assert(result.isSuccess)
        val planId = result.getOrNull()
        val savedPlan = fakeRepository.getPlanById(planId!!)
        assert(savedPlan?.title == "测试计划")  // 已trim
    }
}



