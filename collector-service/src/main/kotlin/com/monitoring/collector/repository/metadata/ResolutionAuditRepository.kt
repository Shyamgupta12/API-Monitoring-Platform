package com.monitoring.collector.repository.metadata

import com.monitoring.collector.model.metadata.ResolutionAudit
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface ResolutionAuditRepository : MongoRepository<ResolutionAudit, String> {
    fun findByIncidentId(incidentId: String): List<ResolutionAudit>
}

