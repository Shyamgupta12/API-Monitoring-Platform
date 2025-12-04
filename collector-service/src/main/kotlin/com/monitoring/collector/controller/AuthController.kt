package com.monitoring.collector.controller

import com.monitoring.collector.dto.LoginRequest
import com.monitoring.collector.dto.LoginResponse
import com.monitoring.collector.service.AuthService
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService
) {
    private val logger = LoggerFactory.getLogger(AuthController::class.java)
    
    @PostMapping("/login")
    fun login(@RequestBody request: LoginRequest): ResponseEntity<Any> {
        return try {
            logger.info("Login attempt for user: ${request.username}")
            val response = authService.login(request.username, request.password)
            logger.info("Login successful for user: ${request.username}")
            ResponseEntity.ok(response)
        } catch (e: RuntimeException) {
            logger.warn("Login failed for user: ${request.username} - ${e.message}")
            ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("message" to "Invalid credentials", "error" to "UNAUTHORIZED"))
        } catch (e: Exception) {
            logger.error("Unexpected error during login", e)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(mapOf("message" to "An error occurred during login", "error" to "INTERNAL_SERVER_ERROR"))
        }
    }
}

