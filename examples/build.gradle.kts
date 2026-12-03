plugins {
    id("java")
    alias(libs.plugins.lombok)
}

dependencies {
    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)
    testCompileOnly(libs.commons.lang3)
    testCompileOnly(libs.commons.collections4)
    testCompileOnly(libs.spring.core)
    testCompileOnly(libs.guava)
    testCompileOnly(libs.annotations)
    testCompileOnly(libs.jsr305)
    testCompileOnly(libs.slf4j.api)
    testCompileOnly("com.google.guava:guava:33.4.8-jre")
}

sourceSets {
    named("test") {
        java.srcDir(".")
    }
}

repositories {
    mavenCentral()
}


// The examples use Java 21+ syntax (record patterns); pin the compiler so a JDK 17 Gradle JVM still compiles them.
tasks.named<JavaCompile>("compileTestJava") {
    javaCompiler = javaToolchains.compilerFor { languageVersion = JavaLanguageVersion.of(25) }
}

// test source set holds example data only, no tests to run
tasks.test {
    enabled = false
}
