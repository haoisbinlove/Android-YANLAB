package com.yanlab.app.data.planning.dao

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.yanlab.app.data.local.YANLABDatabase
import com.yanlab.app.data.planning.entity.PlanEntity
import com.yanlab.app.data.planning.entity.PlanProgressEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

/**
 * PlanProgressDao 单元测试
 * 
 * 测试覆盖：
 * 1. 插入进度
 * 2. 更新专注时长
 * 3. 更新状态
 * 4. 聚合查询
 * 5. 级联删除
 */
class PlanProgressDaoTest {
    
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()
    
    private lateinit var database: YANLABDatabase
    private lateinit var planDao: PlanDao
    private lateinit var progressDao: PlanProgressDao
    
    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            YANLABDatabase::class.java
        ).allowMainThreadQueries().build()
        
        planDao = database.planDao()
        progressDao = database.planProgressDao()
    }
    
    @After
    fun teardown() {
        database.close()
    }
    
    // ===== 测试1：插入进度 =====
    @Test
    fun `insertProgress should insert progress successfully`() = runBlocking {
        // Given
        setupPlanForProgress("plan-1")
        val progress = createTestProgress("plan-1")
        
        // When
        progressDao.insertProgress(progress)
        val result = progressDao.getProgress("plan-1", LocalDate.now().toEpochDay())
        
        // Then
        assert(result != null)
        assert(result?.planId == "plan-1")
        assert(result?.status == "NOT_STARTED")
    }
    
    // ===== 测试2：更新专注时长（累加） =====
    @Test
    fun `incrementFocusMinutes should add minutes correctly`() = runBlocking {
        // Given
        setupPlanForProgress("plan-1")
        val progress = createTestProgress("plan-1", actualMinutes = 30)
        progressDao.insertProgress(progress)
        
        // When
        progressDao.incrementFocusMinutes(
            "plan-1",
            LocalDate.now().toEpochDay(),
            20,
            Instant.now().toEpochMilli()
        )
        val result = progressDao.getProgress("plan-1", LocalDate.now().toEpochDay())
        
        // Then
        assert(result?.actualFocusMinutes == 50) // 30 + 20
    }
    
    // ===== 测试3：更新状态 =====
    @Test
    fun `updateStatus should update status correctly`() = runBlocking {
        // Given
        setupPlanForProgress("plan-1")
        val progress = createTestProgress("plan-1", status = "NOT_STARTED")
        progressDao.insertProgress(progress)
        
        // When
        progressDao.updateStatus(
            "plan-1",
            LocalDate.now().toEpochDay(),
            "IN_PROGRESS",
            Instant.now().toEpochMilli()
        )
        val result = progressDao.getProgress("plan-1", LocalDate.now().toEpochDay())
        
        // Then
        assert(result?.status == "IN_PROGRESS")
    }
    
    // ===== 测试4：聚合查询 =====
    @Test
    fun `observeDailySummary should return correct aggregated data`() = runBlocking {
        // Given
        val today = LocalDate.now().toEpochDay()
        
        setupPlanForProgress("plan-1")
        setupPlanForProgress("plan-2")
        setupPlanForProgress("plan-3")
        
        progressDao.insertProgress(createTestProgress("plan-1", actualMinutes = 30, status = "COMPLETED"))
        progressDao.insertProgress(createTestProgress("plan-2", actualMinutes = 45, status = "COMPLETED"))
        progressDao.insertProgress(createTestProgress("plan-3", actualMinutes = 20, status = "IN_PROGRESS"))
        
        // When
        val summary = progressDao.observeDailySummary(today, today).first()
        
        // Then
        assert(summary.size == 1)
        assert(summary[0].totalPlans == 3)
        assert(summary[0].completedPlans == 2)
        assert(summary[0].totalMinutes == 95) // 30 + 45 + 20
    }
    
    // ===== 测试5：级联删除 =====
    @Test
    fun `delete plan should cascade delete progress`() = runBlocking {
        // Given
        setupPlanForProgress("plan-1")
        val progress = createTestProgress("plan-1")
        progressDao.insertProgress(progress)
        
        // When
        planDao.deletePlanById("plan-1")
        val result = progressDao.getProgress("plan-1", LocalDate.now().toEpochDay())
        
        // Then
        assert(result == null) // 进度应该被级联删除
    }
    
    // ===== 辅助方法 =====
    
    private suspend fun setupPlanForProgress(planId: String) {
        val now = Instant.now().toEpochMilli()
        val plan = PlanEntity(
            id = planId,
            title = "测试计划$planId",
            targetFocusMinutes = 60,
            plannedDate = LocalDate.now().toEpochDay(),
            note = null,
            createdAt = now,
            updatedAt = now
        )
        planDao.insertPlan(plan)
    }
    
    private fun createTestProgress(
        planId: String,
        actualMinutes: Int = 0,
        status: String = "NOT_STARTED"
    ): PlanProgressEntity {
        return PlanProgressEntity(
            planId = planId,
            date = LocalDate.now().toEpochDay(),
            actualFocusMinutes = actualMinutes,
            status = status,
            completedAt = null,
            lastUpdateAt = Instant.now().toEpochMilli()
        )
    }
}



