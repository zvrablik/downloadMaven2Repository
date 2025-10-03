package com.example.maven

interface DownloadLogger {
    fun lifecycle(message: String)
    fun info(message: String)
    fun debug(message: String)
    fun error(message: String)
}

class ConsoleLogger : DownloadLogger {
    override fun lifecycle(message: String) {
        println(message)
    }

    override fun info(message: String) {
        println("[INFO] $message")
    }

    override fun debug(message: String) {
        // Debug messages not printed by default
    }

    override fun error(message: String) {
        System.err.println("[ERROR] $message")
    }
}