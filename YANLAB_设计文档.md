# YANLAB APP 详细设计文档

## 📑 文档目录

1. [项目概述](#-项目概述) - 项目基本信息和当前开发进度
2. [UI/UX 设计规范](#-uiux-设计规范) - 视觉风格、设计原则、组件规范
3. [技术架构设计](#-技术架构设计) - 架构模式、技术栈、依赖管理
4. [性能优化设计](#-性能优化设计) - UI优化、内存管理、网络优化
5. [移动网络优化设计](#-移动网络优化设计) - TCP优化、网络适配
6. [数据库设计](#-数据库设计) - 数据模型、加密安全、同步备份
7. [安全防护设计](#-安全防护设计) - 代码保护、数据加密、权限管理
8. [第三方库安全评估](#-第三方库安全评估) - 库选择原则、依赖管理
9. [功能板块详细设计](#-功能板块详细设计) - 学习、规划、娱乐、AI各模块设计
10. [特色功能亮点](#-特色功能亮点) - 创新功能和差异化特性
11. [快速开始指南](#-快速开始指南) - 环境配置、项目构建
12. [下一步开发计划](#-下一步开发计划) - 分阶段开发路线图

---

## 📋 项目概述

**项目名称**: YANLAB  
**包名**: com.yanlab.app  
**目标用户**: 本科生和研究生  
**核心理念**: 学习与娱乐平衡，智能化时间管理，可爱友好的学习伙伴
**当前状态**: 项目初始化完成，基础架构已搭建，核心功能待开发

> **📌 文档调整说明**: 本设计文档已根据实际项目结构进行更新，所有代码示例、包名、目录结构均与实际项目保持一致。文档中标注了 `[已实现]`、`[待实现]`、`[已配置]`、`[待添加]` 等状态标记，方便开发团队了解当前进度。

### 项目信息
- **应用ID**: com.yanlab.app
- **最低SDK**: 24 (Android 7.0)
- **目标SDK**: 36 (Android 14)
- **版本号**: 1.0 (versionCode: 1)
- **构建工具**: Gradle 8.13.0
- **Kotlin版本**: 2.0.21
- **Java版本**: 11

### 📊 当前开发进度总览

#### ✅ 已完成
1. **项目初始化**
   - Gradle配置和依赖管理（libs.versions.toml）
   - 项目结构搭建（Clean Architecture目录结构）
   - 基础主题系统（Color.kt, Theme.kt, Type.kt）
   - MainActivity基础实现（Jetpack Compose）
   - AndroidManifest配置

2. **已集成技术栈**
   - Jetpack Compose (UI框架)
   - Material Design 3 (UI组件库)
   - Lifecycle Runtime KTX (生命周期管理)
   - Activity Compose (Activity集成)

#### 🔄 进行中
- 无（项目处于初始化完成状态）
 
#### ⏳ 待开发模块

**1. 核心架构层**
- [ ] Hilt依赖注入配置
- [ ] Navigation Component导航系统
- [ ] Room数据库层
- [ ] Retrofit网络层
- [ ] Repository数据仓库
- [ ] UseCase业务用例

**2. UI主题系统**
- [ ] 将默认Purple主题调整为可爱风粉色主题
- [ ] 实现多主题切换（粉/黄/蓝）
- [ ] 深色模式适配
- [ ] 动态颜色支持

**3. 功能模块**
- [ ] 学习板块 (presentation/study/)
- [ ] 规划板块 (presentation/plan/)
- [ ] 娱乐板块 (presentation/fun/)
- [ ] AI智能助理 (presentation/ai/)
- [ ] 主界面导航 (presentation/main/)
- [ ] 设置页面

**4. 数据模型**
- [ ] 用户实体和数据模型
- [ ] 课程实体和数据模型
- [ ] 任务实体和数据模型
- [ ] AI对话实体和数据模型

**5. 工具类**
- [ ] 网络状态监听
- [ ] 日志工具
- [ ] 加密工具
- [ ] 时间工具
- [ ] 权限工具

**6. 安全功能**
- [ ] ProGuard/R8代码混淆配置
- [ ] 数据加密实现
- [ ] 证书固定
- [ ] 安全审计

**7. 性能优化**
- [ ] 图片加载优化（Coil集成）
- [ ] 内存泄漏检测（LeakCanary）
- [ ] 网络性能优化
- [ ] UI性能优化

---

## 🎨 UI/UX 设计规范

### 1. 视觉风格定位
- **设计风格**: 可爱风、流动性强、圆润柔和
- **色彩方案（设计规范）**:
  - 主色调：粉色 `#FFB6C1` (浅粉) / `#FF69B4` (深粉)
  - 辅助色：黄色 `#FFD700` (金黄) / `#FFF8DC` (淡黄)
  - 点缀色：蓝色 `#87CEEB` (天蓝) / `#B0E0E6` (粉蓝)
  - 背景色：`#FFF9F5` (温暖白)
  - 文字色：`#4A4A4A` (柔和灰)

- **当前实现的颜色配置** (`ui/theme/Color.kt`):
  ```kotlin
  // 当前使用Material Design 3默认配色（待调整为设计规范配色）
  - Purple80 = #D0BCFF  // 主色调（暗色模式）
  - PurpleGrey80 = #CCC2DC
  - Pink80 = #EFB8C8
  - Purple40 = #6650a4  // 主色调（亮色模式）
  - PurpleGrey40 = #625b71
  - Pink40 = #7D5260
  
  // ⏳ 待实现：调整为可爱风粉色主题
  ```

### 2. 设计原则
- **弱化边界**: 使用渐变、阴影、模糊效果替代硬边框
- **流动感**: 采用卡片流、波浪形过渡、动态动画
- **圆润设计**: 所有组件使用大圆角（16-24dp）
- **呼吸感**: 适当留白，避免拥挤
- **微交互**: 点击、滑动都有可爱的反馈动画

### 3. UI组件规范
```
- 按钮: 圆角24dp，带微阴影，渐变背景
- 卡片: 圆角20dp，柔和阴影，玻璃态效果
- 图标: 圆润线条，可爱风格（类似iOS SF Symbols）
- 字体: 使用圆体或柔和字体
- 间距: 基础单位8dp，保持一致的韵律
```

---

## 🏗️ 技术架构设计

### 1. 架构模式
```
MVVM (Model-View-ViewModel) + Clean Architecture

📦 实际项目结构（当前状态）
app/src/main/java/com/yanlab/app/
├── data/              # 数据层 [已创建，待实现]
│   ├── local/        # 本地数据库（Room）
│   ├── remote/       # 网络请求（Retrofit）
│   ├── repository/   # 数据仓库实现
│   └── model/        # 数据模型（DTO）
├── domain/           # 业务逻辑层 [已创建，待实现]
│   ├── usecase/      # 业务用例
│   └── entity/       # 领域实体
├── presentation/     # 表现层 [已创建，待实现]
│   ├── study/        # 学习板块 UI
│   ├── plan/         # 规划板块 UI
│   ├── fun/          # 娱乐板块 UI
│   ├── ai/           # 智能助理 UI
│   ├── main/         # 主界面导航
│   └── common/       # 通用 Composable 组件
├── ui/               # UI主题配置 [已实现基础]
│   └── theme/
│       ├── Color.kt     # 颜色定义
│       ├── Theme.kt     # 主题配置
│       └── Type.kt      # 字体排版
├── utils/            # 工具类 [已创建，待实现]
└── MainActivity.kt   # 主 Activity [已实现基础]

状态说明：
✅ 已实现：项目结构、基础主题、MainActivity
🔄 进行中：无
⏳ 待实现：所有业务功能模块
```

### 2. 核心技术栈

#### 2.1 技术选型原则
- **性能优先**: 选择经过验证的高性能框架，避免卡顿和内存泄露
- **安全可靠**: 优先使用官方推荐的安全组件
- **轻量级**: 最小化第三方依赖，减少安全风险
- **可维护**: 选择文档完善、社区活跃的技术栈

#### 2.2 核心技术栈（当前已配置）

##### ✅ 已集成的核心库
```kotlin
// UI框架 - 现代化声明式UI [已配置]
implementation(libs.androidx.compose.ui)                    // Compose UI核心
implementation(libs.androidx.compose.ui.graphics)           // 图形支持
implementation(libs.androidx.compose.ui.tooling.preview)    // 预览工具
implementation(libs.androidx.compose.material3)             // Material Design 3
implementation(platform(libs.androidx.compose.bom))         // BOM版本管理 2024.09.00

// 架构组件 - 官方推荐 [已配置]
implementation(libs.androidx.core.ktx)                      // v1.17.0
implementation(libs.androidx.lifecycle.runtime.ktx)         // v2.6.1
implementation(libs.androidx.activity.compose)              // v1.8.0

// 开发工具 [已配置]
debugImplementation(libs.androidx.compose.ui.tooling)
debugImplementation(libs.androidx.compose.ui.test.manifest)

// 测试框架 [已配置]
testImplementation(libs.junit)                              // v4.13.2
androidTestImplementation(libs.androidx.junit)              // v1.3.0
androidTestImplementation(libs.androidx.espresso.core)      // v3.7.0
androidTestImplementation(libs.androidx.compose.ui.test.junit4)
```

##### ⏳ 待集成的核心库
```kotlin
// 数据存储 - 高性能本地存储 [待添加]
- Room Database (SQLite封装，支持加密)
- DataStore (替代SharedPreferences，类型安全)
- EncryptedSharedPreferences (敏感数据加密存储)

// 网络请求 - 高性能网络库 [待添加]
- Retrofit + OkHttp (HTTP客户端，支持连接池)
- Kotlin Coroutines (协程，避免主线程阻塞)
- Flow (响应式数据流)
- OkHttp Interceptor (网络监控和优化)

// 依赖注入 [待添加]
- Hilt (依赖注入，编译时检查)

// 导航 [待添加]
- Navigation Component (类型安全的导航)

// 图片加载 [待添加]
- Coil (高效图片加载，支持内存缓存和磁盘缓存)

// 智能功能 - 轻量级AI集成 [待添加]
- WorkManager (后台任务，系统优化调度)
- TTS (Text-to-Speech 语音提示)
- ML Kit (本地AI，隐私保护)
- OpenAI API / Gemini API (云端AI，支持降级)

// 多媒体 - 高性能媒体处理 [待添加]
- ExoPlayer (视频播放，支持硬件加速)
- MediaPlayer (音频播放)

// 安全组件 - 数据保护 [已启用部分]
- Android Keystore (密钥管理)
- ProGuard/R8 (代码混淆，当前未启用)
- Certificate Pinning (证书固定)

// 其他工具 - 最小化依赖 [待添加]
- Timber (日志，生产环境可关闭)
- Kotlinx.serialization (JSON解析，性能优于Gson)
- Paging3 (分页加载，内存优化)
```

#### 2.3 性能优化技术栈
```kotlin
// 内存管理
- LeakCanary (内存泄露检测，仅Debug版本)
- Memory Profiler (内存分析工具)
- Object Pool (对象池，减少GC压力)

// UI性能优化
- Compose性能优化 (避免重组，使用remember)
- ViewStub (延迟加载，减少初始布局时间)
- RecyclerView优化 (ViewHolder复用，预加载)

// 网络性能优化
- OkHttp连接池 (复用连接，减少握手)
- Gzip压缩 (减少传输数据量)
- 图片压缩 (WebP格式，自适应清晰度)
- CDN加速 (静态资源分发)

// 存储优化
- Room索引优化 (查询性能)
- 数据分页 (避免一次性加载大量数据)
- 缓存策略 (LRU缓存，自动清理)
```

### 2.1 架构依赖方向图
```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                       │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐│
│  │  Study  │ │  Plan   │ │   Fun   │ │   AI    │ │Settings ││
│  │ViewModel│ │ViewModel│ │ViewModel│ │ViewModel│ │ViewModel││
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘│
└─────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────┐
│                     Domain Layer                            │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐│
│  │StudyUse │ │PlanUse  │ │ FunUse  │ │ AIUse   │ │UserUse  ││
│  │Cases    │ │Cases    │ │Cases    │ │Cases    │ │Cases    ││
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘│
└─────────────────────────────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────┐
│                      Data Layer                             │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐│
│  │Course   │ │Task     │ │Fun      │ │AI       │ │User     ││
│  │Repo     │ │Repo     │ │Repo     │ │Repo     │ │Repo     ││
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘│
│  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐│
│  │Local    │ │Remote   │ │Cache    │ │AI       │ │Shared   ││
│  │Data     │ │API      │ │Manager  │ │Service  │ │Prefs    ││
│  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘│
└─────────────────────────────────────────────────────────────┘

关键交互点：
1. AI ↔ Fun: 娱乐时长监控 → AI提醒触发
2. Plan ↔ AI: 任务截止提醒 → AI主动提醒
3. Study ↔ AI: 学习问题 → AI答疑
4. 所有模块 ↔ User: 用户偏好设置影响各模块行为
```

### 2.2 AI模块独立化架构
```
ai/
├── service/                    # AI服务抽象层
│   ├── AIConversationService   # 对话服务接口
│   ├── ReminderEngine         # 提醒引擎
│   ├── TTSManager            # 语音合成管理
│   └── impl/                 # 具体实现
│       ├── OpenAIProvider    # OpenAI实现
│       ├── GeminiProvider    # Gemini实现
│       └── LocalAIProvider   # 本地AI实现
├── model/                     # AI数据模型
│   ├── AIResponse            # AI响应
│   ├── ReminderType          # 提醒类型
│   ├── ConversationMessage   # 对话消息
│   └── AssistantState        # 助理状态
├── ui/                       # AI界面组件
│   ├── SmartAssistant        # 智能助理
│   ├── ChatWindow           # 对话窗口
│   └── ReminderDialog       # 提醒弹窗
└── data/                     # AI数据层
    ├── AIDao                # AI数据访问
    ├── LocalHistory         # 本地历史
    └── AIPreferences        # AI偏好设置
```

---

## ⚡ 性能优化设计

### 1. UI流畅度优化

#### 1.1 避免过度绘制
```kotlin
// Compose性能优化最佳实践
@Composable
fun OptimizedCard(
    content: @Composable () -> Unit
) {
    // 使用remember避免不必要的重组
    val backgroundColor by remember { mutableStateOf(Color.White) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)) // 使用clip而非background
            .drawBehind { // 避免多层背景
                drawRoundRect(
                    color = backgroundColor,
                    cornerRadius = CornerRadius(16.dp.toPx())
                )
            }
    ) {
        content()
    }
}

// 避免在Compose中使用View
@Composable
fun AvoidViewInCompose() {
    // ❌ 错误：在Compose中使用WebView
    // AndroidView(factory = { WebView(it) })
    
    // ✅ 正确：使用Compose原生组件
    Text(
        text = "使用Compose原生组件",
        style = MaterialTheme.typography.bodyLarge
    )
}
```

#### 1.2 Layout层级优化
```kotlin
// 减少布局层级，使用ConstraintLayout
@Composable
fun OptimizedLayout() {
    ConstraintLayout(
        modifier = Modifier.fillMaxSize()
    ) {
        val (title, content, button) = createRefs()
        
        Text(
            text = "标题",
            modifier = Modifier.constrainAs(title) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            }
        )
        
        LazyColumn(
            modifier = Modifier.constrainAs(content) {
                top.linkTo(title.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        ) {
            items(100) { index ->
                ListItem(index = index)
            }
        }
        
        Button(
            onClick = { },
            modifier = Modifier.constrainAs(button) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        ) {
            Text("按钮")
        }
    }
}
```

#### 1.3 主线程优化
```kotlin
// 主线程不做IO操作
class DataRepository @Inject constructor(
    private val apiService: ApiService,
    private val localDatabase: LocalDatabase
) {
    // ✅ 正确：使用协程在后台线程
    suspend fun fetchUserData(): UserData = withContext(Dispatchers.IO) {
        try {
            val remoteData = apiService.getUserData()
            localDatabase.saveUserData(remoteData)
            remoteData
        } catch (e: Exception) {
            localDatabase.getUserData() // 降级到本地数据
        }
    }
    
    // ✅ 正确：网络请求在IO线程
    suspend fun uploadFile(file: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.uploadFile(file)
            Result.success(response.url)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// 避免主线程计算
@Composable
fun HeavyCalculation() {
    val result by remember {
        derivedStateOf {
            // 复杂计算在后台线程
            withContext(Dispatchers.Default) {
                performHeavyCalculation()
            }
        }
    }
    
    Text(text = "计算结果: $result")
}
```

### 2. 内存管理优化

#### 2.1 图片加载优化
```kotlin
// 使用Coil进行高效图片加载
@Composable
fun OptimizedImage(
    imageUrl: String,
    contentDescription: String
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .memoryCacheKey(imageUrl)
            .diskCacheKey(imageUrl)
            .build(),
        contentDescription = contentDescription,
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        contentScale = ContentScale.Crop,
        // 内存优化配置
        onState = { state ->
            when (state) {
                is AsyncImagePainter.State.Loading -> {
                    // 显示加载占位符
                }
                is AsyncImagePainter.State.Error -> {
                    // 显示错误占位符
                }
                else -> {}
            }
        }
    )
}
```

#### 2.2 对象池模式
```kotlin
// 使用对象池减少GC压力
class ObjectPool<T>(
    private val factory: () -> T,
    private val reset: (T) -> Unit = {},
    private val maxSize: Int = 10
) {
    private val pool = mutableListOf<T>()
    
    fun acquire(): T {
        return if (pool.isNotEmpty()) {
            pool.removeAt(pool.size - 1)
        } else {
            factory()
        }
    }
    
    fun release(obj: T) {
        if (pool.size < maxSize) {
            reset(obj)
            pool.add(obj)
        }
    }
}

// 使用示例
class VideoPlayerManager {
    private val playerPool = ObjectPool(
        factory = { ExoPlayer.Builder(context).build() },
        reset = { player -> player.stop() },
        maxSize = 3
    )
    
    fun getPlayer(): ExoPlayer = playerPool.acquire()
    fun releasePlayer(player: ExoPlayer) = playerPool.release(player)
}
```

### 3. 网络性能优化

#### 3.1 连接池配置
```kotlin
// OkHttp连接池优化
class NetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectionPool(
                ConnectionPool(
                    maxIdleConnections = 5, // 最大空闲连接数
                    keepAliveDuration = 5, TimeUnit.MINUTES // 连接保持时间
                )
            )
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}
```

#### 3.2 数据压缩
```kotlin
// 网络数据压缩
class CompressionInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        
        return response.newBuilder()
            .header("Content-Encoding", "gzip")
            .body(response.body?.let { body ->
                GzipSource(body.source()).buffer()
            })
            .build()
    }
}
```

---

## 🌐 移动网络优化设计

### 1. TCP标准下的无线网络优化

#### 1.1 超时重传机制
```kotlin
// 自定义超时重传策略
class MobileNetworkRetryPolicy {
    companion object {
        private const val INITIAL_TIMEOUT = 1000L // 1秒
        private const val MAX_TIMEOUT = 30000L // 30秒
        private const val BACKOFF_MULTIPLIER = 2.0
        private const val MAX_RETRIES = 3
    }
    
    fun calculateTimeout(attempt: Int): Long {
        val timeout = INITIAL_TIMEOUT * Math.pow(BACKOFF_MULTIPLIER, attempt.toDouble()).toLong()
        return minOf(timeout, MAX_TIMEOUT)
    }
    
    fun shouldRetry(attempt: Int, error: Throwable): Boolean {
        return attempt < MAX_RETRIES && isRetryableError(error)
    }
    
    private fun isRetryableError(error: Throwable): Boolean {
        return when (error) {
            is SocketTimeoutException -> true
            is ConnectException -> true
            is UnknownHostException -> true
            is SSLException -> false // SSL错误不重试
            else -> false
        }
    }
}

// 网络请求重试实现
class RetryInterceptor : Interceptor {
    private val retryPolicy = MobileNetworkRetryPolicy()
    
    override fun intercept(chain: Interceptor.Chain): Response {
        var attempt = 0
        var lastException: Exception? = null
        
        while (attempt <= MobileNetworkRetryPolicy.MAX_RETRIES) {
            try {
                val request = chain.request()
                val timeout = retryPolicy.calculateTimeout(attempt)
                
                val response = chain.proceed(
                    request.newBuilder()
                        .tag(Timeout::class.java, Timeout.of(timeout, TimeUnit.MILLISECONDS))
                        .build()
                )
                
                return response
            } catch (e: Exception) {
                lastException = e
                if (!retryPolicy.shouldRetry(attempt, e)) {
                    break
                }
                
                attempt++
                val delay = retryPolicy.calculateTimeout(attempt - 1)
                Thread.sleep(delay)
            }
        }
        
        throw lastException ?: Exception("Network request failed")
    }
}
```

#### 1.2 校验和机制
```kotlin
// 数据完整性校验
class DataIntegrityChecker {
    fun calculateChecksum(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(data)
        return hash.joinToString("") { "%02x".format(it) }
    }
    
    fun verifyChecksum(data: ByteArray, expectedChecksum: String): Boolean {
        val actualChecksum = calculateChecksum(data)
        return actualChecksum == expectedChecksum
    }
}

// 网络请求数据校验
class ChecksumInterceptor : Interceptor {
    private val integrityChecker = DataIntegrityChecker()
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        
        // 验证响应数据完整性
        response.body?.let { body ->
            val responseData = body.bytes()
            val checksum = response.headers["X-Checksum"]
            
            if (checksum != null && !integrityChecker.verifyChecksum(responseData, checksum)) {
                throw IOException("Data integrity check failed")
            }
        }
        
        return response
    }
}
```

### 2. TCP流量控制和拥塞控制

#### 2.1 滑动窗口协议实现
```kotlin
// 滑动窗口流量控制
class SlidingWindowController {
    private val windowSize = 10 // 窗口大小
    private val pendingRequests = mutableMapOf<Int, RequestInfo>()
    private var nextSequenceNumber = 0
    private var lastAcknowledgedNumber = -1
    
    data class RequestInfo(
        val request: Request,
        val timestamp: Long,
        val retryCount: Int = 0
    )
    
    fun canSendRequest(): Boolean {
        return pendingRequests.size < windowSize
    }
    
    fun sendRequest(request: Request): Int {
        if (!canSendRequest()) {
            throw IllegalStateException("Sliding window is full")
        }
        
        val sequenceNumber = nextSequenceNumber++
        pendingRequests[sequenceNumber] = RequestInfo(
            request = request,
            timestamp = System.currentTimeMillis()
        )
        
        return sequenceNumber
    }
    
    fun acknowledgeRequest(sequenceNumber: Int) {
        pendingRequests.remove(sequenceNumber)
        lastAcknowledgedNumber = sequenceNumber
        
        // 清理过期的请求
        cleanupExpiredRequests()
    }
    
    private fun cleanupExpiredRequests() {
        val currentTime = System.currentTimeMillis()
        val expiredRequests = pendingRequests.filter { (_, info) ->
            currentTime - info.timestamp > 30000 // 30秒超时
        }
        
        expiredRequests.forEach { (seqNum, _) ->
            pendingRequests.remove(seqNum)
        }
    }
}
```

#### 2.2 快重传机制
```kotlin
// 快重传算法实现
class FastRetransmitController {
    private val duplicateAcks = mutableMapOf<Int, Int>()
    private val threshold = 3 // 重复ACK阈值
    
    fun handleAck(sequenceNumber: Int) {
        // 检查是否有重复ACK
        val currentCount = duplicateAcks.getOrDefault(sequenceNumber, 0) + 1
        duplicateAcks[sequenceNumber] = currentCount
        
        if (currentCount >= threshold) {
            // 触发快重传
            fastRetransmit(sequenceNumber)
            duplicateAcks[sequenceNumber] = 0
        }
    }
    
    private fun fastRetransmit(sequenceNumber: Int) {
        // 立即重传丢失的数据包
        retransmitPacket(sequenceNumber)
    }
    
    private fun retransmitPacket(sequenceNumber: Int) {
        // 实现数据包重传逻辑
        println("Fast retransmitting packet: $sequenceNumber")
    }
}
```

#### 2.3 拥塞控制算法
```kotlin
// TCP拥塞控制实现
class CongestionController {
    private var congestionWindow = 1
    private var slowStartThreshold = 16
    private var roundTripTime = 1000L // 1秒
    private var minRtt = Long.MAX_VALUE
    
    enum class CongestionState {
        SLOW_START,
        CONGESTION_AVOIDANCE,
        FAST_RECOVERY
    }
    
    private var state = CongestionState.SLOW_START
    
    fun onPacketAcknowledged() {
        when (state) {
            CongestionState.SLOW_START -> {
                congestionWindow = minOf(congestionWindow * 2, slowStartThreshold)
                if (congestionWindow >= slowStartThreshold) {
                    state = CongestionState.CONGESTION_AVOIDANCE
                }
            }
            CongestionState.CONGESTION_AVOIDANCE -> {
                congestionWindow += 1
            }
            CongestionState.FAST_RECOVERY -> {
                // 快速恢复阶段
                state = CongestionState.CONGESTION_AVOIDANCE
            }
        }
    }
    
    fun onPacketLoss() {
        slowStartThreshold = maxOf(congestionWindow / 2, 2)
        congestionWindow = 1
        state = CongestionState.SLOW_START
    }
    
    fun getCurrentWindowSize(): Int = congestionWindow
}
```

### 3. 移动网络适配优化

#### 3.1 网络状态检测
```kotlin
// 网络状态监控
class NetworkStateMonitor @Inject constructor(
    private val context: Context
) {
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    
    fun getNetworkType(): NetworkType {
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        
        return when {
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> NetworkType.WIFI
            capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> NetworkType.MOBILE
            else -> NetworkType.UNKNOWN
        }
    }
    
    fun getNetworkQuality(): NetworkQuality {
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network)
        
        return when {
            capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true -> {
                when (getNetworkType()) {
                    NetworkType.WIFI -> NetworkQuality.EXCELLENT
                    NetworkType.MOBILE -> NetworkQuality.GOOD
                    else -> NetworkQuality.POOR
                }
            }
            else -> NetworkQuality.POOR
        }
    }
}

enum class NetworkType { WIFI, MOBILE, UNKNOWN }
enum class NetworkQuality { EXCELLENT, GOOD, FAIR, POOR }
```

#### 3.2 自适应网络策略
```kotlin
// 根据网络状况调整策略
class AdaptiveNetworkStrategy @Inject constructor(
    private val networkMonitor: NetworkStateMonitor
) {
    fun getOptimalStrategy(): NetworkStrategy {
        val networkType = networkMonitor.getNetworkType()
        val networkQuality = networkMonitor.getNetworkQuality()
        
        return when {
            networkType == NetworkType.WIFI && networkQuality == NetworkQuality.EXCELLENT -> {
                NetworkStrategy(
                    timeout = 10000L,
                    retryCount = 3,
                    compressionEnabled = true,
                    prefetchEnabled = true
                )
            }
            networkType == NetworkType.MOBILE && networkQuality == NetworkQuality.GOOD -> {
                NetworkStrategy(
                    timeout = 15000L,
                    retryCount = 2,
                    compressionEnabled = true,
                    prefetchEnabled = false
                )
            }
            else -> {
                NetworkStrategy(
                    timeout = 30000L,
                    retryCount = 1,
                    compressionEnabled = false,
                    prefetchEnabled = false
                )
            }
        }
    }
}

data class NetworkStrategy(
    val timeout: Long,
    val retryCount: Int,
    val compressionEnabled: Boolean,
    val prefetchEnabled: Boolean
)
```

---

## 🗄️ 数据库设计

### 1. 数据库选型

#### 1.1 本地数据库选择
```kotlin
// 选择Room作为主要本地数据库
@Database(
    entities = [
        User::class,
        Course::class,
        Task::class,
        FocusSession::class,
        FunVideo::class,
        AIChat::class,
        CacheFile::class,
        UserPreference::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class YANLABDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun focusDao(): FocusDao
    abstract fun funDao(): FunDao
    abstract fun aiDao(): AIDao
    abstract fun cacheDao(): CacheDao
    abstract fun preferenceDao(): PreferenceDao
}

// 数据库配置
class DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): YANLABDatabase {
        return Room.databaseBuilder(
            context,
            YANLABDatabase::class.java,
            "yanlab_database"
        )
        .addCallback(DatabaseCallback())
        .setQueryCallback(RoomDatabase.QueryCallback { sqlQuery, bindArgs ->
            // 查询性能监控
            Timber.d("SQL Query: $sqlQuery, Args: ${bindArgs.joinToString()}")
        }, Executors.newSingleThreadExecutor())
        .build()
    }
}
```

#### 1.2 数据模型设计
```kotlin
// 用户数据模型
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String,
    val nickname: String,
    val avatarUrl: String?,
    val school: String?,
    val grade: String?,
    val major: String?,
    val signature: String?,
    val tags: List<String>,
    val visibility: Visibility,
    val createdAt: Long,
    val updatedAt: Long
)

// 课程数据模型
@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: CourseCategory,
    val coverImage: String,
    val videoUrl: String?,
    val resources: List<Resource>,
    val progress: Float,
    val isFavorite: Boolean,
    val tags: List<String>,
    val isDownloaded: Boolean,
    val downloadSize: Long,
    val lastAccessedTime: Long,
    val createdAt: Long
)

// 任务数据模型
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val startTime: Long?,
    val endTime: Long?,
    val priority: Priority,
    val isCompleted: Boolean,
    val subTasks: List<SubTask>,
    val repeatMode: RepeatMode,
    val categoryColor: String,
    val reviewSchedule: ReviewSchedule?,
    val createdAt: Long,
    val updatedAt: Long
)

// 专注会话数据模型
@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey val id: String,
    val startTime: Long,
    val duration: Long,
    val isCompleted: Boolean,
    val taskId: String?,
    val mode: FocusMode,
    val createdAt: Long
)

// 娱乐视频数据模型
@Entity(tableName = "fun_videos")
data class FunVideo(
    @PrimaryKey val id: String,
    val title: String,
    val coverImage: String,
    val videoUrl: String,
    val duration: Int,
    val category: FunCategory,
    val viewCount: Int,
    val likeCount: Int,
    val isLiked: Boolean,
    val qualityLevels: List<VideoQuality>,
    val isPreloaded: Boolean,
    val createdAt: Long
)

// AI聊天数据模型
@Entity(tableName = "ai_chats")
data class AIChat(
    @PrimaryKey val id: String,
    val userId: String,
    val message: String,
    val response: String,
    val messageType: MessageType,
    val timestamp: Long,
    val isFavorite: Boolean
)

// 缓存文件数据模型
@Entity(tableName = "cache_files")
data class CacheFile(
    @PrimaryKey val id: String,
    val url: String,
    val localPath: String,
    val fileSize: Long,
    val fileType: FileType,
    val downloadTime: Long,
    val lastAccessTime: Long,
    val isPinned: Boolean
)

// 用户偏好数据模型
@Entity(tableName = "user_preferences")
data class UserPreference(
    @PrimaryKey val key: String,
    val value: String,
    val type: PreferenceType,
    val updatedAt: Long
)
```

#### 1.3 数据访问层设计
```kotlin
// 用户数据访问接口
@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: String): User?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
    
    @Update
    suspend fun updateUser(user: User)
    
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: String)
}

// 课程数据访问接口
@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY lastAccessedTime DESC")
    suspend fun getAllCourses(): List<Course>
    
    @Query("SELECT * FROM courses WHERE category = :category")
    suspend fun getCoursesByCategory(category: CourseCategory): List<Course>
    
    @Query("SELECT * FROM courses WHERE isFavorite = 1")
    suspend fun getFavoriteCourses(): List<Course>
    
    @Query("SELECT * FROM courses WHERE isDownloaded = 1")
    suspend fun getDownloadedCourses(): List<Course>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course)
    
    @Update
    suspend fun updateCourse(course: Course)
    
    @Query("UPDATE courses SET progress = :progress WHERE id = :courseId")
    suspend fun updateCourseProgress(courseId: String, progress: Float)
}

// 任务数据访问接口
@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC, createdAt ASC")
    suspend fun getActiveTasks(): List<Task>
    
    @Query("SELECT * FROM tasks WHERE isCompleted = 1 ORDER BY updatedAt DESC")
    suspend fun getCompletedTasks(): List<Task>
    
    @Query("SELECT * FROM tasks WHERE startTime BETWEEN :startTime AND :endTime")
    suspend fun getTasksByTimeRange(startTime: Long, endTime: Long): List<Task>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)
    
    @Update
    suspend fun updateTask(task: Task)
    
    @Query("UPDATE tasks SET isCompleted = :isCompleted WHERE id = :taskId")
    suspend fun updateTaskCompletion(taskId: String, isCompleted: Boolean)
    
    @Delete
    suspend fun deleteTask(task: Task)
}

// 专注会话数据访问接口
@Dao
interface FocusDao {
    @Query("SELECT * FROM focus_sessions WHERE startTime BETWEEN :startTime AND :endTime")
    suspend fun getSessionsByTimeRange(startTime: Long, endTime: Long): List<FocusSession>
    
    @Query("SELECT SUM(duration) FROM focus_sessions WHERE startTime BETWEEN :startTime AND :endTime")
    suspend fun getTotalFocusTime(startTime: Long, endTime: Long): Long?
    
    @Insert
    suspend fun insertSession(session: FocusSession)
    
    @Update
    suspend fun updateSession(session: FocusSession)
}

// AI聊天数据访问接口
@Dao
interface AIDao {
    @Query("SELECT * FROM ai_chats WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getChatHistory(userId: String): List<AIChat>
    
    @Query("SELECT * FROM ai_chats WHERE isFavorite = 1 ORDER BY timestamp DESC")
    suspend fun getFavoriteChats(): List<AIChat>
    
    @Insert
    suspend fun insertChat(chat: AIChat)
    
    @Query("UPDATE ai_chats SET isFavorite = :isFavorite WHERE id = :chatId")
    suspend fun updateChatFavorite(chatId: String, isFavorite: Boolean)
    
    @Query("DELETE FROM ai_chats WHERE id = :chatId")
    suspend fun deleteChat(chatId: String)
}

// 缓存文件数据访问接口
@Dao
interface CacheDao {
    @Query("SELECT * FROM cache_files ORDER BY lastAccessTime DESC")
    suspend fun getAllCacheFiles(): List<CacheFile>
    
    @Query("SELECT * FROM cache_files WHERE fileType = :fileType")
    suspend fun getCacheFilesByType(fileType: FileType): List<CacheFile>
    
    @Query("SELECT SUM(fileSize) FROM cache_files")
    suspend fun getTotalCacheSize(): Long?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCacheFile(cacheFile: CacheFile)
    
    @Query("DELETE FROM cache_files WHERE id = :fileId")
    suspend fun deleteCacheFile(fileId: String)
    
    @Query("DELETE FROM cache_files WHERE lastAccessTime < :cutoffTime")
    suspend fun deleteOldCacheFiles(cutoffTime: Long)
}

// 用户偏好数据访问接口
@Dao
interface PreferenceDao {
    @Query("SELECT * FROM user_preferences WHERE key = :key")
    suspend fun getPreference(key: String): UserPreference?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreference(preference: UserPreference)
    
    @Query("DELETE FROM user_preferences WHERE key = :key")
    suspend fun deletePreference(key: String)
}
```

### 2. 数据加密和安全

#### 2.1 数据库加密
```kotlin
// 数据库加密配置
class EncryptedDatabaseModule {
    @Provides
    @Singleton
    fun provideEncryptedDatabase(@ApplicationContext context: Context): YANLABDatabase {
        val passphrase = getOrCreatePassphrase(context)
        val factory = SupportFactory(SQLiteDatabase.getBytes(passphrase))
        
        return Room.databaseBuilder(
            context,
            YANLABDatabase::class.java,
            "yanlab_encrypted_database"
        )
        .openHelperFactory(factory)
        .build()
    }
    
    private fun getOrCreatePassphrase(context: Context): String {
        val keyStore = AndroidKeyStore()
        val keyAlias = "yanlab_database_key"
        
        if (!keyStore.containsAlias(keyAlias)) {
            keyStore.generateKey(keyAlias)
        }
        
        return keyStore.getKey(keyAlias)
    }
}
```

#### 2.2 敏感数据加密
```kotlin
// 敏感数据加密工具
class DataEncryption @Inject constructor(
    private val context: Context
) {
    private val keyStore = AndroidKeyStore()
    private val keyAlias = "yanlab_encryption_key"
    
    init {
        if (!keyStore.containsAlias(keyAlias)) {
            keyStore.generateKey(keyAlias)
        }
    }
    
    fun encryptData(data: String): String {
        val key = keyStore.getKey(keyAlias)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        
        val encryptedBytes = cipher.doFinal(data.toByteArray())
        val iv = cipher.iv
        
        return Base64.encodeToString(encryptedBytes + iv, Base64.DEFAULT)
    }
    
    fun decryptData(encryptedData: String): String {
        val key = keyStore.getKey(keyAlias)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        
        val decodedData = Base64.decode(encryptedData, Base64.DEFAULT)
        val iv = decodedData.takeLast(12).toByteArray()
        val encryptedBytes = decodedData.dropLast(12).toByteArray()
        
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        val decryptedBytes = cipher.doFinal(encryptedBytes)
        
        return String(decryptedBytes)
    }
}
```

### 3. 数据同步和备份

#### 3.1 数据同步策略
```kotlin
// 数据同步管理器
class DataSyncManager @Inject constructor(
    private val userDao: UserDao,
    private val courseDao: CourseDao,
    private val taskDao: TaskDao,
    private val apiService: ApiService,
    private val encryption: DataEncryption
) {
    suspend fun syncUserData(): Result<Unit> {
        return try {
            val localUser = userDao.getUserById(getCurrentUserId())
            val remoteUser = apiService.getUserData()
            
            // 合并本地和远程数据
            val mergedUser = mergeUserData(localUser, remoteUser)
            userDao.insertUser(mergedUser)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun syncCourses(): Result<Unit> {
        return try {
            val remoteCourses = apiService.getCourses()
            val localCourses = courseDao.getAllCourses()
            
            // 合并课程数据
            val mergedCourses = mergeCourseData(localCourses, remoteCourses)
            mergedCourses.forEach { course ->
                courseDao.insertCourse(course)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun mergeUserData(local: User?, remote: User): User {
        return local?.copy(
            nickname = remote.nickname,
            avatarUrl = remote.avatarUrl,
            school = remote.school,
            grade = remote.grade,
            major = remote.major,
            signature = remote.signature,
            tags = remote.tags,
            visibility = remote.visibility,
            updatedAt = System.currentTimeMillis()
        ) ?: remote
    }
    
    private fun mergeCourseData(local: List<Course>, remote: List<Course>): List<Course> {
        val localMap = local.associateBy { it.id }
        val remoteMap = remote.associateBy { it.id }
        
        return remoteMap.values.map { remoteCourse ->
            val localCourse = localMap[remoteCourse.id]
            if (localCourse != null) {
                // 保留本地进度和偏好
                remoteCourse.copy(
                    progress = localCourse.progress,
                    isFavorite = localCourse.isFavorite,
                    isDownloaded = localCourse.isDownloaded,
                    lastAccessedTime = localCourse.lastAccessedTime
                )
            } else {
                remoteCourse
            }
        }
    }
}
```

#### 3.2 数据备份和恢复
```kotlin
// 数据备份管理器
class DataBackupManager @Inject constructor(
    private val database: YANLABDatabase,
    private val encryption: DataEncryption
) {
    suspend fun createBackup(): Result<BackupData> {
        return try {
            val userData = database.userDao().getUserById(getCurrentUserId())
            val courses = database.courseDao().getAllCourses()
            val tasks = database.taskDao().getActiveTasks()
            val focusSessions = database.focusDao().getSessionsByTimeRange(
                System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000, // 30天
                System.currentTimeMillis()
            )
            
            val backupData = BackupData(
                user = userData,
                courses = courses,
                tasks = tasks,
                focusSessions = focusSessions,
                timestamp = System.currentTimeMillis()
            )
            
            // 加密备份数据
            val encryptedBackup = encryption.encryptData(Json.encodeToString(backupData))
            
            Result.success(BackupData(encryptedData = encryptedBackup))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun restoreBackup(backupData: BackupData): Result<Unit> {
        return try {
            val decryptedData = encryption.decryptData(backupData.encryptedData)
            val backup = Json.decodeFromString<BackupData>(decryptedData)
            
            // 恢复数据到数据库
            backup.user?.let { database.userDao().insertUser(it) }
            backup.courses.forEach { database.courseDao().insertCourse(it) }
            backup.tasks.forEach { database.taskDao().insertTask(it) }
            backup.focusSessions.forEach { database.focusDao().insertSession(it) }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class BackupData(
    val user: User? = null,
    val courses: List<Course> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val focusSessions: List<FocusSession> = emptyList(),
    val timestamp: Long = 0L,
    val encryptedData: String = ""
)
```

---

## 🔒 安全防护设计

### 1. 反编译篡改防护

#### 1.1 代码混淆和加固

##### 当前配置状态 (app/build.gradle.kts)
```kotlin
// 文件位置：app/build.gradle.kts（注意是 app 目录下的文件）

// ⚠️ 当前状态：Release构建未启用混淆
buildTypes {
    release {
        isMinifyEnabled = false  // ⏳ 待启用
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}

// ⏳ 待配置：启用完整的代码保护
```

##### 推荐配置（待实施）
```kotlin
// 文件位置：app/build.gradle.kts

// ProGuard/R8混淆配置（待更新）
buildTypes {
    release {
        isMinifyEnabled = true           // 启用代码压缩
        isShrinkResources = true         // 启用资源压缩
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}

// proguard-rules.pro 配置（当前文件存在但需要完善）
-keep class com.yanlab.app.** { *; }
-keepclassmembers class * {
    @com.yanlab.app.security.Encrypted *;
}

# 移除调试信息
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
}

# Compose相关保留规则
-keep class androidx.compose.** { *; }
-keepclassmembers class androidx.compose.** { *; }

# 混淆类名和方法名（可选）
-obfuscationdictionary obfuscation-dictionary.txt
-classobfuscationdictionary class-obfuscation-dictionary.txt
-packageobfuscationdictionary package-obfuscation-dictionary.txt
```

#### 1.2 应用签名验证
```kotlin
// 应用签名验证器
class SignatureVerifier @Inject constructor(
    private val context: Context
) {
    private val expectedSignature = "your_expected_signature_hash"
    
    fun verifyAppSignature(): Boolean {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            )
            
            val signatures = packageInfo.signatures
            val signature = signatures[0]
            val signatureHash = getSignatureHash(signature)
            
            signatureHash == expectedSignature
        } catch (e: Exception) {
            false
        }
    }
    
    private fun getSignatureHash(signature: Signature): String {
        val md = MessageDigest.getInstance("SHA-256")
        val hash = md.digest(signature.toByteArray())
        return hash.joinToString("") { "%02x".format(it) }
    }
}

// 启动时验证签名
class SecurityManager @Inject constructor(
    private val signatureVerifier: SignatureVerifier
) {
    fun performSecurityChecks(): Boolean {
        return signatureVerifier.verifyAppSignature()
    }
}
```

#### 1.3 完整性校验
```kotlin
// 应用完整性校验
class IntegrityChecker @Inject constructor(
    private val context: Context
) {
    fun verifyAppIntegrity(): Boolean {
        return try {
            // 检查关键文件是否被篡改
            val apkPath = context.applicationInfo.sourceDir
            val apkFile = File(apkPath)
            
            if (!apkFile.exists()) return false
            
            // 计算APK文件哈希值
            val apkHash = calculateFileHash(apkFile)
            val expectedHash = getExpectedApkHash()
            
            apkHash == expectedHash
        } catch (e: Exception) {
            false
        }
    }
    
    private fun calculateFileHash(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        val fis = FileInputStream(file)
        val buffer = ByteArray(8192)
        var bytesRead: Int
        
        while (fis.read(buffer).also { bytesRead = it } != -1) {
            md.update(buffer, 0, bytesRead)
        }
        
        fis.close()
        val hash = md.digest()
        return hash.joinToString("") { "%02x".format(it) }
    }
    
    private fun getExpectedApkHash(): String {
        // 从安全服务器获取预期的APK哈希值
        return "expected_apk_hash_value"
    }
}
```

### 2. 数据保密机制

#### 2.1 本地数据加密
```kotlin
// 本地数据加密管理器
class LocalDataEncryption @Inject constructor(
    private val context: Context
) {
    private val keyStore = AndroidKeyStore()
    private val keyAlias = "yanlab_data_key"
    
    init {
        if (!keyStore.containsAlias(keyAlias)) {
            keyStore.generateKey(keyAlias)
        }
    }
    
    fun encryptSensitiveData(data: String): String {
        val key = keyStore.getKey(keyAlias)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        
        val encryptedBytes = cipher.doFinal(data.toByteArray())
        val iv = cipher.iv
        
        return Base64.encodeToString(encryptedBytes + iv, Base64.DEFAULT)
    }
    
    fun decryptSensitiveData(encryptedData: String): String {
        val key = keyStore.getKey(keyAlias)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        
        val decodedData = Base64.decode(encryptedData, Base64.DEFAULT)
        val iv = decodedData.takeLast(12).toByteArray()
        val encryptedBytes = decodedData.dropLast(12).toByteArray()
        
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        val decryptedBytes = cipher.doFinal(encryptedBytes)
        
        return String(decryptedBytes)
    }
}
```

#### 2.2 网络数据加密
```kotlin
// 网络数据加密拦截器
class NetworkEncryptionInterceptor @Inject constructor(
    private val encryption: LocalDataEncryption
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        
        // 加密敏感响应数据
        response.body?.let { body ->
            val responseData = body.bytes()
            val encryptedData = encryption.encryptSensitiveData(String(responseData))
            
            return response.newBuilder()
                .body(ResponseBody.create(
                    body.contentType(),
                    encryptedData.toByteArray()
                ))
                .build()
        }
        
        return response
    }
}

// 网络请求加密
class EncryptedApiService @Inject constructor(
    private val retrofit: Retrofit,
    private val encryption: LocalDataEncryption
) {
    private val apiService = retrofit.create(ApiService::class.java)
    
    suspend fun sendEncryptedData(data: String): Result<String> {
        return try {
            val encryptedData = encryption.encryptSensitiveData(data)
            val response = apiService.sendData(encryptedData)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

#### 2.3 内存数据保护
```kotlin
// 内存数据保护
class MemoryProtection @Inject constructor() {
    fun protectSensitiveData(data: String): ProtectedData {
        val protectedData = ProtectedData(data)
        
        // 使用弱引用保护数据
        val weakRef = WeakReference(protectedData)
        
        return protectedData
    }
    
    fun clearSensitiveData(data: String) {
        // 清空内存中的敏感数据
        data.toCharArray().fill('\u0000')
    }
}

class ProtectedData(private var data: String) {
    fun getData(): String = data
    
    fun clear() {
        data.toCharArray().fill('\u0000')
        data = ""
    }
}
```

### 3. 运行时安全检测

#### 3.1 调试检测
```kotlin
// 调试检测器
class DebugDetector @Inject constructor(
    private val context: Context
) {
    fun isDebuggingEnabled(): Boolean {
        return try {
            val debugFlag = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
            debugFlag
        } catch (e: Exception) {
            false
        }
    }
    
    fun isEmulator(): Boolean {
        return try {
            val buildModel = Build.MODEL
            val buildManufacturer = Build.MANUFACTURER
            val buildProduct = Build.PRODUCT
            
            buildModel.contains("google_sdk") ||
            buildModel.contains("Emulator") ||
            buildManufacturer.contains("Genymotion") ||
            buildProduct.contains("sdk")
        } catch (e: Exception) {
            false
        }
    }
    
    fun isRooted(): Boolean {
        return try {
            val suPaths = arrayOf(
                "/system/app/Superuser.apk",
                "/sbin/su",
                "/system/bin/su",
                "/system/xbin/su",
                "/data/local/xbin/su",
                "/data/local/bin/su",
                "/system/sd/xbin/su",
                "/system/bin/failsafe/su",
                "/data/local/su"
            )
            
            suPaths.any { File(it).exists() }
        } catch (e: Exception) {
            false
        }
    }
}
```

#### 3.2 反调试保护
```kotlin
// 反调试保护
class AntiDebugProtection @Inject constructor() {
    fun enableAntiDebug() {
        // 检测调试器
        val debuggerConnected = Debug.isDebuggerConnected()
        if (debuggerConnected) {
            System.exit(0)
        }
        
        // 检测TracePid
        val tracePid = getTracePid()
        if (tracePid != 0) {
            System.exit(0)
        }
    }
    
    private fun getTracePid(): Int {
        return try {
            val process = Runtime.getRuntime().exec("cat /proc/self/status")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            
            while (reader.readLine().also { line = it } != null) {
                if (line?.startsWith("TracerPid:") == true) {
                    return line?.substringAfter(":")?.trim()?.toIntOrNull() ?: 0
                }
            }
            0
        } catch (e: Exception) {
            0
        }
    }
}
```

### 4. 证书固定

#### 4.1 证书固定实现
```kotlin
// 证书固定配置
class CertificatePinning @Inject constructor() {
    fun createPinnedOkHttpClient(): OkHttpClient {
        val certificatePinner = CertificatePinner.Builder()
            .add("api.yanlab.com", "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
            .add("api.yanlab.com", "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=")
            .build()
        
        return OkHttpClient.Builder()
            .certificatePinner(certificatePinner)
            .build()
    }
}

// 动态证书固定
class DynamicCertificatePinning @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun updateCertificatePinning(): Result<Unit> {
        return try {
            val pinningConfig = apiService.getCertificatePinningConfig()
            val certificatePinner = CertificatePinner.Builder()
                .add("api.yanlab.com", pinningConfig.primaryPin)
                .add("api.yanlab.com", pinningConfig.backupPin)
                .build()
            
            // 更新OkHttpClient的证书固定配置
            updateOkHttpClient(certificatePinner)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

### 5. 安全启动检查

#### 5.1 启动时安全验证
```kotlin
// 安全启动检查器
class SecurityBootChecker @Inject constructor(
    private val signatureVerifier: SignatureVerifier,
    private val integrityChecker: IntegrityChecker,
    private val debugDetector: DebugDetector,
    private val antiDebugProtection: AntiDebugProtection
) {
    fun performSecurityBootCheck(): Result<Unit> {
        return try {
            // 1. 验证应用签名
            if (!signatureVerifier.verifyAppSignature()) {
                return Result.failure(SecurityException("Invalid app signature"))
            }
            
            // 2. 验证应用完整性
            if (!integrityChecker.verifyAppIntegrity()) {
                return Result.failure(SecurityException("App integrity check failed"))
            }
            
            // 3. 检测调试环境
            if (debugDetector.isDebuggingEnabled() || debugDetector.isEmulator()) {
                return Result.failure(SecurityException("Debug environment detected"))
            }
            
            // 4. 检测Root环境
            if (debugDetector.isRooted()) {
                return Result.failure(SecurityException("Rooted device detected"))
            }
            
            // 5. 启用反调试保护
            antiDebugProtection.enableAntiDebug()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

---

## 🛡️ CERT安全编程实践

### 1. 输入验证和输出编码

#### 1.1 输入验证
```kotlin
// 输入验证工具类
class InputValidator @Inject constructor() {
    fun validateEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$".toRegex()
        return emailRegex.matches(email)
    }
    
    fun validatePassword(password: String): Boolean {
        // 密码强度验证：至少8位，包含大小写字母、数字和特殊字符
        val passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{8,}$".toRegex()
        return passwordRegex.matches(password)
    }
    
    fun validateUsername(username: String): Boolean {
        // 用户名验证：3-20位，只允许字母、数字、下划线
        val usernameRegex = "^[a-zA-Z0-9_]{3,20}$".toRegex()
        return usernameRegex.matches(username)
    }
    
    fun sanitizeInput(input: String): String {
        // 移除潜在的恶意字符
        return input.replace(Regex("[<>\"'&]"), "")
    }
    
    fun validateFileUpload(file: File): Boolean {
        // 文件类型验证
        val allowedExtensions = listOf("jpg", "jpeg", "png", "gif", "pdf", "doc", "docx")
        val fileExtension = file.extension.lowercase()
        
        if (!allowedExtensions.contains(fileExtension)) {
            return false
        }
        
        // 文件大小验证（最大10MB）
        if (file.length() > 10 * 1024 * 1024) {
            return false
        }
        
        return true
    }
}
```

#### 1.2 输出编码
```kotlin
// 输出编码工具类
class OutputEncoder @Inject constructor() {
    fun encodeHtml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;")
    }
    
    fun encodeUrl(input: String): String {
        return URLEncoder.encode(input, "UTF-8")
    }
    
    fun encodeJson(input: String): String {
        return Json.encodeToString(input)
    }
    
    fun sanitizeForDatabase(input: String): String {
        // 移除SQL注入风险字符
        return input.replace(Regex("[';\"--]"), "")
    }
}
```

### 2. 错误处理和日志记录

#### 2.1 安全错误处理
```kotlin
// 安全错误处理器
class SecureErrorHandler @Inject constructor(
    private val logger: SecureLogger
) {
    fun handleError(error: Throwable, context: String) {
        // 记录错误但不暴露敏感信息
        val sanitizedError = sanitizeError(error)
        logger.logError("Error in $context: ${sanitizedError.message}")
        
        // 根据错误类型采取相应措施
        when (error) {
            is SecurityException -> {
                // 安全相关错误，立即终止操作
                logger.logSecurity("Security violation: $context")
                throw SecurityException("Operation not allowed")
            }
            is NetworkException -> {
                // 网络错误，重试或降级
                logger.logWarning("Network error in $context")
            }
            else -> {
                // 其他错误，记录并继续
                logger.logError("Unexpected error in $context")
            }
        }
    }
    
    private fun sanitizeError(error: Throwable): Throwable {
        // 移除敏感信息
        val sanitizedMessage = error.message?.let { message ->
            message.replace(Regex("password|token|key"), "***")
        }
        
        return Exception(sanitizedMessage ?: "Unknown error")
    }
}
```

#### 2.2 安全日志记录
```kotlin
// 安全日志记录器
class SecureLogger @Inject constructor() {
    fun logSecurity(message: String) {
        // 安全相关日志，高优先级
        Timber.tag("SECURITY").w(message)
    }
    
    fun logError(message: String) {
        // 错误日志
        Timber.tag("ERROR").e(message)
    }
    
    fun logWarning(message: String) {
        // 警告日志
        Timber.tag("WARNING").w(message)
    }
    
    fun logInfo(message: String) {
        // 信息日志
        Timber.tag("INFO").i(message)
    }
    
    fun logUserAction(userId: String, action: String) {
        // 用户行为日志
        Timber.tag("USER_ACTION").i("User $userId performed action: $action")
    }
    
    fun logDataAccess(userId: String, dataType: String, operation: String) {
        // 数据访问日志
        Timber.tag("DATA_ACCESS").i("User $userId $operation $dataType")
    }
}
```

### 3. 身份验证和授权

#### 3.1 安全身份验证
```kotlin
// 安全身份验证器
class SecureAuthenticator @Inject constructor(
    private val encryption: LocalDataEncryption,
    private val logger: SecureLogger
) {
    fun authenticateUser(username: String, password: String): Result<AuthToken> {
        return try {
            // 验证输入
            if (!InputValidator().validateUsername(username)) {
                return Result.failure(IllegalArgumentException("Invalid username"))
            }
            
            if (!InputValidator().validatePassword(password)) {
                return Result.failure(IllegalArgumentException("Invalid password"))
            }
            
            // 密码哈希验证
            val hashedPassword = hashPassword(password)
            val storedPassword = getStoredPassword(username)
            
            if (hashedPassword != storedPassword) {
                logger.logSecurity("Failed authentication attempt for user: $username")
                return Result.failure(SecurityException("Invalid credentials"))
            }
            
            // 生成安全令牌
            val token = generateSecureToken(username)
            logger.logUserAction(username, "LOGIN")
            
            Result.success(AuthToken(token, System.currentTimeMillis() + 3600000)) // 1小时过期
        } catch (e: Exception) {
            logger.logError("Authentication error: ${e.message}")
            Result.failure(e)
        }
    }
    
    private fun hashPassword(password: String): String {
        val salt = generateSalt()
        val hash = MessageDigest.getInstance("SHA-256")
        hash.update(salt.toByteArray())
        val hashedPassword = hash.digest(password.toByteArray())
        return Base64.encodeToString(hashedPassword, Base64.DEFAULT)
    }
    
    private fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return Base64.encodeToString(salt, Base64.DEFAULT)
    }
    
    private fun generateSecureToken(username: String): String {
        val random = SecureRandom()
        val tokenBytes = ByteArray(32)
        random.nextBytes(tokenBytes)
        val token = Base64.encodeToString(tokenBytes, Base64.DEFAULT)
        
        // 加密存储令牌
        val encryptedToken = encryption.encryptSensitiveData(token)
        return encryptedToken
    }
}
```

#### 3.2 权限控制
```kotlin
// 权限管理器
class PermissionManager @Inject constructor(
    private val logger: SecureLogger
) {
    fun checkPermission(userId: String, resource: String, action: String): Boolean {
        return try {
            val userRole = getUserRole(userId)
            val requiredPermission = getRequiredPermission(resource, action)
            
            val hasPermission = userRole.permissions.contains(requiredPermission)
            
            if (!hasPermission) {
                logger.logSecurity("Access denied for user $userId to $resource:$action")
            }
            
            hasPermission
        } catch (e: Exception) {
            logger.logError("Permission check error: ${e.message}")
            false
        }
    }
    
    fun checkDataAccess(userId: String, dataType: String, operation: String): Boolean {
        return try {
            val userRole = getUserRole(userId)
            val dataAccessLevel = getDataAccessLevel(dataType, operation)
            
            val hasAccess = userRole.dataAccessLevel >= dataAccessLevel
            
            if (hasAccess) {
                logger.logDataAccess(userId, dataType, operation)
            } else {
                logger.logSecurity("Data access denied for user $userId to $dataType:$operation")
            }
            
            hasAccess
        } catch (e: Exception) {
            logger.logError("Data access check error: ${e.message}")
            false
        }
    }
    
    private fun getUserRole(userId: String): UserRole {
        // 从数据库获取用户角色
        return UserRole.USER // 默认角色
    }
    
    private fun getRequiredPermission(resource: String, action: String): String {
        return "$resource:$action"
    }
    
    private fun getDataAccessLevel(dataType: String, operation: String): Int {
        return when (dataType) {
            "user_profile" -> 1
            "course_data" -> 2
            "ai_chat" -> 3
            else -> 0
        }
    }
}

data class UserRole(
    val name: String,
    val permissions: Set<String>,
    val dataAccessLevel: Int
) {
    companion object {
        val USER = UserRole("USER", setOf("read:profile", "read:courses"), 1)
        val ADMIN = UserRole("ADMIN", setOf("read:*", "write:*", "delete:*"), 3)
    }
}
```

### 4. 数据保护

#### 4.1 敏感数据处理
```kotlin
// 敏感数据处理器
class SensitiveDataHandler @Inject constructor(
    private val encryption: LocalDataEncryption,
    private val logger: SecureLogger
) {
    fun processSensitiveData(data: SensitiveData): Result<String> {
        return try {
            // 验证数据完整性
            if (!validateDataIntegrity(data)) {
                return Result.failure(SecurityException("Data integrity check failed"))
            }
            
            // 加密敏感数据
            val encryptedData = encryption.encryptSensitiveData(data.content)
            
            // 记录数据访问
            logger.logDataAccess(data.userId, data.dataType, "ENCRYPT")
            
            Result.success(encryptedData)
        } catch (e: Exception) {
            logger.logError("Sensitive data processing error: ${e.message}")
            Result.failure(e)
        }
    }
    
    fun retrieveSensitiveData(encryptedData: String, userId: String): Result<String> {
        return try {
            // 验证用户权限
            if (!PermissionManager().checkDataAccess(userId, "sensitive_data", "read")) {
                return Result.failure(SecurityException("Access denied"))
            }
            
            // 解密数据
            val decryptedData = encryption.decryptSensitiveData(encryptedData)
            
            // 记录数据访问
            logger.logDataAccess(userId, "sensitive_data", "DECRYPT")
            
            Result.success(decryptedData)
        } catch (e: Exception) {
            logger.logError("Sensitive data retrieval error: ${e.message}")
            Result.failure(e)
        }
    }
    
    private fun validateDataIntegrity(data: SensitiveData): Boolean {
        // 验证数据完整性
        val expectedHash = calculateDataHash(data.content)
        return expectedHash == data.hash
    }
    
    private fun calculateDataHash(content: String): String {
        val hash = MessageDigest.getInstance("SHA-256")
        val hashBytes = hash.digest(content.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}

data class SensitiveData(
    val content: String,
    val userId: String,
    val dataType: String,
    val hash: String
)
```

#### 4.2 数据脱敏
```kotlin
// 数据脱敏工具
class DataMasking @Inject constructor() {
    fun maskEmail(email: String): String {
        val parts = email.split("@")
        if (parts.size != 2) return email
        
        val username = parts[0]
        val domain = parts[1]
        
        val maskedUsername = if (username.length > 2) {
            username.first() + "*".repeat(username.length - 2) + username.last()
        } else {
            "*".repeat(username.length)
        }
        
        return "$maskedUsername@$domain"
    }
    
    fun maskPhoneNumber(phone: String): String {
        if (phone.length < 4) return "*".repeat(phone.length)
        
        val start = phone.take(2)
        val end = phone.takeLast(2)
        val middle = "*".repeat(phone.length - 4)
        
        return "$start$middle$end"
    }
    
    fun maskCreditCard(cardNumber: String): String {
        if (cardNumber.length < 8) return "*".repeat(cardNumber.length)
        
        val start = cardNumber.take(4)
        val end = cardNumber.takeLast(4)
        val middle = "*".repeat(cardNumber.length - 8)
        
        return "$start$middle$end"
    }
    
    fun maskSensitiveText(text: String, maskChar: Char = '*'): String {
        // 脱敏敏感文本，保留首尾字符
        if (text.length <= 2) return maskChar.toString().repeat(text.length)
        
        val start = text.first()
        val end = text.last()
        val middle = maskChar.toString().repeat(text.length - 2)
        
        return "$start$middle$end"
    }
}
```

### 5. 安全配置管理

#### 5.1 安全配置
```kotlin
// 安全配置管理器
class SecurityConfigManager @Inject constructor(
    private val context: Context
) {
    fun getSecurityConfig(): SecurityConfig {
        return SecurityConfig(
            maxLoginAttempts = 5,
            lockoutDuration = 300000, // 5分钟
            sessionTimeout = 3600000, // 1小时
            passwordMinLength = 8,
            requireSpecialChars = true,
            enableTwoFactor = true,
            enableBiometric = true,
            enableCertificatePinning = true,
            enableDataEncryption = true
        )
    }
    
    fun updateSecurityConfig(config: SecurityConfig) {
        // 更新安全配置
        val prefs = context.getSharedPreferences("security_config", Context.MODE_PRIVATE)
        prefs.edit()
            .putInt("max_login_attempts", config.maxLoginAttempts)
            .putLong("lockout_duration", config.lockoutDuration)
            .putLong("session_timeout", config.sessionTimeout)
            .putInt("password_min_length", config.passwordMinLength)
            .putBoolean("require_special_chars", config.requireSpecialChars)
            .putBoolean("enable_two_factor", config.enableTwoFactor)
            .putBoolean("enable_biometric", config.enableBiometric)
            .putBoolean("enable_certificate_pinning", config.enableCertificatePinning)
            .putBoolean("enable_data_encryption", config.enableDataEncryption)
            .apply()
    }
}

data class SecurityConfig(
    val maxLoginAttempts: Int,
    val lockoutDuration: Long,
    val sessionTimeout: Long,
    val passwordMinLength: Int,
    val requireSpecialChars: Boolean,
    val enableTwoFactor: Boolean,
    val enableBiometric: Boolean,
    val enableCertificatePinning: Boolean,
    val enableDataEncryption: Boolean
)
```

#### 5.2 安全审计
```kotlin
// 安全审计器
class SecurityAuditor @Inject constructor(
    private val logger: SecureLogger
) {
    fun auditUserAction(userId: String, action: String, resource: String) {
        val auditEntry = AuditEntry(
            userId = userId,
            action = action,
            resource = resource,
            timestamp = System.currentTimeMillis(),
            ipAddress = getCurrentIpAddress(),
            userAgent = getUserAgent()
        )
        
        logger.logUserAction(userId, "$action on $resource")
        storeAuditEntry(auditEntry)
    }
    
    fun auditDataAccess(userId: String, dataType: String, operation: String) {
        val auditEntry = AuditEntry(
            userId = userId,
            action = "DATA_ACCESS",
            resource = dataType,
            timestamp = System.currentTimeMillis(),
            ipAddress = getCurrentIpAddress(),
            userAgent = getUserAgent()
        )
        
        logger.logDataAccess(userId, dataType, operation)
        storeAuditEntry(auditEntry)
    }
    
    fun auditSecurityEvent(event: String, details: String) {
        val auditEntry = AuditEntry(
            userId = "SYSTEM",
            action = "SECURITY_EVENT",
            resource = event,
            timestamp = System.currentTimeMillis(),
            ipAddress = getCurrentIpAddress(),
            userAgent = getUserAgent()
        )
        
        logger.logSecurity("Security event: $event - $details")
        storeAuditEntry(auditEntry)
    }
    
    private fun getCurrentIpAddress(): String {
        // 获取当前IP地址
        return "127.0.0.1" // 示例
    }
    
    private fun getUserAgent(): String {
        // 获取用户代理
        return "YANLAB-Android/1.0" // 示例
    }
    
    private fun storeAuditEntry(entry: AuditEntry) {
        // 存储审计记录到数据库
        // 实现审计记录存储逻辑
    }
}

data class AuditEntry(
    val userId: String,
    val action: String,
    val resource: String,
    val timestamp: Long,
    val ipAddress: String,
    val userAgent: String
)
```

---

## 📚 第三方库安全评估

### 1. 第三方库选择原则

#### 1.1 安全评估标准
```kotlin
// 第三方库安全评估标准
class ThirdPartyLibrarySecurityAssessment {
    fun assessLibrary(library: LibraryInfo): SecurityScore {
        var score = 0
        
        // 1. 官方维护状态 (25分)
        score += assessMaintenanceStatus(library)
        
        // 2. 安全漏洞历史 (25分)
        score += assessSecurityHistory(library)
        
        // 3. 依赖安全性 (20分)
        score += assessDependencySecurity(library)
        
        // 4. 代码质量 (15分)
        score += assessCodeQuality(library)
        
        // 5. 社区活跃度 (15分)
        score += assessCommunityActivity(library)
        
        return SecurityScore(score, getSecurityLevel(score))
    }
    
    private fun assessMaintenanceStatus(library: LibraryInfo): Int {
        return when {
            library.isOfficialMaintained -> 25
            library.lastUpdateDays < 30 -> 20
            library.lastUpdateDays < 90 -> 15
            library.lastUpdateDays < 365 -> 10
            else -> 0
        }
    }
    
    private fun assessSecurityHistory(library: LibraryInfo): Int {
        return when {
            library.securityVulnerabilities.isEmpty() -> 25
            library.securityVulnerabilities.size == 1 -> 20
            library.securityVulnerabilities.size <= 3 -> 15
            library.securityVulnerabilities.size <= 5 -> 10
            else -> 0
        }
    }
    
    private fun getSecurityLevel(score: Int): SecurityLevel {
        return when {
            score >= 90 -> SecurityLevel.HIGH
            score >= 70 -> SecurityLevel.MEDIUM
            score >= 50 -> SecurityLevel.LOW
            else -> SecurityLevel.CRITICAL
        }
    }
}

data class LibraryInfo(
    val name: String,
    val version: String,
    val isOfficialMaintained: Boolean,
    val lastUpdateDays: Int,
    val securityVulnerabilities: List<SecurityVulnerability>,
    val dependencies: List<String>,
    val githubStars: Int,
    val contributors: Int
)

data class SecurityScore(
    val score: Int,
    val level: SecurityLevel
)

enum class SecurityLevel { HIGH, MEDIUM, LOW, CRITICAL }
```

#### 1.2 批准的第三方库列表
```kotlin
// 批准的第三方库配置
class ApprovedLibraries {
    companion object {
        // 核心架构库 - 官方推荐，安全可靠
        val CORE_LIBRARIES = mapOf(
            "androidx.compose.ui" to LibraryConfig(
                version = "1.5.4",
                securityLevel = SecurityLevel.HIGH,
                reason = "Google官方维护，定期安全更新"
            ),
            "androidx.lifecycle" to LibraryConfig(
                version = "2.7.0",
                securityLevel = SecurityLevel.HIGH,
                reason = "Android官方组件，安全可靠"
            ),
            "androidx.room" to LibraryConfig(
                version = "2.6.1",
                securityLevel = SecurityLevel.HIGH,
                reason = "Google官方数据库框架"
            )
        )
        
        // 网络库 - 经过验证的安全库
        val NETWORK_LIBRARIES = mapOf(
            "com.squareup.retrofit2" to LibraryConfig(
                version = "2.9.0",
                securityLevel = SecurityLevel.HIGH,
                reason = "Square公司维护，广泛使用，安全可靠"
            ),
            "com.squareup.okhttp3" to LibraryConfig(
                version = "4.12.0",
                securityLevel = SecurityLevel.HIGH,
                reason = "Square公司维护，支持证书固定"
            )
        )
        
        // 图片加载库 - 性能和安全并重
        val IMAGE_LIBRARIES = mapOf(
            "io.coil-kt" to LibraryConfig(
                version = "2.5.0",
                securityLevel = SecurityLevel.HIGH,
                reason = "Kotlin协程支持，内存安全"
            )
        )
        
        // 序列化库 - 类型安全
        val SERIALIZATION_LIBRARIES = mapOf(
            "org.jetbrains.kotlinx:kotlinx-serialization-json" to LibraryConfig(
                version = "1.6.0",
                securityLevel = SecurityLevel.HIGH,
                reason = "JetBrains官方维护，类型安全"
            )
        )
        
        // 禁止使用的库
        val FORBIDDEN_LIBRARIES = setOf(
            "com.google.gson", // 使用kotlinx.serialization替代
            "com.squareup.picasso", // 使用Coil替代
            "com.github.bumptech.glide", // 使用Coil替代
            "com.jakewharton.butterknife", // 使用ViewBinding替代
            "com.squareup.leakcanary" // 仅Debug版本使用
        )
    }
}

data class LibraryConfig(
    val version: String,
    val securityLevel: SecurityLevel,
    val reason: String
)
```

### 2. 依赖管理策略

#### 2.1 版本锁定
```kotlin
// 依赖版本管理
class DependencyVersionManager {
    fun getLockedVersions(): Map<String, String> {
        return mapOf(
            // 核心Android库
            "androidx.core:core-ktx" to "1.12.0",
            "androidx.lifecycle:lifecycle-runtime-ktx" to "2.7.0",
            "androidx.activity:activity-compose" to "1.8.2",
            
            // Compose库
            "androidx.compose.ui:ui" to "1.5.4",
            "androidx.compose.ui:ui-tooling-preview" to "1.5.4",
            "androidx.compose.material3:material3" to "1.1.2",
            
            // 网络库
            "com.squareup.retrofit2:retrofit" to "2.9.0",
            "com.squareup.okhttp3:okhttp" to "4.12.0",
            "com.squareup.okhttp3:logging-interceptor" to "4.12.0",
            
            // 数据库
            "androidx.room:room-runtime" to "2.6.1",
            "androidx.room:room-ktx" to "2.6.1",
            "androidx.room:room-compiler" to "2.6.1",
            
            // 依赖注入
            "com.google.dagger:hilt-android" to "2.48",
            "com.google.dagger:hilt-compiler" to "2.48",
            
            // 图片加载
            "io.coil-kt:coil-compose" to "2.5.0",
            
            // 序列化
            "org.jetbrains.kotlinx:kotlinx-serialization-json" to "1.6.0",
            
            // 日志
            "com.jakewharton.timber:timber" to "5.0.1"
        )
    }
    
    fun checkForUpdates(): List<LibraryUpdate> {
        // 检查库更新，但不自动升级
        return emptyList()
    }
}

data class LibraryUpdate(
    val library: String,
    val currentVersion: String,
    val latestVersion: String,
    val securityUpdate: Boolean,
    val breakingChanges: Boolean
)
```

#### 2.2 安全扫描
```kotlin
// 依赖安全扫描器
class DependencySecurityScanner @Inject constructor() {
    fun scanDependencies(): SecurityScanResult {
        val vulnerabilities = mutableListOf<SecurityVulnerability>()
        val recommendations = mutableListOf<String>()
        
        // 扫描已知安全漏洞
        scanKnownVulnerabilities(vulnerabilities)
        
        // 检查过时依赖
        scanOutdatedDependencies(recommendations)
        
        // 检查许可证兼容性
        scanLicenseCompatibility(recommendations)
        
        return SecurityScanResult(
            vulnerabilities = vulnerabilities,
            recommendations = recommendations,
            riskLevel = calculateRiskLevel(vulnerabilities)
        )
    }
    
    private fun scanKnownVulnerabilities(vulnerabilities: MutableList<SecurityVulnerability>) {
        // 使用OWASP Dependency Check或类似工具
        // 检查已知的CVE漏洞
    }
    
    private fun scanOutdatedDependencies(recommendations: MutableList<String>) {
        // 检查是否有新版本可用
        // 但不会自动升级，需要人工审核
    }
    
    private fun calculateRiskLevel(vulnerabilities: List<SecurityVulnerability>): RiskLevel {
        val criticalCount = vulnerabilities.count { it.severity == Severity.CRITICAL }
        val highCount = vulnerabilities.count { it.severity == Severity.HIGH }
        
        return when {
            criticalCount > 0 -> RiskLevel.CRITICAL
            highCount > 2 -> RiskLevel.HIGH
            highCount > 0 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }
    }
}

data class SecurityScanResult(
    val vulnerabilities: List<SecurityVulnerability>,
    val recommendations: List<String>,
    val riskLevel: RiskLevel
)

data class SecurityVulnerability(
    val cveId: String,
    val severity: Severity,
    val description: String,
    val affectedVersions: List<String>
)

enum class Severity { CRITICAL, HIGH, MEDIUM, LOW }
enum class RiskLevel { CRITICAL, HIGH, MEDIUM, LOW }
```

### 3. 最小化依赖原则

#### 3.1 依赖精简策略
```kotlin
// 依赖精简管理器
class DependencyMinimizer @Inject constructor() {
    fun minimizeDependencies(): MinimizationResult {
        val removedDependencies = mutableListOf<String>()
        val alternatives = mutableListOf<String>()
        
        // 移除不必要的依赖
        removeUnnecessaryDependencies(removedDependencies)
        
        // 寻找更轻量的替代方案
        findLightweightAlternatives(alternatives)
        
        // 合并功能相似的库
        mergeSimilarLibraries()
        
        return MinimizationResult(
            removedDependencies = removedDependencies,
            alternatives = alternatives,
            sizeReduction = calculateSizeReduction()
        )
    }
    
    private fun removeUnnecessaryDependencies(removed: MutableList<String>) {
        // 移除未使用的库
        val unusedLibraries = listOf(
            "com.google.android.material:material", // 使用Compose Material3
            "androidx.appcompat:appcompat", // 使用Compose
            "androidx.constraintlayout:constraintlayout" // 使用Compose ConstraintLayout
        )
        removed.addAll(unusedLibraries)
    }
    
    private fun findLightweightAlternatives(alternatives: MutableList<String>) {
        // 寻找更轻量的替代方案
        alternatives.addAll(listOf(
            "使用原生Android API替代第三方库",
            "使用Compose内置组件替代自定义库",
            "使用Kotlin协程替代RxJava"
        ))
    }
}

data class MinimizationResult(
    val removedDependencies: List<String>,
    val alternatives: List<String>,
    val sizeReduction: Long
)
```

#### 3.2 自定义实现优先
```kotlin
// 自定义实现管理器
class CustomImplementationManager @Inject constructor() {
    fun shouldUseCustomImplementation(libraryName: String): Boolean {
        return when (libraryName) {
            "com.google.gson" -> true // 使用kotlinx.serialization
            "com.squareup.picasso" -> true // 使用Coil
            "com.github.bumptech.glide" -> true // 使用Coil
            "com.jakewharton.butterknife" -> true // 使用ViewBinding
            else -> false
        }
    }
    
    fun getCustomImplementation(libraryName: String): String {
        return when (libraryName) {
            "com.google.gson" -> "org.jetbrains.kotlinx:kotlinx-serialization-json"
            "com.squareup.picasso" -> "io.coil-kt:coil-compose"
            "com.github.bumptech.glide" -> "io.coil-kt:coil-compose"
            "com.jakewharton.butterknife" -> "androidx.databinding:databinding-runtime"
            else -> libraryName
        }
    }
}
```

### 4. 安全更新策略

#### 4.1 定期安全审查
```kotlin
// 安全更新管理器
class SecurityUpdateManager @Inject constructor(
    private val securityScanner: DependencySecurityScanner
) {
    fun performSecurityReview(): SecurityReviewResult {
        val scanResult = securityScanner.scanDependencies()
        val updatePlan = createUpdatePlan(scanResult)
        
        return SecurityReviewResult(
            scanResult = scanResult,
            updatePlan = updatePlan,
            nextReviewDate = calculateNextReviewDate()
        )
    }
    
    private fun createUpdatePlan(scanResult: SecurityScanResult): UpdatePlan {
        return UpdatePlan(
            criticalUpdates = scanResult.vulnerabilities.filter { it.severity == Severity.CRITICAL },
            highPriorityUpdates = scanResult.vulnerabilities.filter { it.severity == Severity.HIGH },
            mediumPriorityUpdates = scanResult.vulnerabilities.filter { it.severity == Severity.MEDIUM },
            lowPriorityUpdates = scanResult.vulnerabilities.filter { it.severity == Severity.LOW }
        )
    }
    
    private fun calculateNextReviewDate(): Long {
        // 每30天进行一次安全审查
        return System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000
    }
}

data class SecurityReviewResult(
    val scanResult: SecurityScanResult,
    val updatePlan: UpdatePlan,
    val nextReviewDate: Long
)

data class UpdatePlan(
    val criticalUpdates: List<SecurityVulnerability>,
    val highPriorityUpdates: List<SecurityVulnerability>,
    val mediumPriorityUpdates: List<SecurityVulnerability>,
    val lowPriorityUpdates: List<SecurityVulnerability>
)
```

---

## 📱 功能板块详细设计

### 🎓 一、学习板块 (Study Module) ✅ 已完成

> 📄 实施计划请参阅 `学习板块plan.md`（v1.3，2025-10-26），其中包含详细 WBS、排期及验收标准。本章保持产品/交互设计视角。
> 
> **✅ 完成状态（2025-10-27）**：
> - Phase 1-4：基础设施、论文我超爱、技术猛猛学、考公考公！ 已完成
> - Phase 5：整合与优化（响应式导航、动画、Lint检查）已完成
> - Phase 6：测试与文档（UI测试、单元测试）已完成
> - 所有单元测试通过（3/3），编译成功，Lint 0 errors
> 
> **v1.3 技术亮点**：Clean Architecture 分层、路由规划、Entity 命名规范、环形进度条、响应式布局（移动端 Drawer/平板分屏）、打卡提醒（WorkManager）、Hilt 优化、WebView 防泄漏。

#### 1.1 首页布局
```
┌─────────────────────────────────┐
│  🌸 学习时光                      │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━   │
│  ┌──────────────┐ ┌──────────┐ │
│  │  📚 课程库    │ │ 📰 资讯  │ │
│  │  (卡片流)     │ │  (瀑布流) │ │
│  └──────────────┘ └──────────┘ │
│                                  │
│  🔥 热门课程                      │
│  ┌────────────────────────────┐│
│  │ [课程卡片1 - 渐变粉黄背景]   ││
│  │ 标题 / 进度条 / 标签         ││
│  └────────────────────────────┘│
│  ┌────────────────────────────┐│
│  │ [课程卡片2 - 渐变蓝粉背景]   ││
│  └────────────────────────────┘│
└─────────────────────────────────┘
```

#### 1.2 核心功能
- **课程管理**
  - 课程分类（编程、数学、语言等）
  - 课程收藏和历史
  - 学习进度追踪
  - 笔记功能（支持Markdown）
  - 课程资源下载（PDF、视频等）
  - **离线缓存控制**：仅Wi-Fi下载、最大缓存占用设置
  - **最近学习**：快捷入口，显示最近3个学习内容

- **内容资讯**
  - 学术新闻
  - 学习技巧文章
  - 行业动态
  - 支持收藏和分享

- **搜索功能**
  - 智能搜索建议
  - 历史搜索记录
  - 热门搜索标签

- **缓存管理**
  - 缓存大小监控（显示已用/总容量）
  - 缓存清理功能
  - 下载队列管理
  - 网络状态检测（Wi-Fi/移动网络）

#### 1.3 数据模型
```kotlin
data class Course(
    val id: String,
    val title: String,
    val description: String,
    val category: CourseCategory,
    val coverImage: String,
    val videoUrl: String?,
    val resources: List<Resource>,
    val progress: Float,
    val isFavorite: Boolean,
    val tags: List<String>,
    val isDownloaded: Boolean = false,
    val downloadSize: Long = 0L,
    val lastAccessedTime: Long = System.currentTimeMillis()
)

data class Article(
    val id: String,
    val title: String,
    val content: String,
    val coverImage: String,
    val author: String,
    val publishTime: Long,
    val category: ArticleCategory,
    val readCount: Int
)

data class CacheSettings(
    val maxCacheSize: Long = 1024 * 1024 * 1024, // 1GB
    val wifiOnlyDownload: Boolean = true,
    val autoCleanup: Boolean = true,
    val currentCacheSize: Long = 0L
)

data class RecentLearning(
    val courseId: String,
    val lastPosition: Long = 0L,
    val lastAccessTime: Long = System.currentTimeMillis(),
    val progress: Float = 0f
)
```

---

### 📅 二、规划板块 (Plan Module)

#### 2.1 首页布局
```
┌─────────────────────────────────┐
│  ⭐ 今日目标                      │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━   │
│  ┌────────────────────────────┐│
│  │  🎯 专注番茄钟               ││
│  │  [大圆形计时器 - 渐变色]     ││
│  │  25:00                       ││
│  │  [开始/暂停按钮]             ││
│  └────────────────────────────┘│
│                                  │
│  📋 今日计划                      │
│  ☑ 完成数据结构作业 14:00-16:00  │
│  ○ 阅读论文3篇      19:00-21:00  │
│  ○ 复习英语单词     21:00-22:00  │
│                                  │
│  📊 本周统计                      │
│  [可爱的数据可视化图表]          │
└─────────────────────────────────┘
```

#### 2.2 核心功能
- **每日计划**
  - 任务创建、编辑、删除
  - 任务优先级（高/中/低）
  - 时间段设置
  - 任务完成打卡
  - 子任务分解
  - 重复任务设置
  - **复习提醒**：基于间隔重复算法（1天、3天、7天、15天、30天）

- **专注计时器**
  - 番茄钟模式（25分钟学习 + 5分钟休息）
  - 自定义时长
  - **心流模式**：自动连续计时 + 背景音
  - 专注统计
  - 背景白噪音（可选）
  - 专注期间锁定娱乐模块

- **数据统计**
  - 每日/周/月学习时长
  - 任务完成率
  - 专注时长趋势图
  - 成就系统（徽章、等级）
  - **数据导出**：支持CSV/JSON格式，便于可视化分析

- **复习系统**
  - 间隔重复算法实现
  - 复习任务自动生成
  - 复习效果评估
  - 复习提醒推送

#### 2.3 数据模型
```kotlin
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val startTime: Long?,
    val endTime: Long?,
    val priority: Priority,
    val isCompleted: Boolean,
    val subTasks: List<SubTask>,
    val repeatMode: RepeatMode,
    val categoryColor: String,
    val reviewSchedule: ReviewSchedule? = null
)

data class FocusSession(
    val id: String,
    val startTime: Long,
    val duration: Long,
    val isCompleted: Boolean,
    val taskId: String?,
    val mode: FocusMode = FocusMode.POMODORO
)

data class Statistics(
    val date: String,
    val totalFocusTime: Long,
    val completedTasks: Int,
    val totalTasks: Int,
    val reviewTasks: Int = 0
)

data class ReviewSchedule(
    val taskId: String,
    val intervals: List<Long>, // [1天, 3天, 7天, 15天, 30天]
    val currentLevel: Int = 0,
    val nextReviewTime: Long,
    val reviewCount: Int = 0,
    val successRate: Float = 0f
)

enum class FocusMode {
    POMODORO,    // 番茄钟模式
    FLOW,        // 心流模式
    CUSTOM       // 自定义模式
}

data class FlowSession(
    val id: String,
    val startTime: Long,
    val duration: Long,
    val backgroundMusic: String?,
    val autoContinue: Boolean = true
)
```

---

### 🎮 三、娱乐板块 (Fun Module)

#### 3.1 首页布局
```
┌─────────────────────────────────┐
│  🌈 轻松一刻                      │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━   │
│  [Tab: 知识趣味 | 轻松一笑]      │
│                                  │
│  ┌──────────┐ ┌──────────┐     │
│  │[视频封面] │ │[视频封面] │     │
│  │ 标题1     │ │ 标题2     │     │
│  │ 👀 1.2k   │ │ 👀 856    │     │
│  └──────────┘ └──────────┘     │
│  ┌──────────┐ ┌──────────┐     │
│  │[视频封面] │ │[视频封面] │     │
│  └──────────┘ └──────────┘     │
│                                  │
│  ⏱️ 今日娱乐时长: 12分钟         │
└─────────────────────────────────┘
```

#### 3.2 核心功能
- **内容分类**
  - 知识趣味（科普、TED演讲片段）
  - 轻松搞笑（短视频、表情包）
  - 可爱治愈（动物、风景）
  - 音乐放松

- **视频播放**
  - 全屏/小窗播放
  - 双击点赞
  - 评论区（可选）
  - 收藏功能
  - **ExoPlayer分页加载**：避免内存峰值，支持预加载
  - **自适应清晰度**：根据网络状况自动调整

- **时间监控**
  - 实时统计娱乐时长
  - 阈值设置（默认30分钟）
  - 超时智能提醒
  - **分页预加载**：智能预加载下一个视频，减少等待时间

#### 3.3 数据模型
```kotlin
data class FunVideo(
    val id: String,
    val title: String,
    val coverImage: String,
    val videoUrl: String,
    val duration: Int,
    val category: FunCategory,
    val viewCount: Int,
    val likeCount: Int,
    val isLiked: Boolean,
    val qualityLevels: List<VideoQuality> = emptyList(),
    val isPreloaded: Boolean = false
)

data class FunTimeRecord(
    val date: String,
    val totalTime: Long,
    val videoWatchHistory: List<VideoWatch>
)

data class VideoQuality(
    val quality: String, // "360p", "720p", "1080p"
    val url: String,
    val size: Long
)

data class VideoWatch(
    val videoId: String,
    val watchTime: Long,
    val watchDuration: Long,
    val timestamp: Long
)

data class PreloadSettings(
    val enablePreload: Boolean = true,
    val preloadCount: Int = 2,
    val maxCacheSize: Long = 500 * 1024 * 1024, // 500MB
    val wifiOnlyPreload: Boolean = true
)
```

---

### 🤖 四、智能板块 (AI Module)

#### 4.1 智能助理设计

**🎭 卡通人物形象设计**
```
智能助理形象：小熊猫助手 "YanYan" 🐾
- 主体：圆润的熊猫头，粉色腮红
- 表情：大眼睛，可爱微笑
- 装饰：戴着小眼镜（学习版）/ 小帽子（娱乐版）
- 尺寸：64x64dp（正常状态）/ 80x80dp（活跃状态）
- 颜色：渐变粉色背景，白色主体
```

**🎬 动态效果设计**
```kotlin
// 智能助理动画状态
enum class AssistantState {
    IDLE,           // 静止状态
    FLOATING,       // 轻微浮动
    WAVING,         // 挥手吸引注意
    THINKING,       // 思考状态
    SPEAKING,       // 说话状态
    HIDING          // 隐藏状态
}

// 浮动动画效果
val floatingAnimation = infiniteRepeatable(
    animation = tween(3000, easing = FastOutSlowInEasing),
    repeatMode = RepeatMode.Reverse
)
```

**📍 边界浮动位置**
```
智能助理在屏幕边界的位置：
- 默认位置：右下角，距离边缘 16dp
- 浮动范围：垂直方向 ±8dp
- 可拖拽：用户可拖拽到任意边界位置
- 自动吸附：松手后自动吸附到最近的边界
- 记忆位置：记住用户偏好位置
```

#### 4.2 智能对话窗口设计

**🖼️ 分屏叠屏界面**
```
┌─────────────────────────────────┐
│  [主内容区域 - 半透明遮罩]        │
│  ┌─────────────────────────────┐ │
│  │                             │ │
│  │      [智能对话窗口]          │ │
│  │  ┌─────────────────────────┐ │ │
│  │  │ 🤖 YanYan 智能助手      │ │ │
│  │  │ ━━━━━━━━━━━━━━━━━━━━━━ │ │ │
│  │  │                         │ │ │
│  │  │ [聊天气泡区域]           │ │ │
│  │  │ ┌─────────────────────┐ │ │ │
│  │  │ │ 你好！需要我的帮助吗？│ │ │ │
│  │  │ │ 我可以帮你解答问题～  │ │ │ │
│  │  │ └─────────────────────┘ │ │ │
│  │  │                         │ │ │
│  │  │ [输入框] 📷 🎤 [发送]   │ │ │
│  │  └─────────────────────────┘ │ │
│  └─────────────────────────────┘ │
└─────────────────────────────────┘
```

**🎨 对话窗口UI设计**
- **背景**: 毛玻璃效果 + 渐变粉色背景
- **圆角**: 24dp 大圆角
- **阴影**: 柔和阴影，营造悬浮感
- **高度**: 占屏幕高度的 60%
- **宽度**: 占屏幕宽度的 90%
- **位置**: 屏幕下方，向上滑入

#### 4.3 交互设计细节

**🖱️ 点击交互**
```kotlin
// 智能助理点击事件
assistantView.setOnClickListener {
    when (assistantState) {
        AssistantState.IDLE, AssistantState.FLOATING -> {
            showChatWindow()
            animateAssistantToSpeaking()
        }
        AssistantState.SPEAKING -> {
            hideChatWindow()
            animateAssistantToIdle()
        }
    }
}

// 对话窗口外点击关闭
overlayView.setOnClickListener {
    hideChatWindow()
    animateAssistantToIdle()
}
```

**🎭 动画过渡效果**
```kotlin
// 显示对话窗口动画
fun showChatWindow() {
    chatWindow.animate()
        .translationY(0f)
        .alpha(1f)
        .setDuration(300)
        .setInterpolator(FastOutSlowInInterpolator())
        .start()
    
    // 背景遮罩淡入
    overlayBackground.animate()
        .alpha(0.3f)
        .setDuration(200)
        .start()
}

// 隐藏对话窗口动画
fun hideChatWindow() {
    chatWindow.animate()
        .translationY(chatWindow.height.toFloat())
        .alpha(0f)
        .setDuration(250)
        .setInterpolator(FastOutSlowInInterpolator())
        .start()
    
    // 背景遮罩淡出
    overlayBackground.animate()
        .alpha(0f)
        .setDuration(150)
        .start()
}
```

#### 4.4 智能提醒系统

**⏰ 主动提醒机制**
```kotlin
// 智能提醒触发条件
class SmartReminderTrigger {
    fun checkReminderConditions(): List<ReminderType> {
        val triggers = mutableListOf<ReminderType>()
        
        // 娱乐时间超时提醒
        if (getFunTimeToday() > getFunTimeThreshold()) {
            triggers.add(ReminderType.FUN_TIME_EXCEEDED)
        }
        
        // 学习目标未达成提醒
        if (getStudyTimeToday() < getStudyGoal()) {
            triggers.add(ReminderType.STUDY_GOAL_NOT_MET)
        }
        
        // 任务截止提醒
        if (hasUpcomingDeadlines()) {
            triggers.add(ReminderType.DEADLINE_APPROACHING)
        }
        
        return triggers
    }
}

// 提醒类型
enum class ReminderType {
    FUN_TIME_EXCEEDED,      // 娱乐时间超时
    STUDY_GOAL_NOT_MET,     // 学习目标未达成
    DEADLINE_APPROACHING,   // 任务截止提醒
    ENCOURAGEMENT,          // 鼓励提醒
    BREAK_TIME             // 休息提醒
}
```

**💬 多语言智能提醒语库**
```kotlin
// 多语言提示库结构
data class ReminderMessage(
    val id: String,
    val type: ReminderType,
    val language: String,
    val message: String,
    val emoji: String,
    val tone: MessageTone
)

enum class MessageTone {
    CUTE,      // 可爱
    ENCOURAGING, // 鼓励
    GENTLE,    // 温柔
    PLAYFUL    // 调皮
}

// 中文提示库
val chineseReminderMessages = mapOf(
    ReminderType.FUN_TIME_EXCEEDED to listOf(
        ReminderMessage("fun_001", ReminderType.FUN_TIME_EXCEEDED, "zh-CN", 
            "主人～已经玩了很久啦，要不要休息一下眼睛呀？", "🥺", MessageTone.CUTE),
        ReminderMessage("fun_002", ReminderType.FUN_TIME_EXCEEDED, "zh-CN", 
            "嘿嘿，小懒虫被我发现啦！该学习了哦～", "📚", MessageTone.PLAYFUL),
        ReminderMessage("fun_003", ReminderType.FUN_TIME_EXCEEDED, "zh-CN", 
            "休息够了吗？让我们一起变得更优秀吧！", "💪", MessageTone.ENCOURAGING)
    ),
    ReminderType.STUDY_GOAL_NOT_MET to listOf(
        ReminderMessage("study_001", ReminderType.STUDY_GOAL_NOT_MET, "zh-CN", 
            "主人～今天的学习目标还在等你呢～", "⏰", MessageTone.GENTLE),
        ReminderMessage("study_002", ReminderType.STUDY_GOAL_NOT_MET, "zh-CN", 
            "加油！我相信你可以完成今天的学习任务！", "✨", MessageTone.ENCOURAGING),
        ReminderMessage("study_003", ReminderType.STUDY_GOAL_NOT_MET, "zh-CN", 
            "学习路上有我陪伴，一起努力吧！", "🌟", MessageTone.CUTE)
    )
)

// 英文提示库
val englishReminderMessages = mapOf(
    ReminderType.FUN_TIME_EXCEEDED to listOf(
        ReminderMessage("fun_001_en", ReminderType.FUN_TIME_EXCEEDED, "en-US", 
            "Master~ You've been playing for a long time, how about resting your eyes?", "🥺", MessageTone.CUTE),
        ReminderMessage("fun_002_en", ReminderType.FUN_TIME_EXCEEDED, "en-US", 
            "Hehe, I caught you being lazy! Time to study~", "📚", MessageTone.PLAYFUL)
    )
)

// 多语言管理器
class MultiLanguageReminderManager {
    fun getReminderMessage(type: ReminderType, language: String = "zh-CN"): ReminderMessage {
        val messages = when (language) {
            "zh-CN" -> chineseReminderMessages[type] ?: emptyList()
            "en-US" -> englishReminderMessages[type] ?: emptyList()
            else -> chineseReminderMessages[type] ?: emptyList()
        }
        return messages.random()
    }
    
    fun getAvailableLanguages(): List<String> = listOf("zh-CN", "en-US")
}
```

#### 4.5 AI对话功能

**💭 对话界面设计**
```kotlin
@Composable
fun ChatWindow(
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 400.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF0F5),
                        Color(0xFFFFE4E1)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        // 标题栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 智能助理头像
                AsyncImage(
                    model = R.drawable.assistant_avatar,
                    contentDescription = "YanYan",
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "YanYan 智能助手",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF4A4A4A)
                )
            }
            
            // 关闭按钮
            IconButton(onClick = onClose) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "关闭",
                    tint = Color(0xFF666666)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 消息列表
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { message ->
                ChatBubble(message = message)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 输入框
        ChatInput(
            onSendMessage = onSendMessage
        )
    }
}
```

**🎤 多模态输入支持**
```kotlin
@Composable
fun ChatInput(
    onSendMessage: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 文本输入框
        TextField(
            value = message,
            onValueChange = { message = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("输入问题...", color = Color.Gray) },
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                backgroundColor = Color.Transparent
            ),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // 语音输入按钮
        IconButton(
            onClick = { 
                isRecording = !isRecording
                if (isRecording) startVoiceRecording()
                else stopVoiceRecording()
            }
        ) {
            Icon(
                if (isRecording) Icons.Default.Mic else Icons.Default.MicNone,
                contentDescription = "语音输入",
                tint = if (isRecording) Color.Red else Color(0xFF666666)
            )
        }
        
        // 拍照按钮
        IconButton(
            onClick = { openCamera() }
        ) {
            Icon(
                Icons.Default.CameraAlt,
                contentDescription = "拍照识别",
                tint = Color(0xFF666666)
            )
        }
        
        // 发送按钮
        IconButton(
            onClick = { 
                if (message.isNotBlank()) {
                    onSendMessage(message)
                    message = ""
                }
            },
            enabled = message.isNotBlank()
        ) {
            Icon(
                Icons.Default.Send,
                contentDescription = "发送",
                tint = if (message.isNotBlank()) Color(0xFFFF69B4) else Color.Gray
            )
        }
    }
}
```

#### 4.6 技术实现

**🏗️ 智能助理组件**
```kotlin
@Composable
fun SmartAssistant(
    state: AssistantState,
    position: Offset,
    onAssistantClick: () -> Unit,
    onPositionChange: (Offset) -> Unit
) {
    val animatedOffset by animateFloatAsState(
        targetValue = if (state == AssistantState.FLOATING) 8f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Box(
        modifier = Modifier
            .offset(
                x = position.x.dp,
                y = (position.y + animatedOffset).dp
            )
            .size(64.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFB6C1),
                        Color(0xFFFF69B4)
                    )
                ),
                shape = CircleShape
            )
            .clickable { onAssistantClick() }
            .draggable(
                state = rememberDraggableState { delta ->
                    onPositionChange(position + delta)
                },
                orientation = Orientation.Vertical
            )
    ) {
        // 智能助理头像
        AsyncImage(
            model = when (state) {
                AssistantState.SPEAKING -> R.drawable.assistant_speaking
                AssistantState.THINKING -> R.drawable.assistant_thinking
                else -> R.drawable.assistant_idle
            },
            contentDescription = "智能助理",
            modifier = Modifier
                .size(56.dp)
                .align(Alignment.Center)
        )
        
        // 状态指示器
        if (state == AssistantState.WAVING) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color.Red, CircleShape)
                    .align(Alignment.TopEnd)
            )
        }
    }
}
```

**🎯 智能对话服务（独立Service层）**
```kotlin
// AI服务抽象接口
interface AIConversationService {
    suspend fun processMessage(message: String): AIResponse
    suspend fun processImage(imageBitmap: Bitmap): AIResponse
    suspend fun processVoice(audioData: ByteArray): AIResponse
    fun speakMessage(message: String)
    fun setLanguage(language: String)
}

// OpenAI实现
class OpenAIConversationService @Inject constructor(
    private val openAIClient: OpenAIClient,
    private val ttsManager: TTSManager,
    private val languageManager: MultiLanguageReminderManager
) : AIConversationService {
    
    override suspend fun processMessage(message: String): AIResponse {
        return try {
            val response = openAIClient.chat(message)
            AIResponse(
                content = response.content,
                type = MessageType.TEXT,
                timestamp = System.currentTimeMillis(),
                provider = "OpenAI"
            )
        } catch (e: Exception) {
            val errorMessage = languageManager.getReminderMessage(
                ReminderType.ERROR, 
                languageManager.getCurrentLanguage()
            )
            AIResponse(
                content = errorMessage.message,
                type = MessageType.ERROR,
                timestamp = System.currentTimeMillis(),
                provider = "OpenAI"
            )
        }
    }
    
    override suspend fun processImage(imageBitmap: Bitmap): AIResponse {
        return try {
            val imageDescription = recognizeImage(imageBitmap)
            val response = openAIClient.analyzeImage(imageDescription)
            AIResponse(
                content = response.content,
                type = MessageType.IMAGE_ANALYSIS,
                timestamp = System.currentTimeMillis(),
                provider = "OpenAI"
            )
        } catch (e: Exception) {
            val errorMessage = languageManager.getReminderMessage(
                ReminderType.IMAGE_ERROR, 
                languageManager.getCurrentLanguage()
            )
            AIResponse(
                content = errorMessage.message,
                type = MessageType.ERROR,
                timestamp = System.currentTimeMillis(),
                provider = "OpenAI"
            )
        }
    }
    
    override fun speakMessage(message: String) {
        ttsManager.speak(message)
    }
    
    override fun setLanguage(language: String) {
        languageManager.setCurrentLanguage(language)
        ttsManager.setLanguage(language)
    }
}

// Gemini实现
class GeminiConversationService @Inject constructor(
    private val geminiClient: GeminiClient,
    private val ttsManager: TTSManager,
    private val languageManager: MultiLanguageReminderManager
) : AIConversationService {
    // 类似实现...
}

// AI服务工厂
@Singleton
class AIServiceFactory @Inject constructor(
    private val openAIService: OpenAIConversationService,
    private val geminiService: GeminiConversationService
) {
    fun getService(provider: String): AIConversationService {
        return when (provider) {
            "OpenAI" -> openAIService
            "Gemini" -> geminiService
            else -> openAIService
        }
    }
}

data class AIResponse(
    val content: String,
    val type: MessageType,
    val timestamp: Long,
    val provider: String
)

enum class MessageType {
    TEXT,
    IMAGE_ANALYSIS,
    VOICE,
    ERROR
}
```

#### 4.7 智能助理状态管理

**🔄 状态机设计**
```kotlin
class AssistantStateManager {
    private var currentState = AssistantState.IDLE
    private val stateListeners = mutableListOf<(AssistantState) -> Unit>()
    
    fun updateState(newState: AssistantState) {
        if (currentState != newState) {
            currentState = newState
            stateListeners.forEach { it(newState) }
        }
    }
    
    fun addStateListener(listener: (AssistantState) -> Unit) {
        stateListeners.add(listener)
    }
    
    fun checkAndUpdateState() {
        when {
            isUserInactive() -> updateState(AssistantState.FLOATING)
            hasReminderToShow() -> updateState(AssistantState.WAVING)
            isProcessingAI() -> updateState(AssistantState.THINKING)
            else -> updateState(AssistantState.IDLE)
        }
    }
    
    private fun isUserInactive(): Boolean {
        return System.currentTimeMillis() - lastUserActivity > 30000 // 30秒无活动
    }
    
    private fun hasReminderToShow(): Boolean {
        return SmartReminderTrigger().checkReminderConditions().isNotEmpty()
    }
    
    private fun isProcessingAI(): Boolean {
        return AIConversationService().isProcessing
    }
}
```

#### 4.8 用户体验优化

**🎨 视觉反馈**
- 智能助理状态变化时的颜色渐变
- 点击时的缩放动画
- 拖拽时的阴影变化
- 对话窗口的弹性动画

**🔊 音效设计**
- 点击智能助理：轻柔的"叮"声
- 显示对话窗口：上升音效
- 隐藏对话窗口：下降音效
- AI回复：打字机音效

**⚡ 性能优化**
- 智能助理使用轻量级动画
- 对话窗口懒加载
- 图片缓存机制
- 语音识别异步处理

#### 4.9 个性化设置

**🎭 智能助理外观**
```kotlin
data class AssistantAppearance(
    val avatarStyle: AvatarStyle,      // 头像风格
    val colorTheme: ColorTheme,        // 颜色主题
    val animationSpeed: AnimationSpeed, // 动画速度
    val voiceType: VoiceType          // 语音类型
)

enum class AvatarStyle {
    PANDA,      // 熊猫
    CAT,        // 小猫
    RABBIT,     // 兔子
    FOX         // 狐狸
}

enum class VoiceType {
    CUTE_FEMALE,    // 可爱女声
    GENTLE_MALE,    // 温柔男声
    CHILD_LIKE      // 童声
}
```

**⚙️ 智能设置**
- 提醒频率设置
- 娱乐时间阈值
- 学习目标设定
- 个性化回复风格

---

## 🎯 智能模块使用场景

### 场景1: 学习中的即时答疑
```
用户在学习板块遇到问题 → 点击右下角智能助理 → 对话窗口弹出 → 
输入问题 → AI回复 → 收藏有用答案 → 点击外部关闭窗口
```

### 场景2: 娱乐时间监控
```
用户在娱乐板块观看视频 → 超过30分钟 → 智能助理开始挥手 → 
点击助理 → 弹出提醒"主人～已经玩了很久啦" → 语音播报 → 
建议返回学习 → 用户确认后关闭
```

### 场景3: 拍照解题
```
用户遇到数学题 → 点击智能助理 → 对话窗口弹出 → 
点击拍照按钮 → 拍照题目 → AI识别并解答 → 
显示解题步骤 → 用户收藏答案
```

### 场景4: 语音问答
```
用户不方便打字 → 点击智能助理 → 长按语音按钮 → 
说话提问 → 语音转文字 → AI回复 → 语音播报答案
```

---

## 📱 实现优先级

### Phase 1: 基础智能助理 (2周)
- ✅ 智能助理卡通形象
- ✅ 边界浮动动画
- ✅ 点击交互
- ✅ 基础状态管理

### Phase 2: 对话窗口 (2周)
- ✅ 分屏叠屏UI
- ✅ 动画过渡效果
- ✅ 基础对话功能
- ✅ 文本输入输出

### Phase 3: 多模态交互 (2周)
- ✅ 语音输入
- ✅ 图片识别
- ✅ TTS语音播报
- ✅ 智能提醒系统

### Phase 4: 优化完善 (1周)
- ✅ 个性化设置
- ✅ 性能优化
- ✅ 用户体验优化
- ✅ 错误处理

---

## 🎯 架构优化总结

### 1. 架构层面优化
- **依赖方向图**：明确了Presentation → Domain → Data的依赖流向
- **模块交互点**：AI ↔ Fun（娱乐时长监控）、Plan ↔ AI（任务提醒）、Study ↔ AI（学习答疑）
- **AI模块独立化**：Service层抽象，支持OpenAI/Gemini等不同API提供商
- **数据协调**：UseCase负责协调多源数据，Repository统一数据访问接口

### 2. 功能设计优化
- **学习板块**：离线缓存控制、最近学习快捷入口、缓存管理
- **规划板块**：心流模式、复习提醒（间隔重复算法）、数据导出
- **娱乐板块**：ExoPlayer分页加载、自适应清晰度、预加载机制
- **智能模块**：多语言提示库、独立Service层、AI提供商切换

### 3. 技术实现亮点
- **多语言支持**：结构化提示库，支持中英文切换
- **性能优化**：分页加载、缓存管理、内存控制
- **用户体验**：心流模式、智能提醒、个性化设置
- **可扩展性**：AI服务抽象、模块化设计、插件化架构

这个智能助理设计让YANLAB应用更加生动有趣，用户可以在任何页面随时获得AI帮助，同时保持界面的简洁性。智能助理就像一个贴心的学习伙伴，始终陪伴在用户身边！

---

## 🧭 底部导航设计

```
┌─────────────────────────────────┐
│                                  │
│        [主内容区域]               │
│                                  │
└─────────────────────────────────┘
┌─────────────────────────────────┐
│  📚      📅      🏠      🎮     🤖│
│  学习    规划    首页    娱乐   AI│
└─────────────────────────────────┘
```

**导航特点**:
- 圆润大图标
- 选中时有弹跳动画
- 渐变色指示器
- 中间"首页"图标更大（凸起效果）

---

## 🎭 交互设计细节

### 1. 页面过渡动画
```kotlin
// 使用Compose动画
- 页面切换：渐变 + 轻微位移
- 卡片点击：缩放 + 淡入
- 列表滚动：流畅的惯性滚动
- 下拉刷新：可爱的加载动画（Lottie）
```

### 2. 手势交互
- **左右滑动**: 切换Tab或页面
- **下拉刷新**: 刷新内容
- **长按**: 快捷操作菜单
- **双击**: 点赞或快速操作
- **捏合**: 缩放图片或视频

### 3. 反馈设计
- **点击反馈**: 轻微震动 + 颜色变化
- **成功操作**: 可爱的成功动画 + 提示音
- **错误提示**: 温柔的错误提示（不要吓到用户）

---

## 📊 数据库设计

### Room Database Schema
```kotlin
@Database(
    entities = [
        Course::class,
        Article::class,
        Task::class,
        FocusSession::class,
        FunVideo::class,
        AIChat::class,
        User::class
    ],
    version = 1
)
abstract class YANLABDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun funDao(): FunDao
    abstract fun aiDao(): AIDao
    abstract fun userDao(): UserDao
}
```

---

## 🎯 用户流程设计

### 首次启动流程
```
1. 欢迎页（可爱动画）
   ↓
2. 权限申请（通知、存储等）
   ↓
3. 个性化设置
   - 选择学校/专业
   - 设置每日学习目标
   - 选择提醒音色
   - 自定义主题色
   ↓
4. 进入主界面
```

### 典型使用场景

**场景1: 早晨计划**
```
用户打开App → 规划板块 → 创建今日任务 → 设置优先级 → 开始第一个番茄钟
```

**场景2: 学习过程**
```
用户点击学习板块 → 选择课程 → 观看视频 → 记笔记 → 收藏重点 → 完成任务打卡
```

**场景3: 娱乐放松**
```
完成学习任务 → 进入娱乐板块 → 观看趣味视频 → 超时提醒 → 返回学习状态
```

**场景4: AI答疑**
```
遇到问题 → 打开AI板块 → 输入问题/拍照 → 获得解答 → 收藏答案
```

---

## 🔔 推送通知设计

### 通知类型
1. **任务提醒**: "距离'完成作业'还有30分钟哦～"
2. **学习鼓励**: "今天已经学习了2小时，真棒！🎉"
3. **娱乐提醒**: "已经玩了很久啦，该学习了～"
4. **每日总结**: "今天完成了5个任务，专注了3小时！"
5. **成就解锁**: "恭喜解锁'学习达人'徽章！✨"

---

## 🎨 首页设计（Home）

```
┌─────────────────────────────────┐
│  👋 早上好，[用户名]！             │
│  今天也要加油哦～                 │
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━   │
│  📊 今日概览                      │
│  ┌──────┐ ┌──────┐ ┌──────┐   │
│  │ 🎯 5  │ │ ⏱️ 2h │ │ ⭐ 87 │   │
│  │ 任务  │ │ 专注  │ │ 成就  │   │
│  └──────┘ └──────┘ └──────┘   │
│                                  │
│  🔥 快捷入口                      │
│  ┌──────────┐ ┌──────────┐     │
│  │ 📚 继续学习│ │ ⏰ 开始专注│     │
│  └──────────┘ └──────────┘     │
│                                  │
│  📅 今日任务预览                  │
│  ☑ 完成数据结构作业               │
│  ○ 阅读论文3篇                    │
│                                  │
│  💡 每日一句                      │
│  "学习不是填满篮子，而是点燃火焰" │
└─────────────────────────────────┘
```

---

## 🚀 开发路线图

### Phase 1: 基础框架（2-3周）
- ✅ 项目架构搭建
- ✅ UI主题和设计系统
- ✅ 底部导航和页面框架
- ✅ 基础数据库设计

### Phase 2: 核心功能（4-6周）
- 📚 学习板块开发
  - 课程列表和详情
  - 资讯展示
  - 搜索功能
- 📅 规划板块开发
  - 任务管理
  - 番茄钟计时器
  - 数据统计

### Phase 3: 扩展功能（3-4周）
- 🎮 娱乐板块开发
  - 视频播放
  - 时间监控
- 🤖 智能板块开发
  - 智能提醒系统
  - AI答疑接入

### Phase 4: 优化完善（2-3周）
- 🎨 UI/UX优化
- 🐛 Bug修复
- ⚡ 性能优化
- 🔒 安全加固

### Phase 5: 测试发布（1-2周）
- 🧪 内测
- 📱 上线准备
- 📝 用户文档

---

## 🎁 特色功能亮点

### 1. 虚拟学习伙伴
- 可爱的吉祥物形象（可自定义）
- 根据用户状态变化表情
- 陪伴式的互动体验

### 2. 成就系统
```
- 🌱 新手上路: 完成第一个任务
- 📚 学习达人: 连续学习7天
- ⏰ 专注大师: 累计专注100小时
- 🎯 目标完成者: 完成100个任务
- 🌟 全能学霸: 解锁所有徽章
```

### 3. 社交功能（可选）
- 学习小组
- 好友PK学习时长
- 分享学习成果

### 4. 个性化推荐
- 基于学习历史推荐课程
- 智能调整学习计划
- 个性化娱乐内容

---

## 📐 技术细节补充

### 1. 自定义Compose主题
```kotlin
@Composable
fun YANLABTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = lightColorScheme(
        primary = Color(0xFFFF69B4),      // 粉色
        secondary = Color(0xFFFFD700),    // 黄色
        tertiary = Color(0xFF87CEEB),     // 蓝色
        background = Color(0xFFFFF9F5),   // 温暖白
        surface = Color(0xFFFFFFFF),
        onPrimary = Color.White,
        onSecondary = Color(0xFF4A4A4A),
        onBackground = Color(0xFF4A4A4A)
    )
    
    val shapes = Shapes(
        small = RoundedCornerShape(16.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(24.dp)
    )
    
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = shapes,
        typography = Typography,
        content = content
    )
}
```

### 2. 流动感动画示例
```kotlin
@Composable
fun FloatingCard(
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Card(
        modifier = Modifier.offset(y = offsetY.dp),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        content()
    }
}
```

### 3. 智能提醒WorkManager
```kotlin
class ReminderWorker(context: Context, params: WorkerParameters) 
    : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        val funTime = getFunTimeToday()
        val threshold = getThresholdSetting()
        
        if (funTime > threshold) {
            showReminderNotification()
            speakReminder()
        }
        
        return Result.success()
    }
}
```

---

## 📱 适配说明

### 屏幕适配
- 支持手机（5.5" - 7"）
- 支持平板（可选）
- 横竖屏自适应

### Android版本
- minSdk: 24 (Android 7.0)
- targetSdk: 36 (最新版本)
- 向下兼容处理

---

## 🔐 隐私和安全

### 数据保护
- 本地数据加密
- 用户隐私协议
- 可选云端备份

### 权限申请
- 存储权限（保存资源）
- 通知权限（提醒）
- 麦克风权限（语音输入）
- 相机权限（拍照答疑）

---

## 📈 后续扩展方向

1. **多平台支持**: iOS版本、Web版本
2. **云同步**: 多设备数据同步
3. **AI升级**: 更智能的学习建议
4. **社区功能**: 学习社区、知识分享
5. **付费功能**: 高级课程、专业答疑
6. **硬件集成**: 智能手环、智能音箱联动

---

## 📞 技术支持和反馈

- 应用内反馈入口
- 意见建议收集
- Bug报告系统
- 用户帮助中心

---

**文档版本**: v1.0  
**最后更新**: 2025-10-19  
**负责人**: YANLAB开发团队

---

## ⚙️ 设置模块（Settings）

### 1. 顶部右上角入口设计
```
所有主页面右上角都显示“设置”图标按钮：
- 图标：圆角齿轮（可爱风，24dp），颜色为主题蓝/粉动态着色
- 点击反馈：轻微缩放 + 阴影 + 轻音效
- 可见性：滚动时保持（使用TopAppBar固定或LargeTopAppBar折叠时保留Action）
```

**导航规范**：
- 从任何页面点击右上角齿轮 → `SettingsHome`（设置首页）
- 返回行为：从设置内返回，回到来源页面，保持来源页面状态

### 2. 信息架构（IA）
```
SettingsHome
├─ 账号与安全
│  ├─ 切换账号
│  ├─ 退出账号
│  └─ 重置密码
├─ 个人资料
│  ├─ 头像设置
│  ├─ 昵称
│  └─ 资料卡设置（学校/年级/专业/签名）
├─ 隐私设置
│  ├─ 数据与权限（相机/麦克风/通知）
│  ├─ 可见性（资料公开范围）
│  └─ 数据导出与删除（账号注销）
└─ 通用设置
   ├─ 主题（粉/黄/蓝、深浅色、动态色）
   ├─ 语言
   ├─ 播放与下载（视频默认清晰度、仅Wi‑Fi下载）
   ├─ 通知（学习/计划/娱乐提醒类别与频率）
   └─ 关于与反馈（版本、开源许可、意见反馈）
