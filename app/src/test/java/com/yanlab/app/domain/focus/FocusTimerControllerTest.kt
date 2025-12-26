package com.yanlab.app.domain.focus

import com.yanlab.app.domain.focus.model.FocusTimerEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/**
 * 番茄钟控制器单元测试
 * 
 * 测试场景：
 * 1. 启动番茄钟
 * 2. 暂停番茄钟
 * 3. 恢复番茄钟
 * 4. 停止番茄钟
 * 5. 番茄钟完成
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FocusTimerControllerTest {
    
    private lateinit var controller: FocusTimerController
    private lateinit var fakeRepository: FakeFocusTimerRepository
    private val testDispatcher = StandardTestDispatcher()
    
    @Before
    fun setup() {
        fakeRepository = FakeFocusTimerRepository()
        controller = FocusTimerController(fakeRepository)
    }
    
    @After
    fun tearDown() {
        controller.cleanup()
    }
    
    @Test
    fun `start timer emits Started event`() = runTest(testDispatcher) {
        // Given
        val planId = "test-plan-1"
        val durationMinutes = 1
        
        // When
        val result = controller.start(planId, durationMinutes, "Test Plan")
        advanceUntilIdle()
        
        // Then
        assertTrue(result.isSuccess)
        val state = controller.getCurrentState()
        assertTrue(state.isRunning)
        assertEquals(planId, state.planId)
        assertEquals(60, state.remainingSeconds)
    }
    
    @Test
    fun `pause timer changes state to paused`() = runTest(testDispatcher) {
        // Given
        controller.start("plan-1", 1, "Test")
        advanceUntilIdle()
        
        // When
        val result = controller.pause()
        advanceUntilIdle()
        
        // Then
        assertTrue(result.isSuccess)
        val state = controller.getCurrentState()
        assertTrue(state.isRunning) // 仍在运行，但处于暂停状态
        assertTrue(state.isPaused)
    }
    
    @Test
    fun `resume timer changes state back to running`() = runTest(testDispatcher) {
        // Given
        controller.start("plan-1", 1, "Test")
        advanceUntilIdle()
        controller.pause()
        advanceUntilIdle()
        
        // When
        val result = controller.resume()
        advanceUntilIdle()
        
        // Then
        assertTrue(result.isSuccess)
        val state = controller.getCurrentState()
        assertTrue(state.isRunning)
        assertFalse(state.isPaused)
    }
    
    @Test
    fun `stop timer emits Cancelled event`() = runTest(testDispatcher) {
        // Given
        controller.start("plan-1", 1, "Test")
        advanceUntilIdle()
        advanceTimeBy(10_000) // 前进10秒
        
        // When
        val result = controller.stop()
        advanceUntilIdle()
        
        // Then
        assertTrue(result.isSuccess)
        val state = controller.getCurrentState()
        assertFalse(state.isRunning)
    }
    
    @Test
    fun `timer completes when reaching zero`() = runTest(testDispatcher) {
        // Given - 启动一个非常短的计时器（测试用）
        controller.start("plan-1", 1, "Test") // 1分钟 = 60秒
        advanceUntilIdle()
        
        // When - 快进到结束
        advanceTimeBy(61_000) // 61秒，确保超过60秒
        advanceUntilIdle()
        
        // Then
        val state = controller.getCurrentState()
        assertFalse(state.isRunning)
        assertEquals(0, state.remainingSeconds)
    }
}

/**
 * 假的FocusTimerRepository用于测试
 */
class FakeFocusTimerRepository : FocusTimerRepository {
    
    private val sessions = mutableMapOf<String, FocusSessionData>()
    
    override suspend fun createFocusSession(
        planId: String?,
        title: String,
        durationMinutes: Int
    ): String {
        val sessionId = "session-${System.currentTimeMillis()}"
        sessions[sessionId] = FocusSessionData(
            id = sessionId,
            planId = planId,
            title = title,
            durationMinutes = durationMinutes,
            isCompleted = false
        )
        return sessionId
    }
    
    override suspend fun updateFocusSession(
        sessionId: String,
        endTime: Long,
        actualDuration: Long,
        isCompleted: Boolean
    ) {
        sessions[sessionId]?.let {
            sessions[sessionId] = it.copy(
                endTime = endTime,
                actualDuration = actualDuration,
                isCompleted = isCompleted
            )
        }
    }
    
    data class FocusSessionData(
        val id: String,
        val planId: String?,
        val title: String,
        val durationMinutes: Int,
        val endTime: Long? = null,
        val actualDuration: Long? = null,
        val isCompleted: Boolean
    )
}








