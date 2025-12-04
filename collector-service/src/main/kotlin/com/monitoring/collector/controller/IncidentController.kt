package com.monitoring.collector.controller

import com.monitoring.collector.model.metadata.Incident
import com.monitoring.collector.model.metadata.ResolutionAudit
import com.monitoring.collector.service.IncidentService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/incidents")
class IncidentController(
    private val incidentService: IncidentService
) {
    
    @GetMapping
    fun getIncidents(
        @RequestParam(required = false) serviceName: String?,
        @RequestParam(required = false, defaultValue = "OPEN") status: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<Page<Incident>> {
        val pageable: Pageable = PageRequest.of(page, size)
        val incidents = if (serviceName != null) {
            incidentService.getIncidentsByService(serviceName, status, pageable)
        } else {
            incidentService.getOpenIncidents(pageable)
        }
        return ResponseEntity.ok(incidents)
    }
    
    @PostMapping("/{id}/resolve")
    fun resolveIncident(
        @PathVariable id: String,
        authentication: Authentication
    ): ResponseEntity<Incident> {
        return try {
            val resolved = incidentService.resolveIncident(id, authentication.name)
            ResponseEntity.ok(resolved)
        } catch (e: IllegalStateException) {
            ResponseEntity.status(HttpStatus.CONFLICT).build()
        }
    }
    
    @GetMapping("/{id}/history")
    fun getResolutionHistory(@PathVariable id: String): ResponseEntity<List<ResolutionAudit>> {
        val history = incidentService.getResolutionHistory(id)
        return ResponseEntity.ok(history)
    }
}

