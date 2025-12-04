package com.monitoring.collector.model.metadata

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "alerts")
data class Alert(
    @Id
    val id: String? = null,
    @Indexed
    val serviceName: String,
    @Indexed
    val endpoint: String,
    val alertType: String,  // "HIGH_LATENCY", "ERROR", "RATE_LIMIT"
    val severity: String,  // "LOW", "MEDIUM", "HIGH"
    @Indexed
    val detectedAt: Instant,
    val resolvedAt: Instant? = null,
    val metadata: Map<String, Any> = emptyMap()
)

