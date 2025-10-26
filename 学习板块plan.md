# YANLAB 学习板块功能实现计划

> 版本：v1.3｜编写日期：2025-10-26｜编写人：GPT-5 Codex
> 参考资料：`功能板块设计.md`、`plan.md`、`YANLAB_设计文档.md`
> 
> **v1.3 更新内容**：
> - 明确 Domain/Data/Presentation 分层职责与 UseCase 示例
> - 提前定义路由规划（`StudyDestinations`）
> - Entity 统一命名规范（`Study*Entity`）+ AppDatabase 分组注释
> - 技术猛猛学增加环形/渐变进度条设计
> - 论文我超爱增加移动端/平板响应式布局（Drawer + 分屏）
> - 考公考公增加打卡日历 + WorkManager 通知提醒
> - Hilt Module 合并优化（单一 StudyModule）
> - WebView DisposableEffect 防泄漏最佳实践
> - Phase 执行手册补充详细验收标准

---

## 如何使用本计划
1. **阅读顺序**：先通读本文件，再对照 `plan.md`「阶段五」与 `YANLAB_设计文档.md`「学习板块」章节理解目标界面与交互细节。
2. **执行方式**：按照 0→6 的阶段顺序逐项完成勾选列表，阶段内任务按编号依次执行。每完成一项，请在专案跟踪（如 Jira/自建表格）记录状态。
3. **交付检查**：阶段结束时对照“阶段验收”小节自测，通过后再进入下一阶段。
4. **文档维护**：阶段完成后立即更新 `plan.md`、`YANLAB_设计文档.md`、`执行.md` 对应段落，保持文档同步。

## 0. 执行总览（对齐主计划）

| 顺序 | 阶段 | 目标 | 预计人日 | 关键输出 | 对应 `plan.md` 小节 |
| --- | --- | --- | --- | --- | --- |
| 0 | 准备 | 建好目录、Mock 数据、基础 ViewModel | 0.5 | 目录结构、示例 JSON | 阶段五简介 |
| 1 | 基础设施 | 数据层、Repository、DI 打通 | 1.5 | `StudyRepository`、Hilt Module | 阶段五任务 1 |
| 2 | 论文我超爱 | 导航 + WebView 可用 | 2 | `PaperNavigationList`、`PaperViewModel` | 阶段五任务 1 部分 |
| 3 | 技术猛猛学 | 课程卡片 + 收藏 + Room | 2 | `LearningHubViewModel`、DAO | 阶段五任务 1/2 |
| 4 | 考公考公 | 题库列表 + 数据导入 | 2 | `ExamPrepViewModel`、题库 DAO | 阶段五任务 2 |
| 5 | 整合优化 | 三模块整合到 `StudyScreen` | 1 | 更新 `StudyScreen`、动画 | 阶段五任务 3 |
| 6 | 测试文档 | 测试、文档同步 | 1 | UI/单测、文档记录 | 阶段五验收 |

> 提示：如果团队并行开发，请确保阶段 1 完成后再并行处理阶段 2/3/4，避免数据结构冲突。

## 1. 背景与范围
- **目标**：依据 `功能板块设计.md` 的需求，完成学习板块（Study）三个子模块——「论文我超爱」「技术猛猛学」「考公考公！」的产品设计、技术方案与实现路径，为后续迭代提供落地指南。
- **范畴**：包含 UI/交互细化、状态管理、数据模型、网络/本地存储规划、依赖配置、测试策略与验收标准；不涉及其他主标签页。
- **相关上下游**：
  - 导航：`presentation/navigation` 包中的底部导航与 `StudyScreen`
  - 全局主题与组件：`presentation/common/components`、`ui/theme`
  - 架构基线：Hilt + MVVM + Clean Architecture（数据层、领域层、UI层）

### 1.1 Clean Architecture 分层职责明确

**Domain Layer (`domain/study`)**：
- **Repository 接口**：定义数据访问契约（如 `StudyRepository`），不包含具体实现。
- **UseCase**：封装业务逻辑，单一职责原则。
  - `GetPaperResourcesUseCase` — 获取论文资源列表
  - `ToggleFavoriteCourseUseCase` — 收藏/取消收藏课程
  - `ImportExamBanksUseCase` — 导入题库数据
  - `UpdateLearningProgressUseCase` — 更新学习进度
- **Entity/Model**：纯业务对象，与框架无关（如 `PaperResource`, `LearningItem`, `QuestionBank`）。

**Data Layer (`data/study`)**：
- **Repository 实现**：负责数据读写（Room / JSON / 网络），协调多数据源。
- **DataSource**：细化为：
  - `LocalDataSource` — Room DAO 访问
  - `RemoteDataSource` — Retrofit API 调用（后期）
  - `AssetDataSource` — 解析 assets 中的 JSON
