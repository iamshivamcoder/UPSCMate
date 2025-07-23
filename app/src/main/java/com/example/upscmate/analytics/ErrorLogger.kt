package com.example.upscmate.analytics

interface ErrorLogger {
    fun logError(throwable: Throwable)
    fun setUserId(userId: String)
}