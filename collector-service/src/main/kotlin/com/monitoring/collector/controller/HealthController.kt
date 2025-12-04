package com.monitoring.collector.controller

import com.monitoring.collector.repository.metadata.UserRepository
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/health")
class HealthController(
    private val userRepository: UserRepository
) {
    
    @GetMapping
    fun health(): ResponseEntity<Map<String, Any>> {
        val userCount = userRepository.count()
        return ResponseEntity.ok(mapOf(
            "status" to "UP",
            "users" to userCount,
            "message" to if (userCount > 0) "Users found in database" else "No users found - check DataInitializer"
        ))
    }
}

