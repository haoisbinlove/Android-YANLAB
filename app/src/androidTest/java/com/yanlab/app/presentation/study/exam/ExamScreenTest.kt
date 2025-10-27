package com.yanlab.app.presentation.study.exam

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * ExamScreen UI 测试
 * 
 * 测试要点：
 * - 考试类型切换
 * - 打卡功能
 * - 题库列表显示
 */
@RunWith(AndroidJUnit4::class)
class ExamScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun examScreen_显示顶部栏() {
        composeTestRule.setContent {
            ExamScreen(onBack = {})
        }
        
        // 验证顶部标题
        composeTestRule.onNodeWithText("考公考公！").assertExists()
        
        // 验证返回按钮
        composeTestRule.onNodeWithContentDescription("返回").assertExists()
    }
    
    @Test
    fun examScreen_显示考试类型切换器() {
        composeTestRule.setContent {
            ExamScreen(onBack = {})
        }
        
        // 验证考试类型按钮
        composeTestRule.onNodeWithText("公务员").assertExists()
        composeTestRule.onNodeWithText("事业单位").assertExists()
    }
    
    @Test
    fun examScreen_点击考试类型切换() {
        composeTestRule.setContent {
            ExamScreen(onBack = {})
        }
        
        // 点击"事业单位"
        composeTestRule.onNodeWithText("事业单位").performClick()
        
        // 验证按钮仍然存在
        composeTestRule.onNodeWithText("事业单位").assertExists()
    }
    
    @Test
    fun examScreen_显示打卡相关UI() {
        composeTestRule.setContent {
            ExamScreen(onBack = {})
        }
        
        // 验证连续打卡天数文本
        composeTestRule.onNode(
            hasText("连续", substring = true)
        ).assertExists()
    }
    
    @Test
    fun examScreen_显示题库列表标题() {
        composeTestRule.setContent {
            ExamScreen(onBack = {})
        }
        
        // 验证题库列表标题
        composeTestRule.onNodeWithText("📚 题库列表").assertExists()
    }
}

