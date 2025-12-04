package com.monitoring.collector.model.metadata

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "incidents")
data class Incident(
    @Id
    val id: String? = null,
    @Indexed
    val serviceName: String,
    @Indexed
    val endpoint: String,
    val incidentType: String,  // "SLOW" or "BROKEN"
    @Indexed
    val detectedAt: Instant,
    val resolvedAt: Instant? = null,
    val resolvedBy: String? = null,
    @Indexed
    val status: String = "OPEN",  // "OPEN" or "RESOLVED"
    val version: Long = 0  // for optimistic locking
)

