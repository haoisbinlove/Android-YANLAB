package com.yanlab.app.presentation.study.paper

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PaperScreen UI 测试
 * 
 * 测试要点：
 * - 资源导航菜单展示
 * - 资源详情页面展示
 * - 复制链接功能
 */
@RunWith(AndroidJUnit4::class)
class PaperScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun paperScreen_显示顶部栏和菜单按钮() {
        composeTestRule.setContent {
            PaperScreen(onBack = {})
        }
        
        // 验证顶部标题
        composeTestRule.onNodeWithText("论文我超爱").assertExists()
        
        // 验证返回按钮
        composeTestRule.onNodeWithContentDescription("返回").assertExists()
        
        // 验证菜单按钮
        composeTestRule.onNodeWithContentDescription("资源导航").assertExists()
    }
    
    @Test
    fun paperScreen_点击菜单按钮显示资源列表() {
        composeTestRule.setContent {
            PaperScreen(onBack = {})
        }
        
        // 点击菜单按钮
        composeTestRule.onNodeWithContentDescription("资源导航").performClick()
        
        // 验证资源导航标题出现
        composeTestRule.onNodeWithText("📚 资源导航").assertExists()
    }
    
    @Test
    fun paperScreen_显示默认资源详情() {
        composeTestRule.setContent {
            PaperScreen(onBack = {})
        }
        
        // 应该显示资源详情页面的提示文字
        composeTestRule.onNodeWithText("为了您能更好更方便地使用服务，请您复制链接到浏览器中打开（害羞）")
            .assertExists()
    }
    
    @Test
    fun paperScreen_复制按钮存在() {
        composeTestRule.setContent {
            PaperScreen(onBack = {})
        }
        
        // 验证复制链接按钮
        composeTestRule.onNodeWithText("复制链接").assertExists()
    }
}

