// 设置 Gradle 根项目名称，IDEA 和 Gradle 任务输出里都会显示这个名字。
rootProject.name = "memo-agent"

// 注册公共基础模块，通常放通用常量、DTO、异常、工具类等不能独立启动的代码。
include("memo-common")

// 注册网关服务模块，作为微服务系统的统一入口。
include("memo-gateway")

// 注册用户服务模块，作为后续用户微服务的模板。
include("memo-user-service")
