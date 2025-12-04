package com.monitoring.collector.controller

import com.monitoring.collector.service.StatsService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/stats")
class StatsController(
    private val statsService: StatsService
) {
    
    @GetMapping("/dashboard")
    fun getDashboardStats(
        @RequestParam(required = false) serviceName: String?
    ): ResponseEntity<StatsService.DashboardStats> {
        val stats = statsService.getDashboardStats(serviceName)
        return ResponseEntity.ok(stats)
    }
}

