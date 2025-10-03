package com.example.gradle

import org.gradle.api.Plugin
import org.gradle.api.Project

class DownloadMaven2RepositoryPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create(
            "downloadMaven2Repository",
            DownloadMaven2RepositoryExtension::class.java
        )

        project.tasks.register("downloadRepository", DownloadMaven2RepositoryTask::class.java).configure {
            group = "repository"
            description = "Downloads all Maven 2 repository artifacts from Nexus"

            nexusUrl.set(extension.nexusUrl)
            username.set(extension.username)
            password.set(extension.password)
            repositoryName.set(extension.repositoryName)
            outputDirectory.set(extension.outputDirectory)
            includeSnapshots.set(extension.includeSnapshots)
        }
    }
}