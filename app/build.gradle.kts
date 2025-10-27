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

    // id("com.android.application")
    // kotlin("android")
    // id("dagger.hilt.android.plugin")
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

    // 新增 Kotlinx Serialization
    implementation(libs.kotlinx.serialization.json)

    // 新增 Coil
    implementation(libs.coil.compose)

    // 新增 Timber
    implementation(libs.timber)

    // 新增 WorkManager
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.hilt.work)

    // 对注解处理器 classpath 的强制：把 javapoet 放到 kapt（或 ksp）处理器类路径
    kapt("com.squareup:javapoet:1.13.0")
    ksp("com.squareup:javapoet:1.13.0")

}