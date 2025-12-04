package com.monitoring.collector.service

import com.monitoring.collector.repository.logs.ApiLogRepository
import com.monitoring.collector.repository.metadata.AlertRepository
import com.monitoring.collector.repository.metadata.IncidentRepository
import org.springframework.data.mongodb.core.aggregation.Aggregation
import org.springframework.data.mongodb.core.aggregation.AggregationResults
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class StatsService(
    private val apiLogRepository: ApiLogRepository,
    private val alertRepository: AlertRepository,
    private val incidentRepository: IncidentRepository
) {
    
    data class DashboardStats(
        val slowApiCount: Long,
        val brokenApiCount: Long,
        val rateLimitViolations: Long,
        val averageLatency: Double,
        val topSlowestEndpoints: List<EndpointLatency>,
        val errorRate: Double
    )
    
    data class EndpointLatency(
        val endpoint: String,
        val serviceName: String,
        val averageLatency: Double,
        val maxLatency: Long
    )
    
    fun getDashboardStats(serviceName: String? = null): DashboardStats {
        val startTime = Instant.now().minusSeconds(3600) // Last hour
        val endTime = Instant.now()
        
        val criteria = Criteria.where("timestamp")
            .gte(startTime)
            .lte(endTime)
        
        if (serviceName != null) {
            criteria.and("serviceName").`is`(serviceName)
        }
        
        // Slow API count (latency > 500ms)
        val slowApiCount = apiLogRepository.findSlowApis(startTime, endTime, org.springframework.data.domain.Pageable.unpaged())
            .totalElements
        
        // Broken API count (5xx)
        val brokenApiCount = apiLogRepository.findBrokenApis(startTime, endTime, org.springframework.data.domain.Pageable.unpaged())
            .totalElements
        
        // Rate limit violations
        val rateLimitViolations = alertRepository.findByAlertTypeAndDetectedAtBetween(
            "RATE_LIMIT", startTime, endTime, org.springframework.data.domain.Pageable.unpaged()
        ).totalElements
        
        // Average latency
        val allLogs = apiLogRepository.findByTimestampBetween(startTime, endTime, org.springframework.data.domain.Pageable.unpaged())
        val averageLatency = if (allLogs.totalElements > 0) {
            allLogs.content.map { it.latency }.average()
        } else {
            0.0
        }
        
        // Top 5 slowest endpoints
        val topSlowestEndpoints = allLogs.content
            .groupBy { "${it.serviceName}:${it.endpoint}" }
            .map { (key, logs) ->
                val parts = key.split(":")
                EndpointLatency(
                    endpoint = parts[1],
                    serviceName = parts[0],
                    averageLatency = logs.map { it.latency }.average(),
                    maxLatency = logs.maxOf { it.latency }
                )
            }
            .sortedByDescending { it.averageLatency }
            .take(5)
        
        // Error rate
        val totalRequests = allLogs.totalElements
        val errorRequests = allLogs.content.count { it.statusCode >= 400 }
        val errorRate = if (totalRequests > 0) {
            (errorRequests.toDouble() / totalRequests) * 100
        } else {
            0.0
        }
        
        return DashboardStats(
            slowApiCount = slowApiCount,
            brokenApiCount = brokenApiCount,
            rateLimitViolations = rateLimitViolations,
            averageLatency = averageLatency,
            topSlowestEndpoints = topSlowestEndpoints,
            errorRate = errorRate
        )
    }
}

