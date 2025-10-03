package com.example.cli

import com.example.maven.RepositoryConfig
import com.example.maven.RepositoryDownloader

fun main(args: Array<String>) {
    if (args.isEmpty() || args.contains("--help") || args.contains("-h")) {
        printUsage()
        return
    }

    try {
        val config = parseArguments(args)
        println("Maven 2 Repository Downloader")
        println("=" .repeat(50))

        val downloader = RepositoryDownloader(config)
        downloader.download()

        println("\nDownload completed successfully!")
    } catch (e: IllegalArgumentException) {
        System.err.println("Error: ${e.message}")
        println()
        printUsage()
        System.exit(1)
    } catch (e: Exception) {
        System.err.println("Error: ${e.message}")
        e.printStackTrace()
        System.exit(1)
    }
}

private fun parseArguments(args: Array<String>): RepositoryConfig {
    var nexusUrl: String? = null
    var username: String? = null
    var password: String? = null
    var repositoryName: String? = null
    var outputDirectory = "maven-repository"
    var includeSnapshots = true

    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--url", "-u" -> {
                nexusUrl = getArgValue(args, i, "url")
                i += 2
            }
            "--username" -> {
                username = getArgValue(args, i, "username")
                i += 2
            }
            "--password" -> {
                password = getArgValue(args, i, "password")
                i += 2
            }
            "--repository", "-r" -> {
                repositoryName = getArgValue(args, i, "repository")
                i += 2
            }
            "--output", "-o" -> {
                outputDirectory = getArgValue(args, i, "output")
                i += 2
            }
            "--no-snapshots" -> {
                includeSnapshots = false
                i++
            }
            else -> {
                throw IllegalArgumentException("Unknown argument: ${args[i]}")
            }
        }
    }

    if (nexusUrl == null) {
        throw IllegalArgumentException("Missing required argument: --url")
    }
    if (repositoryName == null) {
        throw IllegalArgumentException("Missing required argument: --repository")
    }

    return RepositoryConfig(
        nexusUrl = nexusUrl,
        username = username,
        password = password,
        repositoryName = repositoryName,
        outputDirectory = outputDirectory,
        includeSnapshots = includeSnapshots
    )
}

private fun getArgValue(args: Array<String>, index: Int, argName: String): String {
    if (index + 1 >= args.size) {
        throw IllegalArgumentException("Missing value for argument: --$argName")
    }
    return args[index + 1]
}

private fun printUsage() {
    println("""
        Maven 2 Repository Downloader - Command Line Interface

        Usage:
            gradle :cli:run --args="[OPTIONS]"

        Or with distribution:
            ./cli/build/install/cli/bin/cli [OPTIONS]

        Required Options:
            --url, -u <url>              Nexus server URL
            --repository, -r <name>      Repository name to download

        Optional:
            --username <username>        Nexus username for authentication
            --password <password>        Nexus password for authentication
            --output, -o <directory>     Output directory (default: maven-repository)
            --no-snapshots               Skip SNAPSHOT artifacts
            --help, -h                   Show this help message

        Examples:
            gradle :cli:run --args="--url https://nexus.example.com --repository maven-releases --output ./repo"

            gradle :cli:run --args="--url https://nexus.example.com --username admin --password secret --repository maven-releases"

            gradle :cli:run --args="-u https://nexus.example.com -r maven-releases -o ./output --no-snapshots"
    """.trimIndent())
}