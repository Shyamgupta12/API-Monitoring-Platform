package com.monitoring.collector.controller

import com.monitoring.collector.dto.ApiLogDto
import com.monitoring.collector.dto.RateLimitHitDto
import com.monitoring.collector.model.logs.ApiLogEntity
import com.monitoring.collector.model.logs.RateLimitHitEntity
import com.monitoring.collector.service.LogService
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.Instant

@RestController
@RequestMapping("/api/logs")
class LogController(
    private val logService: LogService
) {
    
    @PostMapping
    fun receiveLog(@RequestBody logDto: ApiLogDto): ResponseEntity<ApiLogEntity> {
        val entity = ApiLogEntity(
            serviceName = logDto.serviceName,
            endpoint = logDto.endpoint,
            method = logDto.method,
            requestSize = logDto.requestSize,
            responseSize = logDto.responseSize,
            statusCode = logDto.statusCode,
            timestamp = logDto.timestamp,
            latency = logDto.latency,
            requestId = logDto.requestId
        )
        val saved = logService.saveApiLog(entity)
        return ResponseEntity.status(HttpStatus.CREATED).body(saved)
    }
    
    @PostMapping("/rate-limit")
    fun receiveRateLimitHit(@RequestBody rateLimitDto: RateLimitHitDto): ResponseEntity<RateLimitHitEntity> {
        val entity = RateLimitHitEntity(
            serviceName = rateLimitDto.serviceName,
            endpoint = rateLimitDto.endpoint,
            timestamp = rateLimitDto.timestamp,
            limit = rateLimitDto.limit,
            currentCount = rateLimitDto.currentCount
        )
        val saved = logService.saveRateLimitHit(entity)
        return ResponseEntity.status(HttpStatus.CREATED).body(saved)
    }
    
    @GetMapping
    fun getLogs(
        @RequestParam(required = false) serviceName: String?,
        @RequestParam(required = false) endpoint: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startTime: Instant?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endTime: Instant?,
        @RequestParam(required = false) statusCode: Int?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<Page<ApiLogEntity>> {
        val pageable: Pageable = PageRequest.of(page, size)
        val logs = logService.getLogs(serviceName, endpoint, startTime, endTime, statusCode, pageable)
        return ResponseEntity.ok(logs)
    }
    
    @GetMapping("/slow")
    fun getSlowApis(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startTime: Instant?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endTime: Instant?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<Page<ApiLogEntity>> {
        val pageable: Pageable = PageRequest.of(page, size)
        val logs = logService.getSlowApis(startTime, endTime, pageable)
        return ResponseEntity.ok(logs)
    }
    
    @GetMapping("/broken")
    fun getBrokenApis(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startTime: Instant?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endTime: Instant?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "50") size: Int
    ): ResponseEntity<Page<ApiLogEntity>> {
        val pageable: Pageable = PageRequest.of(page, size)
        val logs = logService.getBrokenApis(startTime, endTime, pageable)
        return ResponseEntity.ok(logs)
    }
    
    @GetMapping("/rate-limit-hits")
    fun getRateLimitHits(
        @RequestParam(required = false) serviceName: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startTime: Instant?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endTime: Instant?
    ): ResponseEntity<List<RateLimitHitEntity>> {
        val hits = logService.getRateLimitHits(serviceName, startTime, endTime)
        return ResponseEntity.ok(hits)
    }
}

