plugins {
    kotlin("jvm") version "2.0.21" apply false
}

group = "com.example.gradle"
version = "1.0.0"

subprojects {
    repositories {
        mavenCentral()
    }
}

tasks.wrapper {
    gradleVersion = "8.12"
    distributionType = Wrapper.DistributionType.BIN
}