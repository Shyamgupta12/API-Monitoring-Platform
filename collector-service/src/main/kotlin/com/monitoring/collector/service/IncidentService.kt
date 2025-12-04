package com.monitoring.collector.service

import com.monitoring.collector.model.metadata.Incident
import com.monitoring.collector.model.metadata.ResolutionAudit
import com.monitoring.collector.repository.metadata.IncidentRepository
import com.monitoring.collector.repository.metadata.ResolutionAuditRepository
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class IncidentService(
    private val incidentRepository: IncidentRepository,
    private val resolutionAuditRepository: ResolutionAuditRepository,
    @Qualifier("metadataMongoTemplate") private val metadataMongoTemplate: MongoTemplate
) {
    
    fun getOpenIncidents(pageable: Pageable): Page<Incident> {
        return incidentRepository.findByStatus("OPEN", pageable)
    }
    
    fun getIncidentsByService(serviceName: String, status: String, pageable: Pageable): Page<Incident> {
        return incidentRepository.findByServiceNameAndStatus(serviceName, status, pageable)
    }
    
    @Transactional(transactionManager = "metadataTransactionManager")
    fun resolveIncident(incidentId: String, resolvedBy: String): Incident {
        // Use optimistic locking with atomic update
        val query = Query.query(
            Criteria.where("_id").`is`(incidentId)
                .and("status").`is`("OPEN")
        )
        
        val update = Update()
            .set("status", "RESOLVED")
            .set("resolvedAt", Instant.now())
            .set("resolvedBy", resolvedBy)
            .inc("version", 1)
        
        val result = metadataMongoTemplate.updateFirst(query, update, Incident::class.java)
        
        if (result.modifiedCount == 0L) {
            throw IllegalStateException("Incident not found or already resolved")
        }
        
        // Fetch updated incident
        val resolvedIncident = incidentRepository.findById(incidentId)
            .orElseThrow { IllegalStateException("Incident not found") }
        
        // Create audit log
        val audit = ResolutionAudit(
            incidentId = incidentId,
            resolvedBy = resolvedBy,
            resolvedAt = Instant.now(),
            previousStatus = "OPEN",
            newStatus = "RESOLVED"
        )
        resolutionAuditRepository.save(audit)
        
        return resolvedIncident
    }
    
    fun getResolutionHistory(incidentId: String): List<ResolutionAudit> {
        return resolutionAuditRepository.findByIncidentId(incidentId)
    }
}

