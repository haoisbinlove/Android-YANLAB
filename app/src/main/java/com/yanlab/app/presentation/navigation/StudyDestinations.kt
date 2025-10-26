package com.yanlab.app.presentation.navigation

/**
 * 学习板块路由定义
 * 
 * 定义学习板块所有路由常量，用于Navigation组件的导航管理。
 * 包含三个主要子模块：论文我超爱、技术猛猛学、考公考公！
 * 
 * @author YANLAB Team
 * @since v1.3 - Phase 1
 */
object StudyDestinations {
    
    // ========== 主路由 ==========
    /** 学习板块根路由 */
    const val Root = "study"
    
    // ========== 子模块路由 ==========
    /** 论文我超爱 - 学术资源浏览 */
    const val Paper = "study/paper"
    
    /** 技术猛猛学 - 课程学习 */
    const val Learning = "study/learning"
    
    /** 考公考公！ - 考试题库 */
    const val Exam = "study/exam"
    
    // ========== 子页面路由（占位，后续扩展） ==========
    /** 课程详情页 - 带参数 {lessonId} */
    const val LessonDetail = "study/learning/{lessonId}"
    
    /** 刷题会话页 - 带参数 {bankId} */
    const val PracticeSession = "study/exam/{bankId}"
    
    // ========== 路由参数键 ==========
    object Args {
        /** 课程ID参数键 */
        const val LessonId = "lessonId"
        
        /** 题库ID参数键 */
        const val BankId = "bankId"
    }
    
    // ========== 辅助函数：构建带参数的路由 ==========
    /**
     * 构建课程详情路由
     * @param lessonId 课程ID
     * @return 完整的课程详情路由字符串
     */
    fun lessonDetail(lessonId: String): String {
        return "study/learning/$lessonId"
    }
    
    /**
     * 构建刷题会话路由
     * @param bankId 题库ID
     * @return 完整的刷题会话路由字符串
     */
    fun practiceSession(bankId: String): String {
        return "study/exam/$bankId"
    }
}

