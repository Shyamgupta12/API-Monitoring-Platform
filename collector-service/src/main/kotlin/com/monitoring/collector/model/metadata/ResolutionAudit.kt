package com.monitoring.collector.model.metadata

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "resolution_audit")
data class ResolutionAudit(
    @Id
    val id: String? = null,
    @Indexed
    val incidentId: String,
    val resolvedBy: String,
    val resolvedAt: Instant,
    val previousStatus: String,
    val newStatus: String
)

