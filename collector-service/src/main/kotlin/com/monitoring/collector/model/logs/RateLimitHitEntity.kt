package com.monitoring.collector.model.logs

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "rate_limit_hits")
data class RateLimitHitEntity(
    @Id
    val id: String? = null,
    @Indexed
    val serviceName: String,
    @Indexed
    val endpoint: String,
    @Indexed
    val timestamp: Instant,
    val limit: Int,
    val currentCount: Int
)