```

### 3. 设置首页（SettingsHome）UI
```
┌─────────────────────────────────┐
│  ⚙️ 设置                         │  （顶部AppBar，右侧关闭/返回）
│  ━━━━━━━━━━━━━━━━━━━━━━━━━━   │
│  [分组卡片：账号与安全]           │ （卡片圆角24dp，毛玻璃/淡渐变）
│   • 切换账号   • 退出账号  • 重置密码
│
│  [分组卡片：个人资料]
│   • 头像设置   • 昵称   • 资料卡设置
│
│  [分组卡片：隐私设置]
│   • 数据与权限 • 可见性  • 数据导出与删除
│
│  [分组卡片：通用设置]
│   • 主题  • 语言  • 播放与下载  • 通知  • 关于与反馈
└─────────────────────────────────┘
```

### 4. 关键子页面与交互

#### 4.1 账号与安全
- **切换账号**：
  - 展示最近登录过的账号列表（头像+昵称+学校），支持添加新账号；
  - 切换时校验本地未同步数据，提示是否先同步；
  - 支持一键注销当前并登录新账号（保留上一个账号本地缓存隔离）。
- **退出账号**：
  - 弹出二次确认（说明影响：不删除本地离线资源，可在登录后恢复）；
  - 可选“清除本地数据”（课程缓存、历史记录、AI聊天记录）。
- **重置密码**：
  - 通过邮箱/手机号验证码；
  - 强密码校验（长度≥8，包含大小写/数字/符号），强度指示条；
  - 成功后强制重新登录所有设备。

#### 4.2 个人资料
- **头像设置**：
  - 选择：拍照/相册/内置可爱头像（熊猫/猫咪/狐狸等）
  - 裁剪与圆角预览（正方形→圆形56dp显示）
  - 上传前本地压缩与模糊hash生成（隐私防滥用）
- **昵称**：
  - 实时重复校验、敏感词过滤、长度限制（2-16字符）
  - 保存成功后全局广播刷新
- **资料卡设置**：
  - 字段：学校、年级、专业、签名、兴趣标签（最多8个）
  - 可见性：公开/仅好友/仅自己（跟随隐私设置）

#### 4.3 隐私设置
- **数据与权限**：相机/麦克风/存储/通知的启用状态与跳转系统设置；
- **可见性**：
  - 个人资料可见范围（公开/好友/私密）
  - 学习时长与计划完成率是否对外展示；
- **数据导出与删除**：
  - 一键导出JSON（课程进度、计划、AI历史）
  - 账号注销流程（冷静期+邮箱确认+不可逆说明）。

#### 4.4 通用设置
- **主题**：粉/黄/蓝主题一键切换、跟随系统深浅色、动态色；
- **语言**：中文（简体）/英文；
- **播放与下载**：默认清晰度、蜂窝网络播放提示、仅Wi‑Fi下载；
- **通知**：学习/计划/娱乐/AI提醒四大类，细分频率与静音时段；
- **关于与反馈**：版本号、检查更新、开源许可、问题反馈表单。

### 5. Compose 原型（示意）
```kotlin
@Composable
fun SettingsHomeScreen(
    onNavigate: (SettingsRoute) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFFF9F5)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SettingsGroupCard(title = "账号与安全", actions = listOf(
            SettingsItem("切换账号") { onNavigate(SettingsRoute.SwitchAccount) },
            SettingsItem("退出账号") { onNavigate(SettingsRoute.Logout) },
            SettingsItem("重置密码") { onNavigate(SettingsRoute.ResetPassword) },
        )) }
        item { SettingsGroupCard(title = "个人资料", actions = listOf(
            SettingsItem("头像设置") { onNavigate(SettingsRoute.Avatar) },
            SettingsItem("昵称") { onNavigate(SettingsRoute.Nickname) },
            SettingsItem("资料卡设置") { onNavigate(SettingsRoute.ProfileCard) },
        )) }
        item { SettingsGroupCard(title = "隐私设置", actions = listOf(
            SettingsItem("数据与权限") { onNavigate(SettingsRoute.PrivacyPermissions) },
            SettingsItem("可见性") { onNavigate(SettingsRoute.Visibility) },
            SettingsItem("数据导出与删除") { onNavigate(SettingsRoute.DataExportDelete) },
        )) }
        item { SettingsGroupCard(title = "通用设置", actions = listOf(
            SettingsItem("主题") { onNavigate(SettingsRoute.Theme) },
            SettingsItem("语言") { onNavigate(SettingsRoute.Language) },
            SettingsItem("播放与下载") { onNavigate(SettingsRoute.PlayAndDownload) },
            SettingsItem("通知") { onNavigate(SettingsRoute.Notifications) },
            SettingsItem("关于与反馈") { onNavigate(SettingsRoute.AboutAndFeedback) },
        )) }
    }
}

