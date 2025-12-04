package com.monitoring.collector.service

import com.monitoring.collector.model.logs.ApiLogEntity
import com.monitoring.collector.model.logs.RateLimitHitEntity
import com.monitoring.collector.model.metadata.Alert
import com.monitoring.collector.model.metadata.Incident
import com.monitoring.collector.repository.metadata.AlertRepository
import com.monitoring.collector.repository.metadata.IncidentRepository
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class AlertingService(
    private val alertRepository: AlertRepository,
    private val incidentRepository: IncidentRepository,
    @Qualifier("metadataMongoTemplate") private val metadataMongoTemplate: MongoTemplate
) {
    
    @Async
    @Transactional(transactionManager = "metadataTransactionManager")
    fun checkAndCreateAlerts(apiLog: ApiLogEntity) {
        // Check for high latency
        if (apiLog.latency > 500) {
            createHighLatencyAlert(apiLog)
            createOrUpdateSlowIncident(apiLog)
        }
        
        // Check for error status codes (5xx)
        if (apiLog.statusCode >= 500) {
            createErrorAlert(apiLog)
            createOrUpdateBrokenIncident(apiLog)
        }
    }
    
    @Async
    @Transactional(transactionManager = "metadataTransactionManager")
    fun createRateLimitAlert(rateLimitHit: RateLimitHitEntity) {
        val alert = Alert(
            serviceName = rateLimitHit.serviceName,
            endpoint = rateLimitHit.endpoint,
            alertType = "RATE_LIMIT",
            severity = "MEDIUM",
            detectedAt = rateLimitHit.timestamp,
            metadata = mapOf(
                "limit" to rateLimitHit.limit,
                "currentCount" to rateLimitHit.currentCount
            )
        )
        alertRepository.save(alert)
    }
    
    private fun createHighLatencyAlert(apiLog: ApiLogEntity) {
        val severity = when {
            apiLog.latency > 2000 -> "HIGH"
            apiLog.latency > 1000 -> "MEDIUM"
            else -> "LOW"
        }
        
        val alert = Alert(
            serviceName = apiLog.serviceName,
            endpoint = apiLog.endpoint,
            alertType = "HIGH_LATENCY",
            severity = severity,
            detectedAt = apiLog.timestamp,
            metadata = mapOf(
                "latency" to apiLog.latency,
                "statusCode" to apiLog.statusCode
            )
        )
        alertRepository.save(alert)
    }
    
    private fun createErrorAlert(apiLog: ApiLogEntity) {
        val severity = when (apiLog.statusCode) {
            500 -> "HIGH"
            502, 503 -> "MEDIUM"
            else -> "LOW"
        }
        
        val alert = Alert(
            serviceName = apiLog.serviceName,
            endpoint = apiLog.endpoint,
            alertType = "ERROR",
            severity = severity,
            detectedAt = apiLog.timestamp,
            metadata = mapOf(
                "statusCode" to apiLog.statusCode,
                "latency" to apiLog.latency
            )
        )
        alertRepository.save(alert)
    }
    
    private fun createOrUpdateSlowIncident(apiLog: ApiLogEntity) {
        val existing = incidentRepository.findAll()
            .firstOrNull { 
                it.serviceName == apiLog.serviceName && 
                it.endpoint == apiLog.endpoint && 
                it.incidentType == "SLOW" && 
                it.status == "OPEN"
            }
        
        if (existing == null) {
            val incident = Incident(
                serviceName = apiLog.serviceName,
                endpoint = apiLog.endpoint,
                incidentType = "SLOW",
                detectedAt = apiLog.timestamp,
                status = "OPEN",
                version = 0
            )
            incidentRepository.save(incident)
        }
    }
    
    private fun createOrUpdateBrokenIncident(apiLog: ApiLogEntity) {
        val existing = incidentRepository.findAll()
            .firstOrNull { 
                it.serviceName == apiLog.serviceName && 
                it.endpoint == apiLog.endpoint && 
                it.incidentType == "BROKEN" && 
                it.status == "OPEN"
            }
        
        if (existing == null) {
            val incident = Incident(
                serviceName = apiLog.serviceName,
                endpoint = apiLog.endpoint,
                incidentType = "BROKEN",
                detectedAt = apiLog.timestamp,
                status = "OPEN",
                version = 0
            )
            incidentRepository.save(incident)
        }
    }
}

