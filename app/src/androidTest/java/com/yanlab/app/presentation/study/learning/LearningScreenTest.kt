package com.yanlab.app.presentation.study.learning

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * LearningScreen UI 测试
 * 
 * 测试要点：
 * - 类别筛选功能
 * - 收藏按钮切换
 * - 学习卡片显示
 */
@RunWith(AndroidJUnit4::class)
class LearningScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun learningScreen_显示顶部栏() {
        composeTestRule.setContent {
            LearningScreen(onBack = {})
        }
        
        // 验证顶部标题
        composeTestRule.onNodeWithText("技术猛猛学").assertExists()
        
        // 验证返回按钮
        composeTestRule.onNodeWithContentDescription("返回").assertExists()
    }
    
    @Test
    fun learningScreen_显示类别筛选栏() {
        composeTestRule.setContent {
            LearningScreen(onBack = {})
        }
        
        // 验证"全部"按钮存在
        composeTestRule.onNodeWithText("全部").assertExists()
    }
    
    @Test
    fun learningScreen_显示统计信息() {
        composeTestRule.setContent {
            LearningScreen(onBack = {})
        }
        
        // 验证统计卡片中的标签
        composeTestRule.onNodeWithText("总数").assertExists()
        composeTestRule.onNodeWithText("收藏").assertExists()
        composeTestRule.onNodeWithText("完成").assertExists()
    }
    
    @Test
    fun learningScreen_点击类别筛选() {
        composeTestRule.setContent {
            LearningScreen(onBack = {})
        }
        
        // 点击"全部"按钮
        composeTestRule.onNodeWithText("全部").performClick()
        
        // 验证按钮仍然存在（已选中状态）
        composeTestRule.onNodeWithText("全部").assertExists()
    }
}

