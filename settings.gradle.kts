pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Miuix main 分支本地快照：由 F:/DSH/miuix 发布到各模块 build/repository/local 后合并。
        maven { url = uri("file:///F:/DSH/miuix/local-repo") }
        // 国际线路限速：central 走腾讯镜像；dl.google.com 不通，androidx 走阿里云镜像
        maven("https://mirrors.cloud.tencent.com/nexus/repository/maven-public")
        maven("https://maven.aliyun.com/repository/google") {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "TiebaLite"
include(":app")
include(":material-color-utilities")
include(":macrobenchmark")
include(":placeholder")
