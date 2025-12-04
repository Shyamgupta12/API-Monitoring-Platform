package com.monitoring.collector.controller

import com.monitoring.collector.model.metadata.Alert
import com.monitoring.collector.service.AlertService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.Instant

@RestController
@RequestMapping("/api/alerts")
class AlertController(
    private val alertService: AlertService
) {
    
    @GetMapping
    fun getAlerts(
        @RequestParam(required = false) alertType: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startTime: Instant?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endTime: Instant?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<Page<Alert>> {
        val pageable: Pageable = PageRequest.of(page, size)
        val alerts = if (alertType != null) {
            alertService.getAlertsByType(alertType, startTime, endTime, pageable)
        } else {
            alertService.getAllAlerts(pageable)
        }
        return ResponseEntity.ok(alerts)
    }
    
    @GetMapping("/unresolved")
    fun getUnresolvedAlerts(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<Page<Alert>> {
        val pageable: Pageable = PageRequest.of(page, size)
        val alerts = alertService.getUnresolvedAlerts(pageable)
        return ResponseEntity.ok(alerts)
    }
}

