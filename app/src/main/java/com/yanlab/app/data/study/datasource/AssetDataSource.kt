package com.yanlab.app.data.study.datasource

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Assets数据源
 * 
 * 负责从assets目录读取和解析JSON文件
 * 提供学习板块所需的Mock数据
 */
@Singleton
class AssetDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val json = Json {
        ignoreUnknownKeys = true  // 忽略未知字段
        isLenient = true  // 宽松模式
    }
    
    /**
     * 读取论文资源JSON
     * 
     * @return List<PaperResourceDto> 论文资源列表
     * @throws Exception 文件读取或解析失败时抛出异常
     */
    fun loadPaperResources(): List<PaperResourceDto> {
        return try {
            val jsonString = context.assets
                .open("study/papers.json")
                .bufferedReader()
                .use { it.readText() }
            
            val wrapper = json.decodeFromString<PapersWrapper>(jsonString)
            wrapper.papers
        } catch (e: Exception) {
            // 生产环境应该记录日志
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * 读取学习项目JSON
     * 
     * @return List<LearningItemDto> 学习项目列表
     * @throws Exception 文件读取或解析失败时抛出异常
     */
    fun loadLearningItems(): List<LearningItemDto> {
        return try {
            val jsonString = context.assets
                .open("study/lessons.json")
                .bufferedReader()
                .use { it.readText() }
            
            val wrapper = json.decodeFromString<LessonsWrapper>(jsonString)
            wrapper.lessons
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    /**
     * 读取题库JSON
     * 
     * @return List<QuestionBankDto> 题库列表
     * @throws Exception 文件读取或解析失败时抛出异常
     */
    fun loadQuestionBanks(): List<QuestionBankDto> {
        return try {
            val jsonString = context.assets
                .open("study/exam_banks.json")
                .bufferedReader()
                .use { it.readText() }
            
            val wrapper = json.decodeFromString<ExamBanksWrapper>(jsonString)
            wrapper.examBanks
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    /**
     * 读取示例题目（用于演示“刷题”功能）
     *
     * @return Map<bankId, List<PracticeQuestionDto>>
     */
    fun loadPracticeQuestionsDemo(): Map<String, List<PracticeQuestionDto>> {
        return try {
            val jsonString = context.assets
                .open("study/exam_questions_demo.json")
                .bufferedReader()
                .use { it.readText() }

            val wrapper = json.decodeFromString<ExamQuestionsWrapper>(jsonString)
            wrapper.banks.associate { it.bankId to it.questions }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }

    /**
     * 读取“技术猛猛学”练习/试卷示例题（用于演示“刷题/答题”流程）
     *
     * @return Map<lessonId, List<PracticeQuestionDto>>
     */
    fun loadTechLearningQuestionsDemo(): Map<String, List<PracticeQuestionDto>> {
        return try {
            val jsonString = context.assets
                .open("study/tech_learning_questions_demo.json")
                .bufferedReader()
                .use { it.readText() }

            val wrapper = json.decodeFromString<ExamQuestionsWrapper>(jsonString)
            wrapper.banks.associate { it.bankId to it.questions }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyMap()
        }
    }
}