enum class SettingsRoute {
    SwitchAccount, Logout, ResetPassword,
    Avatar, Nickname, ProfileCard,
    PrivacyPermissions, Visibility, DataExportDelete,
    Theme, Language, PlayAndDownload, Notifications, AboutAndFeedback
}
```

### 6. 数据模型（简化）
```kotlin
data class UserProfile(
    val userId: String,
    val nickname: String,
    val avatarUrl: String?,
    val school: String?,
    val grade: String?,
    val major: String?,
    val signature: String?,
    val tags: List<String> = emptyList(),
    val visibility: Visibility = Visibility.Private
)

enum class Visibility { Public, FriendsOnly, Private }

data class AppPreferences(
    val theme: Theme = Theme.Pink,
    val darkMode: Boolean = false,
    val language: String = "zh-CN",
    val defaultQuality: String = "Auto",
    val wifiOnlyDownload: Boolean = true,
    val notifications: NotificationPref = NotificationPref()
)

data class NotificationPref(
    val study: Boolean = true,
    val plan: Boolean = true,
    val funReminders: Boolean = true,
    val ai: Boolean = true,
    val quietHours: Pair<String,String>? = null // 22:00-08:00
)

enum class Theme { Pink, Yellow, Blue, System }
```

### 7. 安全与隐私
- 账号操作（切换/退出/重置）全部走安全通道：
  - 强制二次确认、设备校验、风控限制（异常地点/设备提醒）。
- 敏感数据最小化：
  - 头像通过签名URL直传云端；
  - 本地仅存不可逆摘要与小图预览；
- 隐私与合规：
  - 首启隐私政策同意；
  - 数据导出与删除流程透明可追溯；
- 容错与回滚：
  - 设置修改失败时回滚并提示；
  - 大改项（主题/语言）提供“撤销更改”。

### 8. 可用性与无障碍
- 所有操作支持 TalkBack 标签；
- 重要按钮命中面积 ≥ 48dp；
- 高对比度与动态字体支持；
- 关键操作提供文字+图标双通道提示。

### 9. 性能与实现要点
- 设置页面按需加载，各子页面使用懒加载与Diff；
- 主题/语言切换采用单一状态源（App-level ViewModel + DataStore）；
- 返回原页保持滚动/输入状态；
- 导航使用Navigation Component单Activity路由。

---

## 🚀 快速开始指南

### 1. 项目导入
```bash
# 克隆项目（如果使用版本控制）
git clone <repository-url>

