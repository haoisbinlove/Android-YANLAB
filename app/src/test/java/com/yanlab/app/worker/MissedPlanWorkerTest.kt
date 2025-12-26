package com.yanlab.app.worker

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.yanlab.app.domain.planning.usecase.AutoMarkMissedPlansUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * MissedPlanWorker单元测试
 * 
 * 测试场景：
 * 1. Worker成功执行
 * 2. Worker执行失败并重试
 * 3. Worker返回正确的结果数据
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class MissedPlanWorkerTest {
    
    private lateinit var context: Context
    private lateinit var fakeUseCase: FakeAutoMarkMissedPlansUseCase
    
    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        fakeUseCase = FakeAutoMarkMissedPlansUseCase()
    }
    
    @Test
    fun `worker succeeds when use case returns success`() = runTest {
        // Given
        fakeUseCase.result = Result.success(5)
        val worker = TestListenableWorkerBuilder<MissedPlanWorker>(context)
            .build()
        
        // When
        val result = worker.doWork()
        
        // Then
        assertTrue(result is ListenableWorker.Result.Success)
        val outputData = (result as ListenableWorker.Result.Success).outputData
        assertEquals(5, outputData.getInt(MissedPlanWorker.KEY_MARKED_COUNT, -1))
    }
    
    @Test
    fun `worker retries when use case fails`() = runTest {
        // Given
        fakeUseCase.result = Result.failure(Exception("Database error"))
        val worker = TestListenableWorkerBuilder<MissedPlanWorker>(context)
            .setRunAttemptCount(0)
            .build()
        
        // When
        val result = worker.doWork()
        
        // Then
        assertTrue(result is ListenableWorker.Result.Retry)
    }
    
    @Test
    fun `worker fails after max retry attempts`() = runTest {
        // Given
        fakeUseCase.result = Result.failure(Exception("Database error"))
        val worker = TestListenableWorkerBuilder<MissedPlanWorker>(context)
            .setRunAttemptCount(3)  // 已重试3次
            .build()
        
        // When
        val result = worker.doWork()
        
        // Then
        assertTrue(result is ListenableWorker.Result.Failure)
        val outputData = (result as ListenableWorker.Result.Failure).outputData
        assertEquals("Database error", outputData.getString(MissedPlanWorker.KEY_ERROR_MESSAGE))
    }
    
    @Test
    fun `worker marks zero plans when none are missed`() = runTest {
        // Given
        fakeUseCase.result = Result.success(0)
        val worker = TestListenableWorkerBuilder<MissedPlanWorker>(context)
            .build()
        
        // When
        val result = worker.doWork()
        
        // Then
        assertTrue(result is ListenableWorker.Result.Success)
        val outputData = (result as ListenableWorker.Result.Success).outputData
        assertEquals(0, outputData.getInt(MissedPlanWorker.KEY_MARKED_COUNT, -1))
    }
}

/**
 * 假的AutoMarkMissedPlansUseCase用于测试
 */
class FakeAutoMarkMissedPlansUseCase : AutoMarkMissedPlansUseCase(
    repository = object : com.yanlab.app.domain.planning.repository.PlanningRepository {
        override fun observeTodayPlans() = kotlinx.coroutines.flow.flowOf(emptyList<com.yanlab.app.domain.planning.model.PlanItem>())
        override fun observePlansInRange(startDate: java.time.LocalDate, endDate: java.time.LocalDate) = kotlinx.coroutines.flow.flowOf(emptyList<com.yanlab.app.domain.planning.model.PlanItem>())
        override suspend fun getPlanById(planId: String) = null
        override suspend fun createPlan(plan: com.yanlab.app.domain.planning.model.PlanItem) = Result.success("")
        override suspend fun updatePlan(plan: com.yanlab.app.domain.planning.model.PlanItem) = Result.success(Unit)
        override suspend fun deletePlan(planId: String) = Result.success(Unit)
        override fun observeTodayProgress() = kotlinx.coroutines.flow.flowOf(emptyList<com.yanlab.app.domain.planning.model.PlanProgress>())
        override fun observeProgressInRange(startDate: java.time.LocalDate, endDate: java.time.LocalDate) = kotlinx.coroutines.flow.flowOf(emptyList<com.yanlab.app.domain.planning.model.PlanProgress>())
        override suspend fun getProgress(planId: String, date: java.time.LocalDate) = null
        override suspend fun updateProgress(progress: com.yanlab.app.domain.planning.model.PlanProgress) = Result.success(Unit)
        override suspend fun incrementFocusTime(planId: String, date: java.time.LocalDate, minutes: Int) = Result.success(Unit)
        override suspend fun markPlanCompleted(planId: String, date: java.time.LocalDate) = Result.success(Unit)
        override suspend fun markPlanMissed(planId: String, date: java.time.LocalDate) = Result.success(Unit)
        override fun observeTodayStats() = kotlinx.coroutines.flow.flowOf(com.yanlab.app.domain.planning.model.TodayStats(java.time.LocalDate.now(), 0, 0, 0, 0f, emptyList()))
        override fun observeWeeklyStats() = kotlinx.coroutines.flow.flowOf(com.yanlab.app.domain.planning.model.WeeklyStats(java.time.LocalDate.now(), java.time.LocalDate.now(), 0, 0, 0, 0f, emptyList()))
        override fun observeMonthlySummary() = kotlinx.coroutines.flow.flowOf(emptyList<com.yanlab.app.domain.planning.model.DayStats>())
        override suspend fun autoMarkMissedPlans() = result
    }
) {
    var result: Result<Int> = Result.success(0)
    
    override suspend fun invoke(): Result<Int> {
        return result
    }
}







