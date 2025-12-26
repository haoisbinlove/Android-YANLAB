pluginManagement {
    repositories {
        // 插件 portal m2 endpoint
        maven { url = uri("https://plugins.gradle.org/m2/") } 

        // KSP 插件在 Google Maven，必须放在前面
        google()
        mavenCentral()
        gradlePluginPortal()
        
        // 阿里云插件镜像源（备用）
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 官方源
        google()
        mavenCentral()

        // 阿里云 Maven 镜像
        maven { url = uri("https://maven.aliyun.com/repository/public") }

        // 阿里云的 Google 镜像
        maven { url = uri("https://maven.aliyun.com/repository/google") }

        // 阿里云的 JCenter（部分旧依赖仍需）
        maven { url = uri("https://maven.aliyun.com/repository/jcenter") }

    }
}

rootProject.name = "YANLAB"
include(":app")
// 需要改后端时，在本地修改 moodwall-server，再解冻这个注释
//include(":moodwall-server")
