package com.yanlab.app.domain.study.model

/**
 * 论文资源 Domain 模型
 * 
 * 纯业务对象，与框架无关，用于Domain层和Presentation层交互
 */
data class PaperResource(
    val id: String,
    val title: String,
    val url: String,
    val type: ResourceType,
    val parentId: String? = null
)

/**
 * 资源类型枚举
 */
enum class ResourceType {
    /** 链接类型 - 可直接点击跳转 */
    LINK,
    
    /** 分组类型 - 可折叠展开的目录组 */
    GROUP;
    
    /**
     * 是否为叶子节点（可点击的链接）
     */
    val isLeaf: Boolean
        get() = this == LINK
}

