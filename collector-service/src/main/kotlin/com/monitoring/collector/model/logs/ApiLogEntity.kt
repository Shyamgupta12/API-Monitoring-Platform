package com.monitoring.collector.model.logs

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "api_logs")
data class ApiLogEntity(
    @Id
    val id: String? = null,
    @Indexed
    val serviceName: String,
    @Indexed
    val endpoint: String,
    val method: String,
    val requestSize: Long,
    val responseSize: Long,
    val statusCode: Int,
    @Indexed
    val timestamp: Instant,
    val latency: Long,  // milliseconds
    val requestId: String
)

