package com.example.maven

import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class RepositoryDownloader(
    private val config: RepositoryConfig,
    private val logger: DownloadLogger = ConsoleLogger()
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    fun download() {
        val baseUrl = config.nexusUrl.trimEnd('/')
        val repoName = config.repositoryName
        val outputDir = File(config.outputDirectory)

        logger.lifecycle("Starting download from Nexus repository: $repoName")
        logger.lifecycle("Output directory: ${outputDir.absolutePath}")

        outputDir.mkdirs()

        try {
            val artifacts = listAllArtifacts(baseUrl, repoName)
            logger.lifecycle("Found ${artifacts.size} artifacts to download")

            var downloadedCount = 0
            var errorCount = 0

            artifacts.forEach { artifactPath ->
                try {
                    if (!config.includeSnapshots && artifactPath.contains("-SNAPSHOT")) {
                        logger.info("Skipping SNAPSHOT artifact: $artifactPath")
                        return@forEach
                    }

                    downloadArtifactWithHashes(baseUrl, repoName, artifactPath, outputDir)
                    downloadedCount++

                    if (downloadedCount % 10 == 0) {
                        logger.lifecycle("Downloaded $downloadedCount of ${artifacts.size} artifacts")
                    }
                } catch (e: Exception) {
                    logger.error("Failed to download $artifactPath: ${e.message}")
                    errorCount++
                }
            }

            logger.lifecycle("Download complete. Successfully downloaded: $downloadedCount, Errors: $errorCount")
        } catch (e: Exception) {
            logger.error("Error during repository download: ${e.message}")
            throw e
        }
    }

    private fun listAllArtifacts(baseUrl: String, repositoryName: String): List<String> {
        val artifacts = mutableListOf<String>()
        val searchUrl = "$baseUrl/service/rest/v1/search/assets?repository=$repositoryName"

        logger.lifecycle("Querying Nexus API: $searchUrl")

        var continuationToken: String? = null
        var page = 1

        do {
            val url = if (continuationToken != null) {
                "$searchUrl&continuationToken=$continuationToken"
            } else {
                searchUrl
            }

            val request = buildRequest(url)
            val response = httpClient.newCall(request).execute()

            if (!response.isSuccessful) {
                throw IOException("Failed to list artifacts: ${response.code} ${response.message}")
            }

            val responseBody = response.body?.string() ?: ""
            response.close()

            val paths = extractAssetPaths(responseBody)
            artifacts.addAll(paths)

            logger.lifecycle("Page $page: Found ${paths.size} assets (Total: ${artifacts.size})")
            page++

            continuationToken = extractContinuationToken(responseBody)
        } while (continuationToken != null)

        return artifacts
    }

    private fun extractAssetPaths(json: String): List<String> {
        val paths = mutableListOf<String>()
        val pathPattern = """"path"\s*:\s*"([^"]+)"""".toRegex()

        pathPattern.findAll(json).forEach { matchResult ->
            paths.add(matchResult.groupValues[1])
        }

        return paths
    }

    private fun extractContinuationToken(json: String): String? {
        val tokenPattern = """"continuationToken"\s*:\s*"([^"]+)"""".toRegex()
        return tokenPattern.find(json)?.groupValues?.get(1)
    }

    private fun downloadArtifactWithHashes(
        baseUrl: String,
        repositoryName: String,
        artifactPath: String,
        outputDir: File
    ) {
        downloadFile(baseUrl, repositoryName, artifactPath, outputDir)

        val hashExtensions = listOf("md5", "sha1", "sha256", "sha512")
        hashExtensions.forEach { hashExt ->
            try {
                downloadFile(baseUrl, repositoryName, "$artifactPath.$hashExt", outputDir)
            } catch (e: Exception) {
                logger.debug("Hash file not found: $artifactPath.$hashExt")
            }
        }
    }

    private fun downloadFile(
        baseUrl: String,
        repositoryName: String,
        artifactPath: String,
        outputDir: File
    ) {
        val url = "$baseUrl/repository/$repositoryName/${artifactPath.trimStart('/')}"
        val request = buildRequest(url)

        val response = httpClient.newCall(request).execute()

        if (!response.isSuccessful) {
            response.close()
            if (response.code == 404) {
                throw IOException("File not found: $artifactPath")
            }
            throw IOException("Failed to download $artifactPath: ${response.code} ${response.message}")
        }

        val outputFile = File(outputDir, artifactPath.trimStart('/'))
        outputFile.parentFile?.mkdirs()

        response.body?.byteStream()?.use { input ->
            outputFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        response.close()
        logger.info("Downloaded: $artifactPath")
    }

    private fun buildRequest(url: String): Request {
        val requestBuilder = Request.Builder().url(url)

        val username = config.username
        val password = config.password
        if (username != null && password != null) {
            val credentials = Credentials.basic(username, password)
            requestBuilder.header("Authorization", credentials)
        }

        return requestBuilder.build()
    }
}