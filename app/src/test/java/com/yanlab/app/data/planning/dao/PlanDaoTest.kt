package com.yanlab.app.data.planning.dao

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.yanlab.app.data.local.YANLABDatabase
import com.yanlab.app.data.planning.entity.PlanEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * PlanDao 单元测试
 * 
 * 测试覆盖：
 * 1. 插入计划
 * 2. 根据日期查询
 * 3. 更新计划
 * 4. 删除计划
 * 5. 重复检查
 */
class PlanDaoTest {
    
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()
    
    private lateinit var database: YANLABDatabase
    private lateinit var planDao: PlanDao
    
    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            YANLABDatabase::class.java
        ).allowMainThreadQueries().build()
        
        planDao = database.planDao()
    }
    
    @After
    fun teardown() {
        database.close()
    }
    
    // ===== 测试1：插入计划 =====
    @Test
    fun `insertPlan should insert plan successfully`() = runBlocking {
        // Given
        val plan = createTestPlan("plan-1", "测试计划1")
        
        // When
        planDao.insertPlan(plan)
        val result = planDao.getPlanById("plan-1")
        
        // Then
        assert(result != null)
        assert(result?.title == "测试计划1")
    }
    
    // ===== 测试2：根据日期查询 =====
    @Test
    fun `observePlansByDate should return plans for specific date`() = runBlocking {
        // Given
        val today = LocalDate.now().toEpochDay()
        val tomorrow = LocalDate.now().plusDays(1).toEpochDay()
        
        val plan1 = createTestPlan("plan-1", "今日计划1", today)
        val plan2 = createTestPlan("plan-2", "今日计划2", today)
        val plan3 = createTestPlan("plan-3", "明日计划", tomorrow)
        
        planDao.insertPlan(plan1)
        planDao.insertPlan(plan2)
        planDao.insertPlan(plan3)
        
        // When
        val todayPlans = planDao.observePlansByDate(today).first()
        
        // Then
        assert(todayPlans.size == 2)
        assert(todayPlans.any { it.id == "plan-1" })
        assert(todayPlans.any { it.id == "plan-2" })
        assert(todayPlans.none { it.id == "plan-3" })
    }
    
    // ===== 测试3：更新计划 =====
    @Test
    fun `updatePlan should update plan successfully`() = runBlocking {
        // Given
        val plan = createTestPlan("plan-1", "原标题")
        planDao.insertPlan(plan)
        
        // When
        val updatedPlan = plan.copy(title = "新标题", updatedAt = Instant.now().toEpochMilli())
        planDao.updatePlan(updatedPlan)
        val result = planDao.getPlanById("plan-1")
        
        // Then
        assert(result?.title == "新标题")
    }
    
    // ===== 测试4：删除计划 =====
    @Test
    fun `deletePlanById should delete plan successfully`() = runBlocking {
        // Given
        val plan = createTestPlan("plan-1", "待删除计划")
        planDao.insertPlan(plan)
        
        // When
        planDao.deletePlanById("plan-1")
        val result = planDao.getPlanById("plan-1")
        
        // Then
        assert(result == null)
    }
    
    // ===== 测试5：重复检查 =====
    @Test
    fun `getPlanByDateAndTitle should find duplicate plan`() = runBlocking {
        // Given
        val today = LocalDate.now().toEpochDay()
        val plan1 = createTestPlan("plan-1", "重复标题", today)
        planDao.insertPlan(plan1)
        
        // When
        val duplicate = planDao.getPlanByDateAndTitle(today, "重复标题")
        val notFound = planDao.getPlanByDateAndTitle(today, "不存在的标题")
        
        // Then
        assert(duplicate != null)
        assert(duplicate?.id == "plan-1")
        assert(notFound == null)
    }
    
    // ===== 辅助方法 =====
    
    private fun createTestPlan(
        id: String,
        title: String,
        plannedDate: Long = LocalDate.now().toEpochDay()
    ): PlanEntity {
        val now = Instant.now().toEpochMilli()
        return PlanEntity(
            id = id,
            title = title,
            targetFocusMinutes = 60,
            plannedDate = plannedDate,
            note = null,
            createdAt = now,
            updatedAt = now
        )
    }
}