- **Mapper**：Entity ↔ DTO/DB Model 转换（如 `StudyPaperEntityMapper`）。

**Presentation Layer (`presentation/study`)**：
- **ViewModel**：调用 UseCase，暴露 UI 状态（StateFlow/LiveData）。
- **Composables**：纯 UI 渲染，无业务逻辑，仅响应状态变化。

> **原则**：Domain 层无 Android 依赖，Data 层可测试（通过 Fake Repository），Presentation 层关注状态驱动。

## 2. 用户目标 & 关键体验
- **UG1：论文探索** — 方便定位权威论文入口，快速访问学术资源。
- **UG2：技能学习** — 获取课程、练习资源，建立学习计划与进度反馈。
- **UG3：考试刷题** — 提供公务员 / 事业单位题库，支持题目演练与记录。

## 3. 功能拆解

### 3.1 「论文我超爱」模块
- **响应式页面布局**（根据屏幕尺寸自适应）：
  - **移动端（< 600dp）**：折叠式布局
    - 使用 `ModalNavigationDrawer` 抽屉导航
    - 顶部 TopBar 含汉堡菜单按钮，点击弹出导航抽屉
    - 主内容区全屏显示 WebView
  - **平板端（≥ 600dp）**：左右分屏布局
    - 左侧（30%）：固定导航列表，含普通项 + 可折叠分组（CCF 国际/中文目录）
    - 右侧（70%）：WebView 内容区 + 顶部工具条（刷新、打开外部浏览器、返回上级）
  - 顶部 Hero（1/4）展示激励语「爱就多看」（仅首次进入或顶部滚动时显示）
- **核心交互**：
  - 点击目录 → 更新右侧加载的 URL（使用 Compose `AndroidView` + `WebView`）。
  - 下拉项支持展开/收起；选中状态高亮。
  - 支持历史记录 / 返回上一步（内部维护 WebView back stack + 自定义返回按钮）。
- **数据结构**：
  ```kotlin
  data class StudyResource(
      val id: String,
      val title: String,
      val url: String,
      val type: ResourceType,
      val parentId: String? = null
  )
  enum class ResourceType { LINK, GROUP }
  ```
- **状态管理**：`StudyViewModel` 持有 `UiState`：
  - `selectedResourceId`
  - `isGroupExpanded: Map<String, Boolean>`
  - `webViewState`（加载中/成功/失败）
  - 将资源列表初始放在 Repository（可先内置 JSON，本地 Room 预留）。
- **边界情形**：网络不可用 → 显示错误态 + 重试；外部链接加载失败 → Toast 提示。

### 3.2 「技术猛猛学」模块
- **信息架构**：顶部类别 Picker（课程 / 练习 / 试卷）；次级筛选标签（语言、技术方向）。
- **内容区域**：矩形卡片列表，展示名称、难度、进度、标签、收藏按钮。
- **沉浸式进度展示**（提升用户体验）：
  - **环形进度条**：使用 `CircularProgressIndicator` 或自定义 Canvas 绘制渐变环形进度（0-100%）
  - **渐变线性条**：卡片底部添加 `LinearProgressIndicator` 配合 `Brush.horizontalGradient` 渐变色（如粉→黄）
  - **数值叠加**：进度中心显示百分比文本（如「65%」），配合动画过渡
  - **完成徽章**：进度 100% 时显示「✓ 已完成」徽章，增强成就感
- **功能点**：
  - 卡片点击 → 进入详情（暂规划为单独 `LessonDetailScreen`）。
  - 收藏/加入计划 → 写入本地数据库（Room `learning_plan` 表）。
  - 进度展示 → 支持 0-100%，未来对接学习记录。
- **数据来源**：短期静态 Mock（JSON / Fake Repository）；中期切换为后端 API（Retrofit + Ktor/REST），并与 Room 同步缓存。
- **状态管理**：`LearningHubViewModel`
  - `selectedCategory: LearningCategory`
  - `selectedSubFilters: Set<String>`
  - `uiState: UiState<List<LearningItem>>`
- **可扩展性**：预留分页加载、搜索框 Hook、排序功能。

### 3.3 「考公考公！」模块
- **结构**：顶部切换标签（公务员 / 事业单位）；下方题库目录（章节列表 + 难度标签）。
- **主要功能**：
  - 列表项点击 → 打开刷题模式（后续实现 `PracticeSessionScreen`）。
  - 统计条（已刷题数 / 正确率）→ 通过 Room 表 `exam_stats` 持久化。
  - 支持离线加载题库（首次导入 JSON → Room）。
