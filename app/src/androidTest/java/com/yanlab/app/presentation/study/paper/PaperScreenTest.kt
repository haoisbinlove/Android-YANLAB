package com.yanlab.app.presentation.study.paper

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PaperScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun paperScreen_默认显示国际期刊体系结构() {
        composeTestRule.setContent { PaperScreen(onBack = {}) }

        composeTestRule.onNodeWithText("论文我超爱").assertExists()
        composeTestRule.onNodeWithContentDescription("返回").assertExists()
        composeTestRule.onNodeWithText("国际期刊").assertExists()
        composeTestRule.onNodeWithText("中文期刊").assertExists()
        composeTestRule.onNodeWithText("计算机体系结构 / 并行与分布计算 / 存储系统").assertExists()
        composeTestRule.onNodeWithText("TOCS").assertExists()
    }

    @Test
    fun paperScreen_切换到中文目录后显示默认大数据挖掘() {
        composeTestRule.setContent { PaperScreen(onBack = {}) }

        composeTestRule.onNodeWithText("中文期刊").performClick()
        composeTestRule.onNodeWithText("大数据挖掘与分析 Big Data Mining and Analytics").assertExists()
        composeTestRule.onNodeWithText("Big Data Mining and Analytics").assertExists()
    }

    @Test
    fun paperScreen_搜索后仍展示匹配期刊() {
        composeTestRule.setContent { PaperScreen(onBack = {}) }

        composeTestRule.onNodeWithText("搜索期刊简称、全称或出版社").performTextInput("TOCS")
        composeTestRule.onNodeWithText("TOCS").assertExists()
    }

    @Test
    fun paperScreen_默认展示操作按钮() {
        composeTestRule.setContent { PaperScreen(onBack = {}) }

        composeTestRule.onNodeWithText("复制链接").assertExists()
        composeTestRule.onNodeWithText("浏览器打开").assertExists()
    }
}
