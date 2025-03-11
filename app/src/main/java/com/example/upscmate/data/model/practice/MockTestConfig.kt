package com.example.upscmate.data.model.practice

data class MockTestConfig(
    val enableProgressiveCaching: Boolean = false,
    val maxCachedQuestions: Int = 50,
    val questionCacheTimeout: Long = 30 * 60 * 1000,  // 30 minutes
    val enableBackgroundPreloading: Boolean = false
)