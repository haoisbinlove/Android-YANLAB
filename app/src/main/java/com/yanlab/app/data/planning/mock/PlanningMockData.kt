package com.yanlab.app.data.planning.mock

import com.yanlab.app.domain.planning.model.*
import java.time.Instant
import java.time.LocalDate

/**
 * 规划模块Mock数据
 * 
 * 提供示例数据用于阶段0的UI原型开发和测试
 */
object PlanningMockData {
    
    /**
     * 获取今日Mock计划列表
     */
    fun getTodayMockPlans(): List<PlanItem> {
        val today = LocalDate.now()
        return listOf(
            PlanItem(
                id = "plan-1",
                title = "完成数据结构作业",
                targetFocusMinutes = 120,
                plannedDate = today,
                createdAt = Instant.now().minusSeconds(3600 * 4), // 4小时前创建
                note = "第五章习题，重点是图的遍历算法"
            ),
            PlanItem(
                id = "plan-2",
                title = "阅读论文3篇",
                targetFocusMinutes = 90,
                plannedDate = today,
                createdAt = Instant.now().minusSeconds(1800 * 3), // 1.5小时前创建
                note = "关于深度学习的最新研究"
            ),
            PlanItem(
                id = "plan-3",
                title = "复习英语单词",
                targetFocusMinutes = 50,
                plannedDate = today,
                createdAt = Instant.now().minusSeconds(900), // 15分钟前创建
                note = "托福词汇List 10-12，背诵100个单词"
            ),
            PlanItem(
                id = "plan-4",
                title = "准备项目汇报PPT",
                targetFocusMinutes = 60,
                plannedDate = today,
                createdAt = Instant.now().minusSeconds(300), // 5分钟前创建
                note = "下周一需要向导师汇报进度"
            ),
            PlanItem(
                id = "plan-5",
                title = "锻炼身体",
                targetFocusMinutes = 30,
                plannedDate = today,
                createdAt = Instant.now(),
                note = "跑步或健身操，保持健康"
            )
        )
    }
    
    /**
     * 获取今日Mock进度列表
     */
    fun getTodayMockProgress(): List<PlanProgress> {
        val today = LocalDate.now()
        return listOf(
            PlanProgress(
                planId = "plan-1",
                date = today,
                actualFocusMinutes = 75,
                status = PlanDailyStatus.IN_PROGRESS,
                lastUpdateAt = Instant.now().minusSeconds(600)
            ),
            PlanProgress(
                planId = "plan-2",
                date = today,
                actualFocusMinutes = 0,
                status = PlanDailyStatus.NOT_STARTED,
                lastUpdateAt = Instant.now().minusSeconds(1800)
            ),
            PlanProgress(
                planId = "plan-3",
                date = today,
                actualFocusMinutes = 50,
                status = PlanDailyStatus.COMPLETED,
                completedAt = Instant.now().minusSeconds(300),
                lastUpdateAt = Instant.now().minusSeconds(300)
            ),
            PlanProgress(
                planId = "plan-4",
                date = today,
                actualFocusMinutes = 20,
                status = PlanDailyStatus.IN_PROGRESS,
                lastUpdateAt = Instant.now().minusSeconds(120)
            ),
            PlanProgress(
                planId = "plan-5",
                date = today,
                actualFocusMinutes = 0,
                status = PlanDailyStatus.NOT_STARTED,
                lastUpdateAt = Instant.now()
            )
        )
    }
    
    /**
     * 获取本周Mock统计数据
     */
    fun getWeeklyMockStats(): WeeklyStats {
        val today = LocalDate.now()
        val startOfWeek = today.minusDays(6)
        
        return WeeklyStats(
            startDate = startOfWeek,
            endDate = today,
            totalFocusMinutes = 540,
            totalCompleted = 12,
            totalPlans = 18,
            completionRate = 66.7f,
            dailyData = List(7) { dayOffset ->
                val date = startOfWeek.plusDays(dayOffset.toLong())
                DayStats(
                    date = date,
                    totalPlans = (2..4).random(),
                    completedPlans = (1..3).random(),
                    focusMinutes = (30..120).random()
                )
            }
        )
    }
    
    /**
     * 获取月度Mock汇总数据
     */
    fun getMonthlySummary(): List<DayStats> {
        val today = LocalDate.now()
        val startDate = today.minusDays(29)
        
        return List(30) { dayOffset ->
            val date = startDate.plusDays(dayOffset.toLong())
            DayStats(
                date = date,
                totalPlans = (1..5).random(),
                completedPlans = (0..4).random(),
                focusMinutes = (0..150).random()
            )
        }
    }
    
    /**
     * 获取今日Mock统计汇总
     */
    fun getTodayMockStats(): TodayStats {
        val today = LocalDate.now()
        val plans = getTodayMockPlans()
        val progress = getTodayMockProgress()
        
        return TodayStats(
            date = today,
            totalPlans = plans.size,
            completedPlans = progress.count { it.status == PlanDailyStatus.COMPLETED },
            totalFocusMinutes = progress.sumOf { it.actualFocusMinutes },
            averageCompletionRate = 62.5f,
            planDetails = progress.mapNotNull { prog ->
                val plan = plans.find { it.id == prog.planId }
                plan?.let {
                    PlanStatsDetail(
                        planId = plan.id,
                        title = plan.title,
                        targetMinutes = plan.targetFocusMinutes,
                        actualMinutes = prog.actualFocusMinutes,
                        status = prog.status
                    )
                }
            }
        )
    }
}



