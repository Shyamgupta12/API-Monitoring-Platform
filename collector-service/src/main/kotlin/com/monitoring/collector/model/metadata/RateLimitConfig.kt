package com.monitoring.collector.model.metadata

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "rate_limit_configs")
data class RateLimitConfig(
    @Id
    val id: String? = null,
    @Indexed(unique = true)
    val serviceName: String,
    val limit: Int,  // requests per second
    val updatedAt: Instant,
    val updatedBy: String
)

