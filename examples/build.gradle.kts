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


// test source set holds example data only, no tests to run
tasks.test {
    enabled = false
}
