package com.monitoring.tracking.model

import java.time.Instant

data class ApiLog(
    val serviceName: String,
    val endpoint: String,
    val method: String,
    val requestSize: Long,
    val responseSize: Long,
    val statusCode: Int,
    val timestamp: Instant,
    val latency: Long,  // milliseconds
    val requestId: String
)

data class RateLimitHitLog(
    val serviceName: String,
    val endpoint: String,
    val timestamp: Instant,
    val limit: Int,
    val currentCount: Int
)

