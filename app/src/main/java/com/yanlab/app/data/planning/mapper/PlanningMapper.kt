package com.yanlab.app.data.planning.mapper

import com.yanlab.app.data.planning.entity.PlanEntity
import com.yanlab.app.data.planning.entity.PlanProgressEntity
import com.yanlab.app.domain.planning.model.PlanDailyStatus
import com.yanlab.app.domain.planning.model.PlanItem
import com.yanlab.app.domain.planning.model.PlanProgress
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * 规划模块Mapper
 * 
 * 负责Entity与Domain Model之间的双向转换
 */
class PlanningMapper @Inject constructor() {
    
    // ========== PlanItem 转换 ==========
    
    /**
     * Entity -> Domain Model
     */
    fun toDomain(entity: PlanEntity): PlanItem {
        return PlanItem(
            id = entity.id,
            title = entity.title,
            targetFocusMinutes = entity.targetFocusMinutes,
            plannedDate = LocalDate.ofEpochDay(entity.plannedDate),
            createdAt = Instant.ofEpochMilli(entity.createdAt),
            note = entity.note
        )
    }
    
    /**
     * Domain Model -> Entity
     */
    fun toEntity(model: PlanItem, ownerId: String = ""): PlanEntity {
        return PlanEntity(
            id = model.id,
            ownerId = ownerId,
            title = model.title,
            targetFocusMinutes = model.targetFocusMinutes,
            plannedDate = model.plannedDate.toEpochDay(),
            note = model.note,
            createdAt = model.createdAt.toEpochMilli(),
            updatedAt = Instant.now().toEpochMilli()
        )
    }
    
    /**
     * 批量转换：Entity List -> Domain List
     */
    fun toDomainList(entities: List<PlanEntity>): List<PlanItem> {
        return entities.map { toDomain(it) }
    }
    
    /**
     * 批量转换：Domain List -> Entity List
     */
    fun toEntityList(models: List<PlanItem>): List<PlanEntity> {
        return models.map { toEntity(it) }
    }
    
    // ========== PlanProgress 转换 ==========
    
    /**
     * Entity -> Domain Model
     */
    fun progressToDomain(entity: PlanProgressEntity): PlanProgress {
        return PlanProgress(
            planId = entity.planId,
            date = LocalDate.ofEpochDay(entity.date),
            actualFocusMinutes = entity.actualFocusMinutes,
            status = PlanDailyStatus.valueOf(entity.status),
            completedAt = entity.completedAt?.let { Instant.ofEpochMilli(it) },
            lastUpdateAt = Instant.ofEpochMilli(entity.lastUpdateAt)
        )
    }
    
    /**
     * Domain Model -> Entity
     */
    fun progressToEntity(model: PlanProgress): PlanProgressEntity {
        return PlanProgressEntity(
            planId = model.planId,
            date = model.date.toEpochDay(),
            actualFocusMinutes = model.actualFocusMinutes,
            status = model.status.name,
            completedAt = model.completedAt?.toEpochMilli(),
            lastUpdateAt = model.lastUpdateAt.toEpochMilli()
        )
    }
    
    /**
     * 批量转换：Progress Entity List -> Domain List
     */
    fun progressToDomainList(entities: List<PlanProgressEntity>): List<PlanProgress> {
        return entities.map { progressToDomain(it) }
    }
    
    /**
     * 批量转换：Progress Domain List -> Entity List
     */
    fun progressToEntityList(models: List<PlanProgress>): List<PlanProgressEntity> {
        return models.map { progressToEntity(it) }
    }
}