- **激励机制：连续打卡提醒**：
  - **打卡日历**：顶部展示当月日历，连续刷题日期标记为「✓」或高亮色块
  - **连续天数徽章**：显示「已连续 X 天」，配合火焰 🔥 图标
  - **本地通知**：
    - 使用 `WorkManager` 定时检测（每日固定时间，如晚上 20:00）
    - 若当日未刷题，发送 `Notification`：「今天还没打卡哦，坚持就是胜利！」
    - 通知点击后直接跳转到刷题界面（通过 DeepLink）
  - **数据持久化**：新增 Room 表 `study_check_in`（日期、题量、用时）
- **状态管理**：`ExamPrepViewModel`
  - `currentExamType: ExamType`（枚举：CivilService, Institution）
  - `questionBanks: UiState<List<QuestionBank>>`
  - `syncStatus: SyncState`（首次导入 / 增量更新）
- **扩展**：后续接入题目详情、收藏、错题本、计时模式。

## 4. 技术方案

### 4.1 路由规划（提前定义）
```kotlin
// presentation/navigation/StudyDestinations.kt
object StudyDestinations {
    const val Root = "study"               // 学习板块根路由
    const val Paper = "study/paper"        // 论文我超爱
    const val Learning = "study/learning"  // 技术猛猛学
    const val Exam = "study/exam"          // 考公考公
    
    // 子页面路由（占位，后续扩展）
    const val LessonDetail = "study/learning/{lessonId}"
    const val PracticeSession = "study/exam/{bankId}"
    
    fun lessonDetail(lessonId: String) = "study/learning/$lessonId"
    fun practiceSession(bankId: String) = "study/exam/$bankId"
}
```

### 4.2 数据模型命名规范（避免冲突）
- **Entity 统一前缀**：所有 Room Entity 使用 `Study*Entity` 格式，例如：
  - `StudyPaperResourceEntity` — 论文资源
  - `StudyLearningItemEntity` — 课程/练习项
  - `StudyQuestionBankEntity` — 题库
  - `StudyCheckInEntity` — 打卡记录
- **AppDatabase 分组注释**：
```kotlin
@Database(
    entities = [
        // ========== 学习板块 ==========
        StudyPaperResourceEntity::class,
        StudyLearningItemEntity::class,
        StudyQuestionBankEntity::class,
        StudyExamStatsEntity::class,
        StudyCheckInEntity::class,
        // ========== 其他模块 ==========
        // PlanTaskEntity::class,  // 规划板块（待实现）
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() { ... }
```

