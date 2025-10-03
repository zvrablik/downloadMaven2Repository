package com.example.gradle

import org.gradle.api.provider.Property

abstract class DownloadMaven2RepositoryExtension {
    abstract val nexusUrl: Property<String>
    abstract val username: Property<String>
    abstract val password: Property<String>
    abstract val repositoryName: Property<String>
    abstract val outputDirectory: Property<String>
    abstract val includeSnapshots: Property<Boolean>

    init {
        includeSnapshots.convention(true)
        outputDirectory.convention("maven-repository")
    }
}