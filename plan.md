# YANLAB APP 开发计划

**项目名称**: YANLAB  
**制定日期**: 2025年10月23日  
**计划版本**: v1.0  
**预计总工期**: 8-10周

---

## 📋 目录

- [项目现状分析](#项目现状分析)
- [开发原则与规范](#开发原则与规范)
- [阶段零：前期准备](#阶段零前期准备-1-2天)
- [阶段一：核心架构搭建](#阶段一核心架构搭建-5-7天)
- [阶段二：UI主题系统](#阶段二ui主题系统-2-3天)
- [阶段三：通用组件库](#阶段三通用组件库-3-4天)
- [阶段四：主界面与导航](#阶段四主界面与导航-3-4天)
- [阶段五：学习板块](#阶段五学习板块-5-7天)
- [阶段六：规划板块](#阶段六规划板块-5-7天)
- [阶段七：娱乐板块](#阶段七娱乐板块-3-5天)
- [阶段八：AI智能助理](#阶段八ai智能助理-7-10天)
- [阶段九：用户系统](#阶段九用户系统-5-7天)
- [阶段十：性能优化](#阶段十性能优化-3-5天)
- [阶段十一：安全加固](#阶段十一安全加固-3-4天)
- [阶段十二：测试与发布](#阶段十二测试与发布-5-7天)
- [进度跟踪表](#进度跟踪表)

---

## 📊 项目现状分析

### ✅ 已完成项
1. 项目初始化（Android Studio项目创建）
2. Gradle配置（libs.versions.toml）
3. 目录结构搭建（Clean Architecture）
4. 基础主题配置（Color.kt, Theme.kt, Type.kt）
5. MainActivity基础实现

### 📦 当前技术栈
- **构建工具**: Gradle 8.13.0
- **Kotlin**: 2.0.21 (K2 编译器)
- **Java Runtime**: 21.0.8 (您的环境) / 推荐 17
- **Compose BOM**: 2024.09.00
- **目标SDK**: 36 (Android 14)
- **最低SDK**: 24 (Android 7.0)

### ⚠️ 待解决问题
1. 缺少依赖注入框架（Hilt）
2. 缺少导航系统（Navigation）
3. 缺少数据存储（Room、DataStore）
4. 缺少网络层（Retrofit、OkHttp）
5. 主题配色需要调整为可爱风粉色
6. 所有业务功能未实现

---

## 🎯 开发原则与规范

### 1. 代码规范
- **包命名**: 统一使用 `com.yanlab.app.*`
- **类命名**: 大驼峰命名法（PascalCase）
- **函数命名**: 小驼峰命名法（camelCase）
- **Composable函数**: 大驼峰命名，明确语义
- **资源命名**: 小写+下划线（snake_case）

### 2. 架构原则
- **单一职责**: 每个类只负责一项功能
- **依赖倒置**: 高层模块不依赖低层模块
- **接口隔离**: 使用小而专的接口
- **MVVM模式**: 严格遵循ViewModel、Repository、UseCase分层

### 3. Git提交规范
```
feat: 新功能
fix: 修复bug
refactor: 重构代码
style: 代码格式调整
docs: 文档更新
test: 测试相关
chore: 构建配置等
```

### 4. 测试要求
- 核心业务逻辑单元测试覆盖率 > 70%
- 关键UI路径E2E测试覆盖
- 每次提交前运行测试

### 5. 性能标准
- 冷启动时间 < 2秒
- 页面切换流畅度 > 55fps
- 内存占用 < 200MB（正常使用）
- APK大小 < 50MB（未压缩）

---

## 阶段零：前期准备 (1-2天)

### 目标
搭建完整的开发环境，配置必要的工具和文档。

### 任务清单

#### Task 0.1: 环境检查与配置 (2小时)
- [ ] 检查Android Studio版本（推荐 Hedgehog 2023.1.1+）
- [ ] 检查JDK版本（您当前：Java 21，推荐：Java 17）
- [ ] 配置Gradle JVM（建议切换到Java 17，参见 ENVIRONMENT_SETUP.md）
- [ ] 安装Android SDK 36
- [ ] 配置Git（用户名、邮箱）

**⚠️ 重要提示**：
您当前使用 Java 21，虽然可用，但建议切换到 Java 17（LTS版本）以获得最佳兼容性。
详细说明请查看：`ENVIRONMENT_SETUP.md`

**验收标准**:
```bash
# 成功运行以下命令
./gradlew build
./gradlew test
./gradlew installDebug
```

#### Task 0.2: Git仓库初始化 (1小时)
- [ ] 初始化Git仓库
- [ ] 创建.gitignore文件
- [ ] 创建分支策略（main、develop、feature/*）
- [ ] 提交初始代码

**操作步骤**:
```bash
git init
git add .
git commit -m "chore: 项目初始化"
git branch develop
git checkout develop
```

#### Task 0.3: 文档准备 (2小时)
- [ ] 阅读完整设计文档（YANLAB_设计文档.md）
- [ ] 标注重点功能和技术难点
- [ ] 准备API文档模板
- [ ] 创建开发日志模板

**输出物**:
- [x] plan.md（本文档）
- [ ] dev-log.md（开发日志）
- [ ] api-docs.md（API文档）

#### Task 0.4: 工具安装 (1小时)
- [ ] 安装ADB工具
- [ ] 配置Android模拟器（Pixel 6, API 34）
- [ ] 安装数据库查看工具（DB Browser for SQLite）
- [ ] 安装网络抓包工具（Charles/Proxyman）

---

## 阶段一：核心架构搭建 (5-7天)

### 目标
搭建完整的应用架构基础，包括依赖注入、导航、数据库、网络层。

### Task 1.1: 依赖版本管理 (1天)

#### 1.1.1 更新 libs.versions.toml
在 `gradle/libs.versions.toml` 中添加所需依赖版本：

```toml
[versions]
agp = "8.13.0"
kotlin = "2.0.21"
coreKtx = "1.17.0"
lifecycleRuntimeKtx = "2.6.1"
activityCompose = "1.8.0"
composeBom = "2024.09.00"

# 新增：架构组件
hilt = "2.50"
navigation = "2.7.6"
room = "2.6.1"
datastore = "1.0.0"

# 新增：网络
retrofit = "2.9.0"
okhttp = "4.12.0"
kotlinxSerialization = "1.6.2"

# 新增：图片加载
coil = "2.5.0"

# 新增：工具库
timber = "5.0.1"

# 测试
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
mockk = "1.13.8"
coroutinesTest = "1.7.3"

[libraries]
# 现有库...
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }

# Compose
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }

# 新增：Hilt（依赖注入）
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-android-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version = "1.1.0" }

# 新增：Navigation
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigation" }

# 新增：Room
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# 新增：DataStore
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# 新增：Retrofit & OkHttp
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-kotlinx-serialization = { group = "com.jakewharton.retrofit", name = "retrofit2-kotlinx-serialization-converter", version = "1.0.0" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }

# 新增：Kotlinx Serialization
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerialization" }

# 新增：Coil（图片加载）
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }

# 新增：Timber（日志）
timber = { group = "com.jakewharton.timber", name = "timber", version.ref = "timber" }

# 测试
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutinesTest" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
# 新增
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version = "2.0.21-1.0.16" }
```

#### 1.1.2 更新 app/build.gradle.kts
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.yanlab.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.yanlab.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Room数据库架构导出
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
       compileOptions {
           sourceCompatibility = JavaVersion.VERSION_17  // 推荐使用 17
           targetCompatibility = JavaVersion.VERSION_17
           // 如果继续使用 Java 21：VERSION_21
       }
       
       kotlinOptions {
           jvmTarget = "17"  // 推荐使用 17
           // 如果继续使用 Java 21："21"
       }
    
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Compose
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    
    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)
    
    // Navigation
    implementation(libs.androidx.navigation.compose)
    
    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    
    // DataStore
    implementation(libs.androidx.datastore.preferences)
    
    // Retrofit & OkHttp
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    
    // Kotlinx Serialization
    implementation(libs.kotlinx.serialization.json)
    
    // Coil
    implementation(libs.coil.compose)
    
    // Timber
    implementation(libs.timber)
    
    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    
    // Debug
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
```

**执行步骤**:
```bash
# 1. 更新配置文件
# 2. 同步Gradle
./gradlew build

# 3. 验证依赖是否正确引入
./gradlew dependencies
```

**验收标准**:
- [ ] Gradle同步成功
- [ ] 所有依赖正确下载
- [ ] 项目可以正常编译

---

### Task 1.2: Hilt依赖注入配置 (1天)

#### 1.2.1 创建Application类
创建文件: `app/src/main/java/com/yanlab/app/YANLABApplication.kt`

```kotlin
package com.yanlab.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class YANLABApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // 初始化Timber日志
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        Timber.d("YANLAB Application Created")
    }
}
```

#### 1.2.2 更新 AndroidManifest.xml
在 `app/src/main/AndroidManifest.xml` 中添加Application类：

```xml
<application
    android:name=".YANLABApplication"
    android:allowBackup="true"
    android:dataExtractionRules="@xml/data_extraction_rules"
    android:fullBackupContent="@xml/backup_rules"
    android:icon="@mipmap/ic_launcher"
    android:label="@string/app_name"
    android:roundIcon="@mipmap/ic_launcher_round"
    android:supportsRtl="true"
    android:theme="@style/Theme.YANLAB">
    <!-- Activity配置保持不变 -->
</application>
```

#### 1.2.3 创建基础DI模块
创建目录: `app/src/main/java/com/yanlab/app/di/`

**AppModule.kt**:
```kotlin
package com.yanlab.app.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideApplicationContext(
        @ApplicationContext context: Context
    ): Context = context
}
```

#### 1.2.4 更新MainActivity
```kotlin
package com.yanlab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yanlab.app.ui.theme.YANLABTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("MainActivity Created")
        
        enableEdgeToEdge()
        setContent {
            YANLABTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "YANLAB",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Welcome to $name!",
        modifier = modifier
    )
}
```

**验收标准**:
- [ ] 应用启动成功
- [ ] Logcat中可以看到Timber日志
- [ ] Hilt注解处理成功

---

### Task 1.3: Room数据库搭建 (2天)

#### 1.3.1 定义数据库实体
创建目录: `app/src/main/java/com/yanlab/app/data/local/entity/`

**UserEntity.kt**:
```kotlin
package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val nickname: String,
    val avatarUrl: String?,
    val email: String?,
    val school: String?,
    val grade: String?,
    val major: String?,
    val signature: String?,
    val createdAt: Long,
    val updatedAt: Long
)
```

**CourseEntity.kt**:
```kotlin
package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val coverUrl: String?,
    val instructor: String,
    val duration: Long,
    val progress: Float = 0f,
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val lastAccessedTime: Long = 0,
    val createdAt: Long,
    val updatedAt: Long
)
```

**TaskEntity.kt**:
```kotlin
package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String?,
    val priority: Int, // 1-低, 2-中, 3-高
    val dueTime: Long?,
    val startTime: Long?,
    val estimatedDuration: Long?,
    val isCompleted: Boolean = false,
    val completedAt: Long?,
    val categoryId: String?,
    val createdAt: Long,
    val updatedAt: Long
)
```

**FocusSessionEntity.kt**:
```kotlin
package com.yanlab.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey
    val id: String,
    val taskId: String?,
    val startTime: Long,
    val endTime: Long?,
    val duration: Long,
    val isPaused: Boolean = false,
    val pausedDuration: Long = 0,
    val createdAt: Long
)
```

#### 1.3.2 创建DAO接口
创建目录: `app/src/main/java/com/yanlab/app/data/local/dao/`

**UserDao.kt**:
```kotlin
package com.yanlab.app.data.local.dao

import androidx.room.*
import com.yanlab.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>
    
    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)
    
    @Update
    suspend fun updateUser(user: UserEntity)
    
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: String)
}
```

**CourseDao.kt**:
```kotlin
package com.yanlab.app.data.local.dao

import androidx.room.*
import com.yanlab.app.data.local.entity.CourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    
    @Query("SELECT * FROM courses ORDER BY lastAccessedTime DESC")
    fun getAllCourses(): Flow<List<CourseEntity>>
    
    @Query("SELECT * FROM courses WHERE id = :courseId")
    fun getCourseById(courseId: String): Flow<CourseEntity?>
    
    @Query("SELECT * FROM courses WHERE isFavorite = 1 ORDER BY updatedAt DESC")
    fun getFavoriteCourses(): Flow<List<CourseEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)
    
    @Update
    suspend fun updateCourse(course: CourseEntity)
    
    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun deleteCourse(courseId: String)
}
```

**TaskDao.kt**:
```kotlin
package com.yanlab.app.data.local.dao

import androidx.room.*
import com.yanlab.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    
    @Query("SELECT * FROM tasks WHERE isCompleted = 0 ORDER BY priority DESC, dueTime ASC")
    fun getActiveTasks(): Flow<List<TaskEntity>>
    
    @Query("SELECT * FROM tasks WHERE isCompleted = 1 ORDER BY completedAt DESC")
    fun getCompletedTasks(): Flow<List<TaskEntity>>
    
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun getTaskById(taskId: String): Flow<TaskEntity?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)
    
    @Update
    suspend fun updateTask(task: TaskEntity)
    
    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: String)
}
```

**FocusSessionDao.kt**:
```kotlin
package com.yanlab.app.data.local.dao

import androidx.room.*
import com.yanlab.app.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    
    @Query("SELECT * FROM focus_sessions ORDER BY startTime DESC LIMIT 10")
    fun getRecentSessions(): Flow<List<FocusSessionEntity>>
    
    @Query("SELECT * FROM focus_sessions WHERE startTime >= :startTime AND startTime <= :endTime")
    fun getSessionsByTimeRange(startTime: Long, endTime: Long): Flow<List<FocusSessionEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity)
    
    @Update
    suspend fun updateSession(session: FocusSessionEntity)
}
```

#### 1.3.3 创建数据库类
创建文件: `app/src/main/java/com/yanlab/app/data/local/YANLABDatabase.kt`

```kotlin
package com.yanlab.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.yanlab.app.data.local.dao.*
import com.yanlab.app.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        CourseEntity::class,
        TaskEntity::class,
        FocusSessionEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class YANLABDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
    abstract fun focusSessionDao(): FocusSessionDao
    
    companion object {
        const val DATABASE_NAME = "yanlab_database"
    }
}
```

#### 1.3.4 创建数据库模块
创建文件: `app/src/main/java/com/yanlab/app/di/DatabaseModule.kt`

```kotlin
package com.yanlab.app.di

import android.content.Context
import androidx.room.Room
import com.yanlab.app.data.local.YANLABDatabase
import com.yanlab.app.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideYANLABDatabase(
        @ApplicationContext context: Context
    ): YANLABDatabase {
        return Room.databaseBuilder(
            context,
            YANLABDatabase::class.java,
            YANLABDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    fun provideUserDao(database: YANLABDatabase): UserDao {
        return database.userDao()
    }
    
    @Provides
    fun provideCourseDao(database: YANLABDatabase): CourseDao {
        return database.courseDao()
    }
    
    @Provides
    fun provideTaskDao(database: YANLABDatabase): TaskDao {
        return database.taskDao()
    }
    
    @Provides
    fun provideFocusSessionDao(database: YANLABDatabase): FocusSessionDao {
        return database.focusSessionDao()
    }
}
```

**验收标准**:
- [ ] 编译成功，无错误
- [ ] Room生成了数据库文件
- [ ] 可以通过Device File Explorer查看数据库

---

### Task 1.4: 网络层搭建 (2天)

#### 1.4.1 创建网络配置
创建文件: `app/src/main/java/com/yanlab/app/data/remote/NetworkConfig.kt`

```kotlin
package com.yanlab.app.data.remote

object NetworkConfig {
    // TODO: 替换为实际的API地址
    const val BASE_URL = "https://api.yanlab.app/"
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
}
```

#### 1.4.2 创建网络拦截器
创建目录: `app/src/main/java/com/yanlab/app/data/remote/interceptor/`

**AuthInterceptor.kt**:
```kotlin
package com.yanlab.app.data.remote.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber

class AuthInterceptor : Interceptor {
    
    private var authToken: String? = null
    
    fun setAuthToken(token: String?) {
        this.authToken = token
    }
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
        
        authToken?.let { token ->
            requestBuilder.header("Authorization", "Bearer $token")
        }
        
        val request = requestBuilder.build()
        Timber.d("Request: ${request.method} ${request.url}")
        
        return chain.proceed(request)
    }
}
```

**LoggingInterceptor.kt**:
```kotlin
package com.yanlab.app.data.remote.interceptor

import okhttp3.logging.HttpLoggingInterceptor
import timber.log.Timber

object LoggingInterceptor {
    
    fun create(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor { message ->
            Timber.tag("OkHttp").d(message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }
}
```

#### 1.4.3 创建API响应模型
创建目录: `app/src/main/java/com/yanlab/app/data/remote/model/`

**ApiResponse.kt**:
```kotlin
package com.yanlab.app.data.remote.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T? = null
)

@Serializable
data class PagedResponse<T>(
    val items: List<T>,
    val total: Int,
    val page: Int,
    val pageSize: Int
)
```

#### 1.4.4 创建网络模块
创建文件: `app/src/main/java/com/yanlab/app/di/NetworkModule.kt`

```kotlin
package com.yanlab.app.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.yanlab.app.data.remote.NetworkConfig
import com.yanlab.app.data.remote.interceptor.AuthInterceptor
import com.yanlab.app.data.remote.interceptor.LoggingInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            isLenient = true
        }
    }
    
    @Provides
    @Singleton
    fun provideAuthInterceptor(): AuthInterceptor {
        return AuthInterceptor()
    }
    
    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(LoggingInterceptor.create())
            .connectTimeout(NetworkConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(NetworkConfig.READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(NetworkConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
            .build()
    }
    
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(NetworkConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }
}
```

**验收标准**:
- [ ] 编译成功
- [ ] 网络模块可以正常注入
- [ ] 拦截器工作正常（可通过日志验证）

---

### Task 1.5: DataStore配置 (0.5天)

#### 1.5.1 创建PreferencesManager
创建目录: `app/src/main/java/com/yanlab/app/data/local/preferences/`

**PreferencesManager.kt**:
```kotlin
package com.yanlab.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "yanlab_preferences")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val dataStore = context.dataStore
    
    // Keys
    companion object {
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_AUTH_TOKEN = stringPreferencesKey("auth_token")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode") // "pink", "yellow", "blue"
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }
    
    // User ID
    val userId: Flow<String?> = dataStore.data.map { it[KEY_USER_ID] }
    
    suspend fun setUserId(userId: String) {
        dataStore.edit { it[KEY_USER_ID] = userId }
    }
    
    // Auth Token
    val authToken: Flow<String?> = dataStore.data.map { it[KEY_AUTH_TOKEN] }
    
    suspend fun setAuthToken(token: String) {
        dataStore.edit { it[KEY_AUTH_TOKEN] = token }
    }
    
    suspend fun clearAuthToken() {
        dataStore.edit { it.remove(KEY_AUTH_TOKEN) }
    }
    
    // Theme Mode
    val themeMode: Flow<String> = dataStore.data.map { it[KEY_THEME_MODE] ?: "pink" }
    
    suspend fun setThemeMode(mode: String) {
        dataStore.edit { it[KEY_THEME_MODE] = mode }
    }
    
    // Dark Mode
    val darkMode: Flow<Boolean> = dataStore.data.map { it[KEY_DARK_MODE] ?: false }
    
    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }
    
    // First Launch
    val isFirstLaunch: Flow<Boolean> = dataStore.data.map { it[KEY_FIRST_LAUNCH] ?: true }
    
    suspend fun setFirstLaunchCompleted() {
        dataStore.edit { it[KEY_FIRST_LAUNCH] = false }
    }
    
    // Clear All
    suspend fun clearAll() {
        dataStore.edit { it.clear() }
    }
}
```

#### 1.5.2 添加到DI模块
在 `AppModule.kt` 中添加:
```kotlin
@Provides
@Singleton
fun providePreferencesManager(
    @ApplicationContext context: Context
): PreferencesManager {
    return PreferencesManager(context)
}
```

**验收标准**:
- [ ] 编译成功
- [ ] PreferencesManager可以注入使用

---

## 阶段二：UI主题系统 (2-3天)

### 目标
将默认紫色主题调整为可爱风粉色主题，实现多主题切换。

### Task 2.1: 调整颜色配置 (1天)

#### 2.1.1 更新 Color.kt
```kotlin
package com.yanlab.app.ui.theme

import androidx.compose.ui.graphics.Color

// ============= 粉色主题 =============
// 亮色模式
val PinkPrimary = Color(0xFFFF69B4)      // 深粉
val PinkSecondary = Color(0xFFFFB6C1)    // 浅粉
val PinkTertiary = Color(0xFFFFD700)     // 金黄（点缀）

// 暗色模式
val PinkPrimaryDark = Color(0xFFFFB6C1)
val PinkSecondaryDark = Color(0xFFFF69B4)
val PinkTertiaryDark = Color(0xFFFFF8DC)

// ============= 黄色主题 =============
val YellowPrimary = Color(0xFFFFD700)    // 金黄
val YellowSecondary = Color(0xFFFFF8DC)  // 淡黄
val YellowTertiary = Color(0xFFFF69B4)   // 粉色（点缀）

val YellowPrimaryDark = Color(0xFFFFF8DC)
val YellowSecondaryDark = Color(0xFFFFD700)
val YellowTertiaryDark = Color(0xFFFFB6C1)

// ============= 蓝色主题 =============
val BluePrimary = Color(0xFF87CEEB)      // 天蓝
val BlueSecondary = Color(0xFFB0E0E6)    // 粉蓝
val BlueTertiary = Color(0xFFFFD700)     // 金黄（点缀）

val BluePrimaryDark = Color(0xFFB0E0E6)
val BlueSecondaryDark = Color(0xFF87CEEB)
val BlueTertiaryDark = Color(0xFFFFF8DC)

// ============= 通用颜色 =============
val BackgroundLight = Color(0xFFFFF9F5)  // 温暖白
val BackgroundDark = Color(0xFF1A1A1A)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF2D2D2D)
val TextPrimary = Color(0xFF4A4A4A)      // 柔和灰
val TextSecondary = Color(0xFF757575)
val TextPrimaryDark = Color(0xFFE0E0E0)
val TextSecondaryDark = Color(0xFFB0B0B0)

// 功能色
val Success = Color(0xFF4CAF50)
val Warning = Color(0xFFFFC107)
val Error = Color(0xFFF44336)
val Info = Color(0xFF2196F3)
```

#### 2.1.2 更新 Theme.kt
```kotlin
package com.yanlab.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// 粉色主题配色方案
private val PinkLightColorScheme = lightColorScheme(
    primary = PinkPrimary,
    secondary = PinkSecondary,
    tertiary = PinkTertiary,
    background = BackgroundLight,
    surface = SurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val PinkDarkColorScheme = darkColorScheme(
    primary = PinkPrimaryDark,
    secondary = PinkSecondaryDark,
    tertiary = PinkTertiaryDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    onPrimary = TextPrimaryDark,
    onSecondary = TextPrimaryDark,
    onTertiary = TextPrimaryDark,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark
)

// 黄色主题配色方案
private val YellowLightColorScheme = lightColorScheme(
    primary = YellowPrimary,
    secondary = YellowSecondary,
    tertiary = YellowTertiary,
    background = BackgroundLight,
    surface = SurfaceLight,
    onPrimary = TextPrimary,
    onSecondary = TextPrimary,
    onTertiary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val YellowDarkColorScheme = darkColorScheme(
    primary = YellowPrimaryDark,
    secondary = YellowSecondaryDark,
    tertiary = YellowTertiaryDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    onPrimary = TextPrimaryDark,
    onSecondary = TextPrimaryDark,
    onTertiary = TextPrimaryDark,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark
)

// 蓝色主题配色方案
private val BlueLightColorScheme = lightColorScheme(
    primary = BluePrimary,
    secondary = BlueSecondary,
    tertiary = BlueTertiary,
    background = BackgroundLight,
    surface = SurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val BlueDarkColorScheme = darkColorScheme(
    primary = BluePrimaryDark,
    secondary = BlueSecondaryDark,
    tertiary = BlueTertiaryDark,
    background = BackgroundDark,
    surface = SurfaceDark,
    onPrimary = TextPrimaryDark,
    onSecondary = TextPrimaryDark,
    onTertiary = TextPrimaryDark,
    onBackground = TextPrimaryDark,
    onSurface = TextPrimaryDark
)

enum class ThemeMode {
    PINK, YELLOW, BLUE
}

@Composable
fun YANLABTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: ThemeMode = ThemeMode.PINK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ThemeMode.PINK -> if (darkTheme) PinkDarkColorScheme else PinkLightColorScheme
        ThemeMode.YELLOW -> if (darkTheme) YellowDarkColorScheme else YellowLightColorScheme
        ThemeMode.BLUE -> if (darkTheme) BlueDarkColorScheme else BlueLightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

**验收标准**:
- [ ] 应用显示为粉色主题
- [ ] 颜色符合设计规范
- [ ] 深色模式切换正常

---

### Task 2.2: 创建主题切换功能 (1天)

#### 2.2.1 创建ThemeViewModel
创建文件: `app/src/main/java/com/yanlab/app/presentation/common/theme/ThemeViewModel.kt`

```kotlin
package com.yanlab.app.presentation.common.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.data.local.preferences.PreferencesManager
import com.yanlab.app.ui.theme.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {
    
    private val _themeMode = MutableStateFlow(ThemeMode.PINK)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()
    
    private val _darkMode = MutableStateFlow(false)
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()
    
    init {
        loadThemePreferences()
    }
    
    private fun loadThemePreferences() {
        viewModelScope.launch {
            preferencesManager.themeMode.collect { mode ->
                _themeMode.value = when (mode) {
                    "pink" -> ThemeMode.PINK
                    "yellow" -> ThemeMode.YELLOW
                    "blue" -> ThemeMode.BLUE
                    else -> ThemeMode.PINK
                }
            }
        }
        
        viewModelScope.launch {
            preferencesManager.darkMode.collect { enabled ->
                _darkMode.value = enabled
            }
        }
    }
    
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            val modeString = when (mode) {
                ThemeMode.PINK -> "pink"
                ThemeMode.YELLOW -> "yellow"
                ThemeMode.BLUE -> "blue"
            }
            preferencesManager.setThemeMode(modeString)
            _themeMode.value = mode
        }
    }
    
    fun toggleDarkMode() {
        viewModelScope.launch {
            val newValue = !_darkMode.value
            preferencesManager.setDarkMode(newValue)
            _darkMode.value = newValue
        }
    }
}
```

#### 2.2.2 更新MainActivity使用主题
```kotlin
package com.yanlab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.yanlab.app.presentation.common.theme.ThemeViewModel
import com.yanlab.app.ui.theme.YANLABTheme
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val themeViewModel: ThemeViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Timber.d("MainActivity Created")
        
        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            val darkMode by themeViewModel.darkMode.collectAsState()
            
            YANLABTheme(
                darkTheme = darkMode,
                themeMode = themeMode
            ) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainContent(
                        modifier = Modifier.padding(innerPadding),
                        onThemeChange = { themeViewModel.setThemeMode(it) },
                        onToggleDarkMode = { themeViewModel.toggleDarkMode() }
                    )
                }
            }
        }
    }
}

@Composable
fun MainContent(
    modifier: Modifier = Modifier,
    onThemeChange: (com.yanlab.app.ui.theme.ThemeMode) -> Unit,
    onToggleDarkMode: () -> Unit
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "欢迎使用 YANLAB",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Button(onClick = { onThemeChange(com.yanlab.app.ui.theme.ThemeMode.PINK) }) {
            Text("粉色主题")
        }
        
        Button(onClick = { onThemeChange(com.yanlab.app.ui.theme.ThemeMode.YELLOW) }) {
            Text("黄色主题")
        }
        
        Button(onClick = { onThemeChange(com.yanlab.app.ui.theme.ThemeMode.BLUE) }) {
            Text("蓝色主题")
        }
        
        Button(onClick = onToggleDarkMode) {
            Text("切换深色模式")
        }
    }
}
```

**验收标准**:
- [ ] 可以切换三种主题（粉/黄/蓝）
- [ ] 可以切换深色模式
- [ ] 主题设置会被保存
- [ ] 重启应用后主题保持

---

## 阶段三：通用组件库 (3-4天)

### 目标
创建一套符合YANLAB设计规范的通用UI组件。

### Task 3.1: 通用按钮组件 (0.5天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/common/components/YANButton.kt`

```kotlin
package com.yanlab.app.presentation.common.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun YANButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
```

### Task 3.2: 通用卡片组件 (0.5天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/common/components/YANCard.kt`

```kotlin
package com.yanlab.app.presentation.common.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun YANCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}
```

### Task 3.3: 加载指示器 (0.5天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/common/components/LoadingIndicator.kt`

```kotlin
package com.yanlab.app.presentation.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.colorScheme.primary
        )
    }
}
```

### Task 3.4: 空状态组件 (0.5天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/common/components/EmptyState.kt`

```kotlin
package com.yanlab.app.presentation.common.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        if (actionText != null && onActionClick != null) {
            Spacer(modifier = Modifier.height(16.dp))
            YANButton(
                text = actionText,
                onClick = onActionClick
            )
        }
    }
}
```

### Task 3.5: 顶部导航栏 (1天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/common/components/YANTopBar.kt`

```kotlin
package com.yanlab.app.presentation.common.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YANTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        modifier = modifier,
        navigationIcon = {
            if (showBackButton && onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "返回"
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}
```

**验收标准**:
- [ ] 所有组件可以正常显示
- [ ] 组件样式符合设计规范（圆角24dp等）
- [ ] 组件可以复用

---

## 阶段四：主界面与导航 (3-4天)

### 目标
搭建应用主界面框架和导航系统。

### Task 4.1: 定义导航路由 (0.5天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/navigation/Route.kt`

```kotlin
package com.yanlab.app.presentation.navigation

sealed class Route(val route: String) {
    // 主要标签页
    object Study : Route("study")
    object Plan : Route("plan")
    object Fun : Route("fun")
    object AI : Route("ai")
    object Settings : Route("settings")
    
    // 学习板块子页面
    object CourseDetail : Route("course/{courseId}") {
        fun createRoute(courseId: String) = "course/$courseId"
    }
    
    object VideoPlayer : Route("video/{courseId}/{videoId}") {
        fun createRoute(courseId: String, videoId: String) = "video/$courseId/$videoId"
    }
    
    // 规划板块子页面
    object TaskDetail : Route("task/{taskId}") {
        fun createRoute(taskId: String) = "task/$taskId"
    }
    
    object FocusTimer : Route("focus")
    
    // AI板块子页面
    object ChatHistory : Route("chat_history")
    
    // 设置子页面
    object Profile : Route("profile")
    object ThemeSettings : Route("theme_settings")
    object About : Route("about")
}
```

### Task 4.2: 创建底部导航栏 (1天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/navigation/BottomNavigation.kt`

```kotlin
package com.yanlab.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Study : BottomNavItem(
        route = Route.Study.route,
        title = "学习",
        icon = Icons.Default.School
    )
    
    object Plan : BottomNavItem(
        route = Route.Plan.route,
        title = "规划",
        icon = Icons.Default.CalendarToday
    )
    
    object Fun : BottomNavItem(
        route = Route.Fun.route,
        title = "娱乐",
        icon = Icons.Default.SportsEsports
    )
    
    object AI : BottomNavItem(
        route = Route.AI.route,
        title = "AI助手",
        icon = Icons.Default.SmartToy
    )
    
    object Settings : BottomNavItem(
        route = Route.Settings.route,
        title = "设置",
        icon = Icons.Default.Settings
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Study,
    BottomNavItem.Plan,
    BottomNavItem.Fun,
    BottomNavItem.AI,
    BottomNavItem.Settings
)

@Composable
fun YANBottomNavigation(
    currentDestination: NavDestination?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any {
                it.route == item.route
            } == true
            
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = {
                    Text(text = item.title)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
```

### Task 4.3: 创建占位页面 (1天)

为每个主要功能模块创建占位页面：

**StudyScreen.kt**:
```kotlin
package com.yanlab.app.presentation.study

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StudyScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "📚 学习板块",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "课程、视频、学习进度",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

类似地创建：
- `PlanScreen.kt` （规划板块）
- `FunScreen.kt` （娱乐板块）
- `AIScreen.kt` （AI助手）
- `SettingsScreen.kt` （设置）

### Task 4.4: 配置Navigation (1天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/navigation/NavigationGraph.kt`

```kotlin
package com.yanlab.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yanlab.app.presentation.ai.AIScreen
import com.yanlab.app.presentation.fun.FunScreen
import com.yanlab.app.presentation.plan.PlanScreen
import com.yanlab.app.presentation.settings.SettingsScreen
import com.yanlab.app.presentation.study.StudyScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    startDestination: String = Route.Study.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 主要标签页
        composable(Route.Study.route) {
            StudyScreen()
        }
        
        composable(Route.Plan.route) {
            PlanScreen()
        }
        
        composable(Route.Fun.route) {
            FunScreen()
        }
        
        composable(Route.AI.route) {
            AIScreen()
        }
        
        composable(Route.Settings.route) {
            SettingsScreen()
        }
        
        // TODO: 添加子页面路由
    }
}
```

### Task 4.5: 整合主界面 (0.5天)

创建文件: `app/src/main/java/com/yanlab/app/presentation/main/MainScreen.kt`

```kotlin
package com.yanlab.app.presentation.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yanlab.app.presentation.navigation.NavigationGraph
import com.yanlab.app.presentation.navigation.YANBottomNavigation

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val currentBackStackEntry = navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry.value?.destination
    
    Scaffold(
        bottomBar = {
            YANBottomNavigation(
                currentDestination = currentDestination,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavigationGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
```

**更新MainActivity**:
```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val themeViewModel: ThemeViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        setContent {
            val themeMode by themeViewModel.themeMode.collectAsState()
            val darkMode by themeViewModel.darkMode.collectAsState()
            
            YANLABTheme(
                darkTheme = darkMode,
                themeMode = themeMode
            ) {
                MainScreen()
            }
        }
    }
}
```

**验收标准**:
- [ ] 底部导航栏显示正常
- [ ] 可以切换不同标签页
- [ ] 各个占位页面可以正常显示
- [ ] 切换标签页有平滑动画

---

## 阶段五：学习板块 (5-7天)

详细实现计划见独立文档（由于篇幅限制，这里列出主要任务）

### 主要任务
1. **课程列表页面** (2天)
   - 课程卡片组件
   - 分类筛选
   - 搜索功能
   - 上拉加载更多

2. **课程详情页面** (2天)
   - 课程信息展示
   - 章节列表
   - 开始学习按钮
   - 收藏/下载功能

3. **视频播放器** (2-3天)
   - ExoPlayer集成
   - 播放控制
   - 进度保存
   - 笔记功能

---

## 阶段六-十二：后续模块

后续阶段的详细实现计划将在完成前几个阶段后根据实际情况调整。

---

## 进度跟踪表

### 阶段零：前期准备
- [ ] 环境检查与配置
- [ ] Git仓库初始化
- [ ] 文档准备
- [ ] 工具安装

**完成度**: 0% | **预计**: 1-2天 | **实际**: ___天

### 阶段一：核心架构
- [ ] 依赖版本管理
- [ ] Hilt配置
- [ ] Room数据库
- [ ] 网络层搭建
- [ ] DataStore配置

**完成度**: 0% | **预计**: 5-7天 | **实际**: ___天

### 阶段二：UI主题
- [ ] 颜色配置
- [ ] 主题切换
- [ ] 深色模式

**完成度**: 0% | **预计**: 2-3天 | **实际**: ___天

### 阶段三：通用组件
- [ ] 按钮组件
- [ ] 卡片组件
- [ ] 加载指示器
- [ ] 空状态组件
- [ ] 顶部导航栏

**完成度**: 0% | **预计**: 3-4天 | **实际**: ___天

### 阶段四：主界面
- [ ] 导航路由
- [ ] 底部导航栏
- [ ] 占位页面
- [ ] Navigation配置
- [ ] 主界面整合

**完成度**: 0% | **预计**: 3-4天 | **实际**: ___天

---

## 开发注意事项

### 1. 代码提交规范
每完成一个Task都应该提交一次代码：
```bash
git add .
git commit -m "feat(task-id): 任务描述"
git push origin develop
```

### 2. 遇到问题如何处理
1. 查看官方文档
2. 搜索类似问题（Stack Overflow、GitHub Issues）
3. 查看YANLAB设计文档相关章节
4. 记录到dev-log.md
5. 寻求团队帮助

### 3. 测试建议
- 每完成一个功能模块都要进行测试
- 在真机和模拟器上都要测试
- 测试不同屏幕尺寸
- 测试深色模式
- 测试边界情况

### 4. 性能监控
从一开始就要关注性能：
- 使用Android Profiler监控内存
- 注意列表滚动流畅度
- 避免主线程阻塞
- 及时修复内存泄漏

### 5. 定期Review
- 每完成一个阶段进行代码Review
- 检查是否符合设计规范
- 检查是否有改进空间
- 更新文档

---

## 下一步行动

1. **立即开始**：阅读完整的计划文档
2. **第一步**：执行"阶段零：前期准备"的所有任务
3. **检查清单**：确保环境配置正确
4. **开始开发**：从"阶段一：Task 1.1"开始实施

---

**计划制定人**: AI Assistant  
**计划审核**: 待审核  
**计划生效日期**: 2025年10月23日  
**下次更新**: 完成阶段一后

**📝 提示**: 本计划是一个活文档，会根据实际开发进度持续更新。请在完成每个阶段后更新进度跟踪表。

