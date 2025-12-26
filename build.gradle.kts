
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // apply false：声明这个插件的版本、让它在项目中可用，但当前模块并不启用它
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // 新增插件声明
    // 将 Hilt 也移到 app 模块中声明
//    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    // Hilt 和 KSP 必须在同一作用域声明，避免类加载器冲突
//    alias(libs.plugins.ksp) apply false
    // id("com.google.dagger.hilt.android") version "2.57.1" apply false

    // 添加 Firebase SDK 依赖
    id("com.google.gms.google-services") version "4.4.4" apply false

}

// 加入强制统一 JavaPoet 版本
subprojects {
    configurations.configureEach {
        resolutionStrategy {
            // 强制所有配置使用同一版本的 javapoet
            force("com.squareup:javapoet:1.13.0")
        }
    }
}

// 有时插件在 buildscript classpath 里加载，故也强制同一版本
buildscript {
    configurations.getByName("classpath").apply {
        resolutionStrategy {
            force("com.squareup:javapoet:1.13.0")
        }
    }
}