### 4.3 Hilt 依赖注入优化（减少构建时间）
- **合并为单一 StudyModule**：避免多个小 Module 带来的 KSP 开销。
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object StudyModule {
    
    @Provides
    @Singleton
    fun provideStudyPaperRepository(
        db: AppDatabase,
        assetDataSource: AssetDataSource
    ): StudyPaperRepository = StudyPaperRepositoryImpl(db.paperDao(), assetDataSource)
    
    @Provides
    @Singleton
    fun provideLearningRepository(
        db: AppDatabase
    ): LearningRepository = LearningRepositoryImpl(db.learningDao())
    
    @Provides
    @Singleton
    fun provideExamRepository(
        db: AppDatabase,
        workManager: WorkManager
    ): ExamRepository = ExamRepositoryImpl(db.examDao(), db.checkInDao(), workManager)
}
```

### 4.4 WebView 内存泄漏防护
```kotlin
@Composable
fun PaperWebView(url: String) {
    val context = LocalContext.current
    val webView = remember { WebView(context).apply { /* 配置 */ } }
    
    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.clearCache(true)
            webView.destroy()
        }
    }
    
    AndroidView(factory = { webView })
}
```

### 4.5 其他技术点
- **UI**：Jetpack Compose + Material3 + 自研组件（`YANCard`, `YANTopBar`）。
- **响应式布局**：使用 `WindowSizeClass` 区分移动端/平板布局。
- **依赖**：
  - WebView 集成：`androidx.compose.ui.viewinterop.AndroidView`
  - 折叠列表：`LazyColumn` + `AnimatedVisibility`
  - 本地存储：Room (`libs.androidx.room.*` + KSP)
  - 网络：Retrofit + kotlinx.serialization（后续阶段）
  - 通知：WorkManager + NotificationCompat
- **结构分层**：
  - `data`：Repository + DataSource（local/remote/asset）
  - `domain`：UseCase 层 + Repository 接口
  - `presentation`：ViewModel + UI Composables

## 5. 实现计划（按阶段）

| 阶段 | 时间（理想工期） | 主要任务 | 输出物 |
| --- | --- | --- | --- |
| **Phase 0：准备** | 0.5 天 | 确认需求、梳理路由、创建 plan 文档 | `学习板块plan.md`（当前）、任务列表 |
| **Phase 1：基础设施** | 1.5 天 | 建 `domain`/`data` 包结构；定义数据模型；Mock 数据源；编写测试样例 | `StudyRepository`, `FakeStudyDataSource`, 单元测试 |
| **Phase 2：论文我超爱** | 2 天 | 实现折叠导航 + WebView 面板；集成 ViewModel；处理加载/错误态；适配深色模式 | `paper` 子包、UI 组件、状态管理逻辑 |
| **Phase 3：技术猛猛学** | 2 天 | 类别筛选、内容卡片、收藏/计划功能、Room 表结构；基本单元测试 | `learning` 子包、`LearningHubViewModel`, `LearningItemDao` |
| **Phase 4：考公考公！** | 2 天 | 列表、进度条、题库同步逻辑、Room 集成；Mock 刷题入口 | `exam` 子包、`ExamPrepViewModel`, `ExamRepository` |
| **Phase 5：整合与优化** | 1 天 | 在 `StudyScreen` 整合三模块（Tab / Nested Nav），补充动画、Loading 占位；代码审查 | 更新 `StudyScreen`, `NavigationGraph` |
| **Phase 6：测试与文档** | 1 天 | UI 测试（Compose）、ViewModel 单测、Room Instrumentation；更新设计/执行文档 | 新的测试报告、`执行.md` 更新 |

> 注：实际排期需根据成员投入度调整；若需联网数据，需增加后端联调周期。

### 5.1 迭代节奏与排期甘特

- **建议节奏**：2 周一个迭代，Phase 1~3 占迭代 A，Phase 4~6 占迭代 B。
- **日程示例（可按开发者工作日 10 天/迭代调整）**：

| 日期 | 任务 | 里程碑 |
| --- | --- | --- |
| Day 1 | Phase 1: 数据模型、Repository 草稿 | 需求冻结 |
| Day 2 | Phase 1: Fake 数据、单元测试 | 架构 Review |
| Day 3-4 | Phase 2: UI 雏形、导航列表 | Demo-1（静态页面） |
| Day 5 | Phase 2: WebView 集成、错误态 | M1 -> `论文我超爱` 可交互 |
| Day 6-7 | Phase 3: 课程卡片、筛选、收藏逻辑 | Demo-2 |
| Day 8 | Phase 3: Room 落地、DAO 测试 | 数据持久化验收 |
| Day 9 | Phase 4: 题库模块 UI、同步逻辑 | Demo-3 |
| Day 10 | Phase 5~6: 总体验优化、测试、文档 | M4 全量验收 |

> 若需拆分为多人协作，可并行推进 Phase 2/3/4，但需保证共享组件和数据库 Schema 先达成一致。

### 5.2 任务分解（WBS）

| Task ID | 模块 | 描述 | 交付物 | 负责人 | 预估 | 依赖 |
| --- | --- | --- | --- | --- | --- | --- |
| T0.1 | 通用 | 建立 `data/domain/presentation` 包结构，创建 `StudyViewModel` 空实现 | 目录结构、基础 ViewModel | 待定 | 0.5d | 无 |
| T0.2 | 通用 | 准备初始数据 JSON（论文导航、课程列表、题库条目） | `assets/study/*.json` | 待定 | 0.5d | T0.1 |
| T1.1 | 数据 | 定义实体 `StudyResourceEntity`、`LearningItemEntity`、`QuestionBankEntity` | 数据类、Room Entity | 待定 | 0.5d | T0.1 |
| T1.2 | 数据 | 实现 Repository 接口 & Fake 数据源 | `StudyRepositoryImpl`、测试 | 待定 | 0.75d | T1.1, T0.2 |
| T1.3 | 数据 | 配置 Hilt Module (`StudyDataModule`) 注入仓库 | Hilt `@Module` | 待定 | 0.25d | T1.2 |
| T2.1 | 论文 | 设计左侧导航 UI（`LazyColumn` + 折叠组） | `PaperNavigationList` 组件 | 待定 | 0.75d | T1.x |
| T2.2 | 论文 | 集成 WebView 容器，支持加载、刷新、返回 | `PaperWebView` 组件 | 待定 | 0.75d | T2.1 |
| T2.3 | 论文 | ViewModel 状态管理 & UI 联调 | `PaperViewModel`, Compose 绑定 | 待定 | 0.5d | T2.2 |
| T2.4 | 论文 | 错误态 / 网络状态监控，写入测试 | 单元/UI 测试用例 | 待定 | 0.5d | T2.3 |
| T3.1 | 技能 | 顶部类别 Selector 组件 & 状态 | `LearningCategoryBar` | 待定 | 0.5d | T1.x |
| T3.2 | 技能 | 课程卡片列表、收藏按钮、进度条 | `LearningCard` | 待定 | 0.75d | T3.1 |
| T3.3 | 技能 | Room DAO (`LearningPlanDao`)，收藏写入/查询 | DAO + 测试 | 待定 | 0.75d | T1.1 |
| T3.4 | 技能 | 详情页占位（后续扩展），导航 Hook | `LessonDetailScreen` 草稿 | 待定 | 0.5d | T3.2 |
| T4.1 | 考试 | 顶部 ExamType 切换 Tab | `ExamTypeSwitcher` | 待定 | 0.5d | T1.x |
| T4.2 | 考试 | 题库列表 UI + 进度条展示 | `QuestionBankList` | 待定 | 0.75d | T4.1 |
| T4.3 | 考试 | Room DAO (`QuestionBankDao` + `ExamStatsDao`) | DAO + Instrumentation Test | 待定 | 0.75d | T1.1 |
| T4.4 | 考试 | Mock 刷题入口（导航至占位界面） | `PracticeSessionScreen` 占位 | 待定 | 0.5d | T4.2 |
| T5.1 | 整合 | 在 `StudyScreen` 建立 Tab + 内嵌 NavHost | 更新 `StudyScreen` | 待定 | 0.5d | T2.x,T3.x,T4.x |
| T5.2 | 整合 | 共享状态（主题、网络状态、SnackBar） | 全局状态管理 | 待定 | 0.5d | T5.1 |
| T6.1 | 测试 | Compose UI 测试脚本 | `StudyScreenTest` | 待定 | 0.75d | 上述 UI 完成 |
| T6.2 | 测试 | ViewModel 单测、Room Instrumentation | `StudyViewModelTest` 等 | 待定 | 0.75d | DAO & VM 完成 |
| T6.3 | 文档 | 更新设计、执行文档及 README 列表 | 文档修订 | 待定 | 0.5d | 所有功能完成 |

### 5.3 模块实施步骤（逐项可落地）

**论文我超爱**
1. 创建 `paper` 包，定义 UI 组件骨架（导航区、内容区）。
2. 在 `StudyRepository` 增加 `getPaperResources()`，并编写假数据。
3. `PaperViewModel`：加载资源、维护展开状态、WebView 目标 URL。
4. Compose UI：
   - `PaperNavigationList(resources, onSelect, expandedState)`
   - `PaperContent(webState, onRefresh, onOpenInBrowser)`
5. 接入 `rememberWebViewStateWithHTML` 或自定义 `WebView` 控制引用。
6. 处理返回键：`BackHandler { if (webView.canGoBack()) webView.goBack() else navController.popBackStack() }`。
7. 编写 UI 测试：验证选择项高亮、WebView 载入状态。

**技术猛猛学**
1. 创建 `learning` 包，定义 `LearningCategory`, `LearningItem` 数据类。
2. 实现 Repository → `Flow<List<LearningItem>>`，支持分类筛选参数。
3. `LearningHubViewModel`：
   - 状态包含 `selectedCategory`, `filters`, `favorites`
   - 提供 `toggleFavorite(id)`、`updateProgress(id, value)`
4. UI：使用 `LazyVerticalGrid` 或 `LazyColumn` + `FlowRow` 标签展示。
5. Room：
   - `LearningPlanEntity(id, progress, isFavorite)`
   - DAO 提供 `observeAll()`、`upsert()`
6. 将数据库操作通过 UseCase 封装，确保可测试。
7. 编写单测：ViewModel 在收藏时正确触发 DAO；UI 测试点击收藏状态变化。

**考公考公！**
1. 创建 `exam` 包，定义 `ExamType`, `QuestionBank`, `ExamStats`。
2. 准备题库 JSON（含章节、题量、正确率字段），编写导入 UseCase。
3. `ExamPrepViewModel`：负责导入、切换类型、输出 `QuestionBankUiModel`。
4. UI：
   - 顶部 Tab 使用 `SegementedButton` 或自定义 Chip。
   - 列表项目包含标题、题量、最近更新、进度条。
5. Room：两个表 `question_bank`, `exam_stats`，建立外键保证数据一致。
6. 支持「重新同步」按钮（调用导入 UseCase），并处理进度状态。
7. 为刷题入口保留导航参数（questionBankId）。

### 5.4 交付清单与验收要点
- **代码**：模块化的 UI + ViewModel + Repository + DAO + UseCase；保证 `detekt`/`ktlint` 通过。
- **资源**：JSON Mock 文件、示例截图、Loading/Empty 状态矢量图。
- **脚本**：数据导入脚本（可选 Kotlin Script 或 Gradle Task）。
- **文档**：更新 `学习板块plan.md`、`YANLAB_设计文档.md`、`执行.md`、PR 模板中的检查项。
- **会议**：每个里程碑后进行 15 分钟 Demo/Review，记录反馈。

### 5.5 阶段执行手册（逐步清单）

#### Phase 0 准备（0.5 天）✅ 已完成
- [x] 在 `app/src/main/java/com/yanlab/app/` 下建立 `data/study`, `domain/study`, `presentation/study` 子目录骨架。
- [x] 复制 `assets/` 目录（如不存在则创建），新建 `assets/study/papers.json`, `lessons.json`, `exam_banks.json`，参照"数据样例"。
- [x] 在 `plan.md` 与 `YANLAB_设计文档.md` 中标记学习板块计划正在执行（可用 TODO）。
- [ ] 提交 `git commit -m "chore(study): init study module scaffolding"`，进入 Phase 1。

**Phase 0 完成时间**：2025-10-26
**已创建结构**：
- ✅ `data/study/` → entity, dao, datasource, repository
- ✅ `domain/study/` → repository, usecase, model
- ✅ `presentation/study/` → paper, learning, exam
- ✅ `assets/study/` → papers.json (论文资源), lessons.json (课程), exam_banks.json (题库)

#### Phase 1 基础设施（1.5 天）
- [ ] **创建路由定义**：在 `presentation/navigation/` 新建 `StudyDestinations.kt`，按 4.1 定义所有路由常量。
- [ ] **定义 Domain 层**：
  - 在 `domain/study` 定义 Repository 接口：`StudyPaperRepository`, `LearningRepository`, `ExamRepository`。
  - 创建 UseCase：`GetPaperResourcesUseCase`, `ToggleFavoriteCourseUseCase`, `ImportExamBanksUseCase`, `UpdateLearningProgressUseCase`。
- [ ] **定义 Data 层 Entity**（严格遵守命名规范）：
  - `StudyPaperResourceEntity`（论文资源）
  - `StudyLearningItemEntity`（课程/练习）
  - `StudyQuestionBankEntity`（题库）
  - `StudyExamStatsEntity`（考试统计）
  - `StudyCheckInEntity`（打卡记录）
- [ ] **创建 DAO 接口**：`StudyPaperDao`, `StudyLearningDao`, `StudyExamDao`, `StudyCheckInDao`。
- [ ] **更新 AppDatabase**：添加上述 Entity 并增加分组注释（参考 4.2）。
- [ ] **实现 Fake 数据源**：`AssetDataSource`（解析 `assets/study/*.json`）。
- [ ] **实现 Repository**：在 `data/study/repository` 编写各仓库实现类。
- [ ] **配置 Hilt Module**：创建单一 `StudyModule`（按 4.3 合并所有仓库提供函数）。
- [ ] **编写单测**：使用 `FakeAssetManager` 验证 JSON 解析和 Repository 数据流。
- [ ] 运行 `./gradlew testDebugUnitTest` 确认通过。
- [ ] **验收标准**：ViewModel 可通过仓库获取 Mock 数据（控制台打印或 Logcat 验证）。

#### Phase 2 论文我超爱（2 天）
- [ ] 新建 `presentation/study/paper/` 包。
- [ ] 实现 `PaperUiState`、`PaperViewModel`（调用 `GetPaperResourcesUseCase`）。
- [ ] **创建响应式布局**：
  - 使用 `WindowSizeClass` 检测屏幕尺寸。
  - 移动端（< 600dp）：`ModalNavigationDrawer` + TopBar 汉堡菜单。
  - 平板端（≥ 600dp）：Row 左右分屏（3:7 比例）。
- [ ] **实现 WebView 容器**（严格防泄漏）：
  - 参照 4.4，使用 `DisposableEffect` 在 `onDispose` 中调用 `webView.destroy()`。
  - 配置 WebView：启用 JavaScript、设置 UserAgent、禁用缓存模式。
  - 顶部工具栏：刷新、在外部浏览器打开、关闭按钮。
- [ ] 集成 `BackHandler` 处理 WebView 返回栈（`canGoBack()` 时调用 `goBack()`）。
- [ ] 在 `StudyScreen` 中通过 Tab 或 Section 调用 `PaperScreen`。
- [ ] 编写 UI 测试：验证导航点击、选中状态、WebView 加载状态显示。
- [ ] **验收标准**：
  - 移动端可通过抽屉切换链接，平板端左右分屏正常。
  - 点击目录链接加载对应网页，离线时显示错误提示。
  - 退出页面后 WebView 已销毁（通过 Android Profiler 验证无内存泄漏）。

#### Phase 3 技术猛猛学（2 天）
- [ ] 新建 `presentation/study/learning/` 包与 `LearningUiState`, `LearningHubViewModel`（调用 `ToggleFavoriteCourseUseCase`）。
- [ ] 设计 `LearningCategory` 枚举、`LearningItem` 数据类（domain 层）。
- [ ] 创建 Room Entity/DAO：`StudyLearningItemEntity`, `StudyLearningDao`；更新 `AppDatabase`。
- [ ] 在 `StudyModule` 中增加 `LearningRepository` 提供函数。
- [ ] **建立 Compose 组件**：
  - `LearningCategoryBar` — 顶部类别筛选
  - `LearningCardGrid` — 网格/列表容器
  - `LearningCard` — 单卡片，包含：
    - **环形进度条**：使用 `CircularProgressIndicator` 或自定义 Canvas 绘制渐变环（如粉→黄渐变）。
    - **渐变线性条**：卡片底部 `LinearProgressIndicator` 配合 `Brush.horizontalGradient`。
    - **进度数值**：中心叠加百分比文本（如「65%」），使用 `animateFloatAsState` 过渡。
    - **完成徽章**：进度 100% 时显示「✓ 已完成」徽章（绿色圆角背景）。
    - **收藏按钮**：点击后触发 ViewModel 收藏逻辑。
- [ ] 为收藏操作接入 `SnackbarHost` 提示；更新 ViewModel 状态并写入 Room。
- [ ] 添加单测：验证收藏逻辑更新数据库，ViewModel 状态同步，进度动画正确触发。
- [ ] **验收标准**：
  - 筛选不同类别时列表刷新。
  - 收藏状态持久化（重启应用后仍存在）。
  - 进度条动画流畅，100% 时显示徽章。

#### Phase 4 考公考公！（2 天）
- [ ] 新建 `presentation/study/exam/` 包与 `ExamPrepViewModel`（调用 `ImportExamBanksUseCase`）。
- [ ] **定义数据结构**：
  - Room Entity：`StudyQuestionBankEntity`, `StudyExamStatsEntity`, `StudyCheckInEntity`。
  - DAO：`StudyExamDao`, `StudyCheckInDao`。
  - Domain 模型：`ExamType`, `QuestionBank`, `CheckInRecord`。
- [ ] 实现 `ImportExamBanksUseCase`：首次启动读取 `assets/study/exam_banks.json` 导入 Room。
- [ ] **构建 UI 组件**：
  - `ExamTypeSwitcher` — 顶部切换公务员/事业单位
  - `CheckInCalendar` — 日历组件，连续打卡日期高亮显示
  - `CheckInStreakBadge` — 连续天数徽章（「🔥 已连续 X 天」）
  - `QuestionBankList` — 题库列表（含进度条、题量、最近更新）
- [ ] **配置 WorkManager 打卡提醒**：
  - 创建 `CheckInReminderWorker`：检测当日是否刷题，未打卡则发送通知。
  - 在 `ExamRepository` 中调度每日任务（设置为晚上 20:00 触发）。
  - 通知点击通过 DeepLink 跳转到刷题界面（在 `AndroidManifest.xml` 配置 `<intent-filter>`）。
- [ ] 预留 `PracticeSessionScreen` 占位并在导航中注册（可用占位文本）。
- [ ] 写测试：确认 DAO 导入成功、ViewModel 切换类型时发出正确列表、WorkManager 调度正确。
- [ ] **验收标准**：
  - 题库列表按类型显示，统计数据正确。
  - 日历正确显示打卡记录，连续天数计算准确。
  - 未打卡时收到通知，点击通知跳转到刷题界面。

#### Phase 5 整合与优化（1 天）
- [ ] 更新 `StudyScreen`：整合三大模块，推荐使用 `ScrollableTabRow` 或 `NavigationRail`（平板）。
- [ ] 创建内部 `StudyNavGraph`（可选），确保各模块拥有独立路由以便扩展。
- [ ] 应用 Material 3 动画（如 `AnimatedContent`）提升切换体验。
- [ ] 接入全局 `SnackbarHost`，统一展示错误/成功提示。
- [ ] 执行性能检查：`./gradlew :app:lintDebug`，关注 Compose 性能警告。
- [ ] 验收：从主导航进入学习板块后，可在三个模块间无缝切换；返回行为符合预期。

#### Phase 6 测试与文档（1 天）
- [ ] 编写 Compose UI 测试：
  - `PaperScreenTest`：模拟点击并验证网页加载状态标签。
  - `LearningScreenTest`：收藏按钮切换。
  - `ExamScreenTest`：题库切换。
- [ ] 为 ViewModel 和 UseCase 编写单测（使用 Turbine + MockK）。
- [ ] 执行仪器测试（若引入 Room）：`./gradlew connectedDebugAndroidTest`。
- [ ] 更新文档：
  - `plan.md` → 标记阶段五完成。
  - `YANLAB_设计文档.md` → 补充最终界面截图与状态图。
  - `执行.md` → 新增操作指南 & 调试步骤。
- [ ] 准备 Demo：录制 1-2 分钟屏幕录像，展示三模块流程。
- [ ] 验收：全部测试通过，文档更新完毕，提交最终 PR。

## 6. 里程碑验收标准
- `M1`（Phase 2 完成）：能够在学习板块中浏览各论文链接并正常返回；Loading/Error 交互完整。
- `M2`（Phase 3 完成）：课程列表能按类别切换、收藏写入数据库、页面状态保存成功。
- `M3`（Phase 4 完成）：公务员/事业单位题库可切换，题库数据本地可持久化，统计信息展示正确。
- `M4`（Phase 6 完成）：全部单元/UI 测试通过；文档同步；主要用例通过手动验收。

## 7. 数据与同步策略
- **短期（无后端）**：
  - 将初始数据写入 `assets/*.json`，首次启动由 Repository 导入 Room。
  - 支持「清空/重置数据」用于测试。
- **中期（对接 API）**：
  - Retrofit + kotlinx.serialization + Hilt 提供 `StudyApiService`。
  - 使用 `NetworkBoundResource` 模式：优先 Room 缓存，后台刷新。
- **状态同步**：ViewModel 使用 `StateFlow`/`MutableStateFlow` 暴露 UI 状态，Compose `collectAsStateWithLifecycle()` 订阅。
- **数据样例（建议格式）**：
  ```json
  {
    "papers": [
      { "id": "scholar", "title": "Google Scholar", "url": "https://scholar.google.com", "type": "LINK" },
      { "id": "ccf_international", "title": "CCF推荐国际学术刊物目录", "type": "GROUP", "children": [
        { "id": "ccf_arch", "title": "计算机体系结构/并行与分布计算/存储系统", "url": "https://www.ccf.org.cn/Academic_Evaluation/ARCH_DCP_SS/", "type": "LINK" }
      ] }
    ],
    "lessons": [
      { "id": "kotlin-101", "title": "Kotlin 基础", "category": "课程", "tags": ["语言", "安卓"], "difficulty": "入门", "progress": 0 }
    ],
    "examBanks": [
      { "id": "civil-2024", "title": "2024 国考行测", "type": "CivilService", "totalQuestions": 120, "correctRate": 0.0 }
    ]
  }
  ```
  > 实际存储可拆分为多个 JSON 文件，导入时需做字段校验与版本号管理。

## 8. 测试计划
- **单元测试**：
  - Repository Mock 数据返回正确；UseCase 逻辑覆盖。
  - ViewModel 状态变更测试（切换资源、收藏课程、同步题库）
- **UI 测试（Compose UI Test）**：
  - 分组折叠/展开交互；WebView 按钮（利用测试标签）。
  - 列表筛选、收藏状态变更。
- **集成测试**：
  - Room 数据导入/查询；Hilt Test Application 配置。
- **验收手册**：
  - 更新 `执行.md` 中的「学习板块」操作手册。

## 9. 风险与应对
- **WebView 兼容性**：需要动态权限/网络检测；准备空数据占位。
- **Room + KSP 构建时间**：多模块 KSP 可能导致编译变慢 → 合理拆分实体、开启增量 KSP。
- **数据源缺失**：后端接口未就绪时，需维护 Mock 数据的一致性；建议编写数据生成脚本。
- **导航复杂度**：三模块内部的子页面需谨慎规划路由，防止返回栈混乱；考虑使用嵌套路由 + `rememberSaveable`。

## 10. 文档与后续工作
- **立即需要更新的文档**（待实现后执行）：
  - `YANLAB_设计文档.md` → 补充学习板块详细功能与状态图。
  - `执行.md` → 添加学习板块的操作步骤与调试技巧。
  - `plan.md` → 标注学习板块计划已拆分至本文件，并引用完成时间。
- **后续拓展建议**：
  - 支持用户登录后同步学习进度至云端。
  - 与 AI 助手联动，实现论文推荐 / 技术问答。
  - 引入通知提醒（课程开课、题库更新）。

---

> 若后续需求变化，请在执行前更新本计划版本，并同步至主设计文档。



