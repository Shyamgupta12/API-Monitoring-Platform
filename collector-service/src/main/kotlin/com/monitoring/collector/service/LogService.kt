package com.monitoring.collector.service

import com.monitoring.collector.model.logs.ApiLogEntity
import com.monitoring.collector.model.logs.RateLimitHitEntity
import com.monitoring.collector.repository.logs.ApiLogRepository
import com.monitoring.collector.repository.logs.RateLimitHitRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class LogService(
    private val apiLogRepository: ApiLogRepository,
    private val rateLimitHitRepository: RateLimitHitRepository,
    private val alertingService: AlertingService
) {
    
    @Transactional(transactionManager = "logsTransactionManager")
    fun saveApiLog(apiLog: ApiLogEntity): ApiLogEntity {
        val saved = apiLogRepository.save(apiLog)
        
        // Trigger alerting asynchronously
        alertingService.checkAndCreateAlerts(saved)
        
        return saved
    }
    
    @Transactional(transactionManager = "logsTransactionManager")
    fun saveRateLimitHit(rateLimitHit: RateLimitHitEntity): RateLimitHitEntity {
        val saved = rateLimitHitRepository.save(rateLimitHit)
        
        // Create alert for rate limit hit
        alertingService.createRateLimitAlert(saved)
        
        return saved
    }
    
    fun getLogs(
        serviceName: String?,
        endpoint: String?,
        startTime: Instant?,
        endTime: Instant?,
        statusCode: Int?,
        pageable: Pageable
    ): Page<ApiLogEntity> {
        val start = startTime ?: Instant.now().minusSeconds(3600) // Default: last hour
        val end = endTime ?: Instant.now()
        
        return when {
            serviceName != null -> apiLogRepository.findByServiceNameAndTimestampBetween(
                serviceName, start, end, pageable
            )
            endpoint != null -> apiLogRepository.findByEndpointAndTimestampBetween(
                endpoint, start, end, pageable
            )
            statusCode != null && statusCode >= 500 -> apiLogRepository.findBrokenApis(start, end, pageable)
            else -> apiLogRepository.findByTimestampBetween(start, end, pageable)
        }
    }
    
    fun getSlowApis(startTime: Instant?, endTime: Instant?, pageable: Pageable): Page<ApiLogEntity> {
        val start = startTime ?: Instant.now().minusSeconds(3600)
        val end = endTime ?: Instant.now()
        return apiLogRepository.findSlowApis(start, end, pageable)
    }
    
    fun getBrokenApis(startTime: Instant?, endTime: Instant?, pageable: Pageable): Page<ApiLogEntity> {
        val start = startTime ?: Instant.now().minusSeconds(3600)
        val end = endTime ?: Instant.now()
        return apiLogRepository.findBrokenApis(start, end, pageable)
    }
    
    fun getRateLimitHits(serviceName: String?, startTime: Instant?, endTime: Instant?): List<RateLimitHitEntity> {
        val start = startTime ?: Instant.now().minusSeconds(3600)
        val end = endTime ?: Instant.now()
        
        return if (serviceName != null) {
            rateLimitHitRepository.findByServiceNameAndTimestampBetween(serviceName, start, end)
        } else {
            rateLimitHitRepository.findAll()
                .filter { it.timestamp.isAfter(start) && it.timestamp.isBefore(end) }
        }
    }
}

