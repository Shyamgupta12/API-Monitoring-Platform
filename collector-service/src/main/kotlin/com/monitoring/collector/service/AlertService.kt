package com.monitoring.collector.service

import com.monitoring.collector.model.metadata.Alert
import com.monitoring.collector.repository.metadata.AlertRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class AlertService(
    private val alertRepository: AlertRepository
) {
    
    fun getUnresolvedAlerts(pageable: Pageable): Page<Alert> {
        return alertRepository.findByResolvedAtIsNull(pageable)
    }
    
    fun getAlertsByType(alertType: String, startTime: Instant?, endTime: Instant?, pageable: Pageable): Page<Alert> {
        val start = startTime ?: Instant.now().minusSeconds(3600)
        val end = endTime ?: Instant.now()
        return alertRepository.findByAlertTypeAndDetectedAtBetween(alertType, start, end, pageable)
    }
    
    fun getAllAlerts(pageable: Pageable): Page<Alert> {
        return alertRepository.findAll(pageable)
    }
}

