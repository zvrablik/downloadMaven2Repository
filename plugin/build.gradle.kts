plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
    `maven-publish`
}

dependencies {
    implementation(project(":shared"))
}

gradlePlugin {
    plugins {
        create("downloadMaven2Repository") {
            id = "com.example.download-maven2-repository"
            implementationClass = "com.example.gradle.DownloadMaven2RepositoryPlugin"
            displayName = "Download Maven 2 Repository Plugin"
            description = "Downloads all Maven 2 repository artifacts from Nexus"
        }
    }
}

kotlin {
    jvmToolchain(17)
}