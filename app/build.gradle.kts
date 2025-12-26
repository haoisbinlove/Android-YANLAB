plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // 新增声明 - 所有插件都在同一作用域
    alias(libs.plugins.hilt)
    // 必须启用以正确启用 Kotlinx Serialization 插件
    alias(libs.plugins.kotlin.serialization)
    //必须启用 kapt
    kotlin("kapt")
    alias(libs.plugins.ksp)

    // id("com.android.application") // <- 这一行是重复的，已被删除
}

val lombokVersion = libs.versions.lombok.get()

configurations.all {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.projectlombok" && requested.name == "lombok") {
            useVersion(lombokVersion)
            because("Align Lombok version for DashScope SDK on JDK 21")
        }
    }
}

android {
    namespace = "com.yanlab.app"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.yanlab.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val apiKey = (project.findProperty("QWEN_API_KEY") as String? ?: "").replace("\"", "\\\"")
        val baseUrl = (project.findProperty("QWEN_BASE_URL") as String? ?: "").replace("\"", "\\\"")
        val authBaseUrl = (project.findProperty("AUTH_BASE_URL") as String? ?: "http://10.0.2.2:8090/").replace("\"", "\\\"")
        val moodBaseUrl = (project.findProperty("MOOD_BASE_URL") as String? ?: "http://10.0.2.2:8080/").replace("\"", "\\\"")
        buildConfigField("String", "QWEN_API_KEY", "\"$apiKey\"")
        buildConfigField("String", "QWEN_BASE_URL", "\"$baseUrl\"")
        buildConfigField("String", "AUTH_BASE_URL", "\"$authBaseUrl\"")
        buildConfigField("String", "MOOD_BASE_URL", "\"$moodBaseUrl\"")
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
//        sourceCompatibility = JavaVersion.VERSION_11
//        targetCompatibility = JavaVersion.VERSION_11
//        使用 Java 21
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        // 启用 Core Library Desugaring 以支持 java.time API（API 24+）
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
//        jvmTarget = "11"
//        同步修改版本为 21
        jvmTarget = "21"
    }
    buildFeatures {
        compose = true
        // 启用 BuildConfig 文件
        buildConfig = true
    }

    // 新增：Room数据库架构导出，放在buildFeatures后面
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

dependencies {
    // compose
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // 新增：包含 CalendarToday 等额外图标，并使用修正后的别名
    implementation(libs.androidx.material.icons.extended)

    // Testing
    testImplementation(libs.junit)
    // 新增
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    // debug
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // 新增 Hilt
    implementation(libs.hilt.android)
    // Hilt 编译器放到 kapt()不是 ksp()
    // ksp(libs.hilt.android.compiler)
    kapt(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)

    // 新增 Navigation
    implementation(libs.androidx.navigation.compose)

    // 新增 Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // 新增 DataStore
    implementation(libs.androidx.datastore.preferences)

    // 新增 Retrofit & OkHttp
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    // 通义千问 DashScope SDK
    implementation(libs.dashscope.sdk)
    // Lombok (DashScope SDK annotations)
    compileOnly(libs.lombok)
    kapt(libs.lombok)

    // 新增 Kotlinx Serialization
    implementation(libs.kotlinx.serialization.json)

    // 新增 Coil
    implementation(libs.coil.compose)

    // 新增 Timber
    implementation(libs.timber)

    // 新增 Media3 ExoPlayer
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.ui)

    // 新增 WorkManager
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.hilt.work)

    // 对注解处理器 classpath 的强制：把 javapoet 放到 kapt（或 ksp）处理器类路径
    kapt("com.squareup:javapoet:1.13.0")
    ksp("com.squareup:javapoet:1.13.0")

    // Core Library Desugaring - 支持 java.time API 在 API 24+ 设备上运行
    coreLibraryDesugaring(libs.desugar.jdk.libs)

}

// ========== 技术猛猛学素材同步：随 APK 打包本地视频/音频 ==========
val techLearningAssetsSrc = rootDir.resolve("技术猛猛学素材")
val techLearningAssetsDest = projectDir.resolve("src/main/assets/tech-learning/previews")

tasks.register("syncTechLearningAssets") {
    group = "tech-learning"
    description = "从“技术猛猛学素材”中为每个课程挑选一个视频并同步到 assets/tech-learning/previews（用于课程预览播放）"

    doLast {
        if (!techLearningAssetsSrc.exists()) {
            logger.lifecycle("syncTechLearningAssets: 未找到目录：${techLearningAssetsSrc.absolutePath}")
            return@doLast
        }

        if (techLearningAssetsDest.exists()) {
            techLearningAssetsDest.deleteRecursively()
        }
        techLearningAssetsDest.mkdirs()

        val courseSourceDirs = mapOf(
            // 对应 app/src/main/assets/study/lessons.json 中的课程 ID
            "kotlin-101" to techLearningAssetsSrc.resolve("Kotlin 教程 已完结 (IDEA 2024 最新版) 4K蓝光画质+杜比音效 零基础入门一套搞定 入门到入土经典版"),
            "android-compose" to techLearningAssetsSrc.resolve("最新Jepack Compose企业级项目实战仿网易云音乐 Kotlin Retrofit Room DataStore Hilt AndroidStudio"),
            "mvvm-architecture" to techLearningAssetsSrc.resolve("Android开发之MVVM-2024年9月最新版"),
            "kotlin-coroutines" to techLearningAssetsSrc.resolve("到底该怎么理解协程？"),
            "room-database" to techLearningAssetsSrc.resolve("20分钟掌握Room框架,解放双手"),
            "hilt-di" to techLearningAssetsSrc.resolve("最佳模式——依赖注入")
        )

        val preferredFileNames = mapOf(
            "mvvm-architecture" to "01_配置MVVM环境.mp4",
            "kotlin-coroutines" to "到底该怎么理解协程.mp4",
            "room-database" to "20分钟掌握Room框架,解放双手.mp4",
            "hilt-di" to "最佳模式——依赖注入.mp4"
        )

        courseSourceDirs.forEach { (lessonId, dir) ->
            if (!dir.exists()) {
                logger.lifecycle("syncTechLearningAssets: 跳过 $lessonId（未找到目录：${dir.name}）")
                return@forEach
            }

            val preferred = preferredFileNames[lessonId]
                ?.let { dir.resolve(it) }
                ?.takeIf { it.exists() && it.isFile }

            val picked = preferred ?: dir
                .walkTopDown()
                .firstOrNull { it.isFile && it.extension.equals("mp4", ignoreCase = true) }

            if (picked == null) {
                logger.lifecycle("syncTechLearningAssets: 跳过 $lessonId（目录内未找到 mp4：${dir.name}）")
                return@forEach
            }

            project.copy {
                from(picked)
                into(techLearningAssetsDest)
                rename { "$lessonId.mp4" }
            }

            logger.lifecycle("syncTechLearningAssets: 已同步 $lessonId -> ${picked.name}")
        }
    }
}