# 使用Android Studio打开项目
# File -> Open -> 选择 YANLAB 目录
```

### 2. 环境要求
- **Android Studio**: Hedgehog | 2023.1.1 或更高版本
- **JDK**: Java 11
- **Android SDK**: 
  - Compile SDK: 36
  - Min SDK: 24
  - Target SDK: 36
- **Gradle**: 8.13.0
- **Kotlin**: 2.0.21

### 3. 构建项目
```bash
# 同步Gradle依赖
./gradlew build

# 运行应用（Debug版本）
./gradlew installDebug

# 运行测试
./gradlew test
```

### 4. 项目配置文件说明

**重要**：Android 项目包含多个构建文件，理解它们的区别很重要：

```
YANLAB/
├── build.gradle.kts          # 🔴 项目级配置（配置插件版本，apply false）
├── settings.gradle.kts       # 项目设置（声明模块）
├── gradle/
│   └── libs.versions.toml    # 📦 依赖版本管理（统一管理版本号）
├── app/
│   ├── build.gradle.kts      # 🔵 应用模块配置（应用插件，添加依赖）
│   ├── proguard-rules.pro    # 混淆规则
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/yanlab/app/
│       │   └── res/
│       ├── test/             # 单元测试
│       └── androidTest/      # UI测试
└── local.properties          # 本地SDK路径（不纳入版本控制）
```

**配置文件关系说明**：
- 🔴 **根目录 `build.gradle.kts`**：
  - 作用：声明项目级插件版本
  - 特点：插件使用 `apply false`，表示声明但不在此应用
  - 示例：`alias(libs.plugins.hilt) apply false`

- 🔵 **`app/build.gradle.kts`**：
  - 作用：应用模块的具体配置
  - 特点：应用插件并添加依赖
  - 示例：`alias(libs.plugins.hilt)` （不带 apply false）

- 📦 **`gradle/libs.versions.toml`**：
  - 作用：集中管理所有依赖和插件的版本号
  - 优点：版本统一，易于维护

### 5. 当前可运行的功能
- ✅ 基础应用启动
- ✅ Hello Android示例界面（MainActivity）
- ✅ Material Design 3主题系统（默认紫色主题）
- ⚠️ 其他业务功能尚未实现

### 6. 当前文件实现状态

#### ✅ 已实现且有内容的文件
```
app/src/main/
├── AndroidManifest.xml                     [已配置基础Activity]
├── java/com/yanlab/app/
│   ├── MainActivity.kt                     [基础Compose界面]
│   └── ui/theme/
│       ├── Color.kt                        [默认紫色配色]
│       ├── Theme.kt                        [MD3主题配置]
│       └── Type.kt                         [字体排版]
└── res/
    ├── values/
    │   ├── strings.xml                     [应用名称等字符串]
    │   ├── colors.xml                      [基础颜色]
    │   └── themes.xml                      [主题样式]
    └── drawable/                           [应用图标资源]
