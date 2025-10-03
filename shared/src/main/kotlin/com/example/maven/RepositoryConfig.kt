package com.example.maven

data class RepositoryConfig(
    val nexusUrl: String,
    val username: String? = null,
    val password: String? = null,
    val repositoryName: String,
    val outputDirectory: String,
    val includeSnapshots: Boolean = true
)