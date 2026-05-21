plugins {
    `java-library`
}

description = "memo-common"

dependencies {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    testRuntimeOnly(libs.junit.platform.launcher)
}