```

#### 📁 已创建但为空的目录
```
app/src/main/java/com/yanlab/app/
├── data/
│   ├── local/          [待实现：Room数据库]
│   ├── remote/         [待实现：Retrofit API]
│   ├── repository/     [待实现：数据仓库]
│   └── model/          [待实现：数据模型]
├── domain/
│   ├── entity/         [待实现：领域实体]
│   └── usecase/        [待实现：业务用例]
├── presentation/
│   ├── study/          [待实现：学习模块UI]
│   ├── plan/           [待实现：规划模块UI]
│   ├── fun/            [待实现：娱乐模块UI]
│   ├── ai/             [待实现：AI助理UI]
│   ├── main/           [待实现：主导航UI]
│   └── common/         [待实现：通用组件]
└── utils/              [待实现：工具类]
```

#### 📝 MainActivity.kt 当前内容
```kotlin
package com.yanlab.app

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YANLABTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
```

---

## 📋 下一步开发计划

### 第一阶段：核心架构搭建（优先级：高）

#### 1.1 依赖注入 - Hilt配置
**预计时间**: 1-2天
- [ ] 在 `libs.versions.toml` 添加Hilt依赖
- [ ] 在 `build.gradle.kts` 应用Hilt插件
- [ ] 创建 `YANLABApplication` 类并添加 `@HiltAndroidApp`
- [ ] 在 `AndroidManifest.xml` 注册Application类
- [ ] 创建基础Module配置（AppModule, DatabaseModule, NetworkModule）

**相关文件**:
```
gradle/libs.versions.toml
app/build.gradle.kts
app/src/main/java/com/yanlab/app/YANLABApplication.kt (新建)
app/src/main/java/com/yanlab/app/di/ (新建目录)
```

#### 1.2 导航系统 - Navigation Component
**预计时间**: 2-3天
- [ ] 添加Navigation Compose依赖
- [ ] 设计导航图结构（Study, Plan, Fun, AI, Settings）
- [ ] 实现底部导航栏（BottomNavigationBar）
- [ ] 创建各模块的导航路由定义
- [ ] 实现主界面导航容器

**相关文件**:
```
app/src/main/java/com/yanlab/app/presentation/main/MainScreen.kt (新建)
app/src/main/java/com/yanlab/app/presentation/main/Navigation.kt (新建)
app/src/main/java/com/yanlab/app/presentation/main/BottomNavigation.kt (新建)
```

#### 1.3 数据库层 - Room Database
**预计时间**: 3-4天
- [ ] 添加Room依赖
- [ ] 定义核心实体（User, Course, Task, FocusSession, AIChat）
- [ ] 创建DAO接口
- [ ] 配置Database类
- [ ] 实现数据库迁移策略

**相关文件**:
```
app/src/main/java/com/yanlab/app/data/local/YANLABDatabase.kt (新建)
app/src/main/java/com/yanlab/app/data/local/dao/ (新建目录)
app/src/main/java/com/yanlab/app/data/local/entity/ (新建目录)
```

#### 1.4 网络层 - Retrofit
**预计时间**: 2-3天
- [ ] 添加Retrofit和OkHttp依赖
- [ ] 配置网络拦截器（日志、认证、错误处理）
- [ ] 定义API接口
- [ ] 实现网络状态监听
- [ ] 配置序列化（kotlinx.serialization）

**相关文件**:
```
app/src/main/java/com/yanlab/app/data/remote/api/ (新建目录)
app/src/main/java/com/yanlab/app/data/remote/interceptor/ (新建目录)
app/src/main/java/com/yanlab/app/data/remote/model/ (新建目录)
```

### 第二阶段：UI主题系统优化（优先级：中）

#### 2.1 主题颜色调整
**预计时间**: 1天
- [ ] 更新 `Color.kt` 为可爱风粉色主题
- [ ] 实现多主题切换支持（粉/黄/蓝）
- [ ] 配置深色模式颜色
- [ ] 测试动态颜色支持

**相关文件**:
```
app/src/main/java/com/yanlab/app/ui/theme/Color.kt
app/src/main/java/com/yanlab/app/ui/theme/Theme.kt
```

#### 2.2 通用UI组件库
**预计时间**: 3-4天
- [ ] 创建通用按钮组件（圆角、渐变）
- [ ] 创建卡片组件（毛玻璃效果）
- [ ] 创建输入框组件
- [ ] 创建对话框组件
- [ ] 创建加载动画组件

**相关文件**:
```
app/src/main/java/com/yanlab/app/presentation/common/components/ (新建目录)
```

### 第三阶段：核心业务模块（优先级：高）

#### 3.1 学习板块 (Study)
**预计时间**: 1周
- [ ] 课程列表界面
- [ ] 课程详情界面
- [ ] 视频播放器集成（ExoPlayer）
- [ ] 学习进度追踪
- [ ] 笔记功能

#### 3.2 规划板块 (Plan)
**预计时间**: 1周
- [ ] 日历视图
- [ ] 任务列表
- [ ] 任务创建/编辑
- [ ] 番茄钟功能
- [ ] 统计报表

#### 3.3 娱乐板块 (Fun)
**预计时间**: 5天
- [ ] 娱乐内容列表
- [ ] 内容播放
- [ ] 时长监控
- [ ] 娱乐提醒

#### 3.4 AI智能助理 (AI)
**预计时间**: 1-2周
- [ ] 对话界面
- [ ] AI API集成（OpenAI/Gemini）
- [ ] 语音合成（TTS）
- [ ] 智能提醒引擎
- [ ] 学习助手功能

### 第四阶段：完善与优化（优先级：中）

#### 4.1 用户系统
**预计时间**: 1周
- [ ] 登录/注册
- [ ] 个人资料管理
- [ ] 设置页面完善
- [ ] 数据同步

#### 4.2 性能优化
**预计时间**: 3-5天
- [ ] 图片加载优化（Coil）
- [ ] 内存泄漏检测（LeakCanary）
- [ ] 启动速度优化
- [ ] 列表性能优化

#### 4.3 安全加固
**预计时间**: 3-4天
- [ ] 启用ProGuard/R8混淆
- [ ] 数据库加密
- [ ] 网络证书固定
- [ ] 敏感数据加密

### 第五阶段：测试与发布（优先级：高）

#### 5.1 测试
**预计时间**: 1周
- [ ] 单元测试覆盖
- [ ] UI测试
- [ ] 性能测试
- [ ] 安全测试

#### 5.2 发布准备
**预计时间**: 2-3天
- [ ] Release签名配置
- [ ] 版本管理
- [ ] 发布文档
- [ ] 隐私政策

---

## 📞 项目维护信息

### 联系方式
- **项目负责人**: （待填写）
- **技术支持**: （待填写）
- **问题反馈**: （待填写）

### 文档更新记录
- **v1.1** - 2025年10月 - 根据实际项目结构调整设计文档，添加当前状态和开发计划
- **v1.0** - 初始版本 - 完整设计文档

### 相关资源
- **设计稿**: （待添加Figma链接）
- **API文档**: （待添加）
- **测试环境**: （待配置）
- **生产环境**: （待配置）

---

**📝 文档最后更新**: 2025年10月23日  
**📦 项目版本**: 1.0 (初始化阶段)  
**📍 项目状态**: 🟡 开发中 - 架构搭建阶段

---

## 📝 文档调整详情（v1.1）

### 本次调整内容概览

#### 1. 项目信息完善
- ✅ 添加了准确的包名：`com.yanlab.app`
- ✅ 添加了完整的项目配置信息（SDK版本、构建工具版本等）
- ✅ 添加了文档导航目录，方便快速定位

#### 2. 开发进度可视化
- ✅ 新增"当前开发进度总览"章节
  - 已完成项目（项目初始化、Gradle配置、目录结构等）
  - 待开发模块清单（7大类别，详细列表）
- ✅ 新增"当前文件实现状态"章节
  - 已实现且有内容的文件列表
  - 已创建但为空的目录列表
  - MainActivity.kt 当前代码展示

#### 3. 技术栈状态标注
- ✅ 标注了已集成的核心库（Compose、Material 3、Lifecycle等）
- ✅ 标注了待集成的核心库（Room、Retrofit、Hilt、Navigation等）
- ✅ 注明了当前使用的具体版本号

#### 4. 架构设计更新
- ✅ 更新了项目结构说明，反映实际目录层级
- ✅ 添加了目录状态标记：`[已创建，待实现]`、`[已实现基础]`
- ✅ 明确了包结构：`com.yanlab.app.*`

#### 5. UI主题系统说明
- ✅ 区分了"设计规范"和"当前实现"
- ✅ 说明了当前使用Material Design 3默认配色
- ✅ 标注了待调整为可爱风粉色主题的计划

#### 6. 安全配置现状
- ✅ 更新了ProGuard/R8配置状态（当前未启用）
- ✅ 提供了推荐配置（待实施）
- ✅ 添加了Compose相关的混淆保留规则

#### 7. 快速开始指南
- ✅ 新增完整的项目导入指南
- ✅ 新增环境要求说明
- ✅ 新增构建命令参考
- ✅ 新增项目配置文件说明
- ✅ 说明了当前可运行的功能范围

#### 8. 开发计划路线图
- ✅ 新增"下一步开发计划"章节
- ✅ 分为5个阶段，每个阶段包含：
  - 详细任务列表
  - 预计时间
  - 相关文件路径
- ✅ 按优先级标注（高、中、低）

#### 9. 项目维护信息
- ✅ 新增联系方式模板
- ✅ 新增文档更新记录
- ✅ 新增相关资源链接占位

### 调整原则

1. **准确性优先**: 所有信息都基于实际项目文件验证
2. **状态透明**: 清晰标注已实现/待实现状态
3. **易于导航**: 添加目录和状态标记
4. **开发友好**: 提供具体的文件路径和代码示例
5. **持续更新**: 建立文档版本记录机制

### 与原版本的主要差异

| 方面 | 原版本 (v1.0) | 当前版本 (v1.1) |
|------|--------------|----------------|
| 项目信息 | 理想化设计 | 反映实际状态 |
| 技术栈 | 全部列出 | 区分已集成/待集成 |
| 代码示例 | 通用示例 | 使用实际包名和结构 |
| 开发进度 | 无 | 详细进度总览 |
| 快速开始 | 无 | 完整入门指南 |
| 开发计划 | 无 | 5阶段路线图 |
| 文档导航 | 无 | 12章节目录索引 |

### 后续维护建议

1. **定期更新进度**: 每完成一个模块，更新"开发进度总览"
2. **同步代码变更**: 重大架构调整时同步更新文档
3. **补充实际案例**: 实现功能后，用实际代码替换示例
4. **版本记录**: 每次重大更新时增加版本号和更新日志
5. **团队协作**: 多人开发时，保持文档与代码一致性

---

**📚 文档版本**: v1.1  
**🔄 调整日期**: 2025年10月23日  
**👤 调整人**: AI Assistant  
**📝 调整内容**: 根据实际项目结构全面更新，添加进度跟踪和开发指南

