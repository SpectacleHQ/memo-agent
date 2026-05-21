// 引入 Spring Dependency Management 插件的扩展类型，用来在 Kotlin DSL 中配置 Maven BOM。
import io.spring.gradle.dependencymanagement.dsl.DependencyManagementExtension

// 声明根工程可用的 Gradle 插件。
plugins {
    // 声明 Spring Boot 插件版本，但根工程本身不是应用，所以使用 apply false 不立即启用。
    alias(libs.plugins.spring.boot) apply false

    // 声明 Spring 依赖管理插件版本，同样交给子模块按需启用。
    alias(libs.plugins.spring.dependency.management) apply false
}

tasks.register("classes") {
    group = "build"
    description = "Assembles main classes for all subprojects."
    dependsOn(subprojects.map { it.tasks.named("classes") })
}

// 设置所有子模块默认继承的 Maven group，一般对应公司或组织的包名。
group = "cloud.ynyg"

// 设置所有子模块默认继承的项目版本。
version = "0.0.1-SNAPSHOT"

// 设置根工程描述，Gradle projects 等任务会显示它。
description = "memo-agent"

// 从 gradle/libs.versions.toml 中读取 Spring Cloud BOM 版本，避免把版本写死在脚本里。
val springCloudVersion = libs.versions.springCloud.get()

// 从 gradle/libs.versions.toml 中读取 Spring Cloud Alibaba BOM 版本，用来统一管理 Nacos 等 Alibaba 组件版本。
val springCloudAlibabaVersion = libs.versions.springCloudAlibaba.get()

// 从 gradle/libs.versions.toml 中读取 Spring Boot BOM 版本，让普通 Java 子模块也能获得测试依赖等版本管理。
val springBootVersion = libs.versions.springBoot.get()

// 对所有子模块统一应用的公共配置。
subprojects {
    // 子模块继承根工程的 group，保证发布坐标统一。
    group = rootProject.group

    // 子模块继承根工程的 version，保证所有模块版本一致。
    version = rootProject.version

    // 给所有子模块启用 Java 插件，让它们具备 compileJava、test、jar 等基础任务。
    pluginManager.apply("java")

    // 给所有子模块启用 Spring 依赖管理插件，用来导入 Spring Cloud BOM。
    pluginManager.apply("io.spring.dependency-management")

    // 配置所有子模块使用 Maven Central 作为依赖仓库。
    repositories {
        mavenCentral()
    }

    // 配置所有子模块的 Java 编译工具链。
    extensions.configure<JavaPluginExtension> {
        // 指定使用 Java 25 编译，避免不同开发机器上的默认 JDK 不一致。
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    // 配置 Spring Dependency Management 插件。
    extensions.configure<DependencyManagementExtension> {
        // 导入 Spring Boot BOM，让所有子模块都能共享 Spring Boot 管理的基础依赖版本。
        imports {
            mavenBom("org.springframework.boot:spring-boot-dependencies:$springBootVersion")

            // 导入 Spring Cloud BOM，让 Spring Cloud 相关依赖版本由 BOM 统一管理。
            mavenBom("org.springframework.cloud:spring-cloud-dependencies:$springCloudVersion")

            // 导入 Spring Cloud Alibaba BOM，让 Nacos Config、Nacos Discovery 等依赖版本由 BOM 统一管理。
            mavenBom("com.alibaba.cloud:spring-cloud-alibaba-dependencies:$springCloudAlibabaVersion")
        }
    }

    // 统一配置所有子模块的测试任务。
    tasks.withType<Test> {
        // 使用 JUnit Platform 执行测试，JUnit 5 依赖这个测试平台。
        useJUnitPlatform()
    }
}
