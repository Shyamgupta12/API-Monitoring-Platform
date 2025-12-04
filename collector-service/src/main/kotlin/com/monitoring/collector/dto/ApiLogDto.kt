package com.monitoring.collector.dto

import java.time.Instant

data class ApiLogDto(
    val serviceName: String,
    val endpoint: String,
    val method: String,
    val requestSize: Long,
    val responseSize: Long,
    val statusCode: Int,
    val timestamp: Instant,
    val latency: Long,
    val requestId: String
)

data class RateLimitHitDto(
    val serviceName: String,
    val endpoint: String,
    val timestamp: Instant,
    val limit: Int,
    val currentCount: Int
)

