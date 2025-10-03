package com.example.gradle

import com.example.maven.DownloadLogger
import com.example.maven.RepositoryConfig
import com.example.maven.RepositoryDownloader
import org.gradle.api.DefaultTask
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction
import java.io.File

abstract class DownloadMaven2RepositoryTask : DefaultTask() {

    @get:Input
    abstract val nexusUrl: Property<String>

    @get:Input
    @get:Optional
    abstract val username: Property<String>

    @get:Input
    @get:Optional
    abstract val password: Property<String>

    @get:Input
    abstract val repositoryName: Property<String>

    @get:Input
    abstract val outputDirectory: Property<String>

    @get:Input
    abstract val includeSnapshots: Property<Boolean>

    @TaskAction
    fun download() {
        val config = RepositoryConfig(
            nexusUrl = nexusUrl.get(),
            username = if (username.isPresent) username.get() else null,
            password = if (password.isPresent) password.get() else null,
            repositoryName = repositoryName.get(),
            outputDirectory = File(project.projectDir, outputDirectory.get()).absolutePath,
            includeSnapshots = includeSnapshots.get()
        )

        val gradleLogger = object : DownloadLogger {
            override fun lifecycle(message: String) = logger.lifecycle(message)
            override fun info(message: String) = logger.info(message)
            override fun debug(message: String) = logger.debug(message)
            override fun error(message: String) = logger.error(message)
        }

        val downloader = RepositoryDownloader(config, gradleLogger)
        downloader.download()
    }
}