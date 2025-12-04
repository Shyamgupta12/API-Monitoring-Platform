package com.monitoring.tracking.service

import com.monitoring.tracking.config.TrackingConfig
import com.monitoring.tracking.model.ApiLog
import com.monitoring.tracking.model.RateLimitHitLog
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import reactor.core.publisher.Mono

@Service
class LogSenderService(
    private val config: TrackingConfig
) {
    private val logger = LoggerFactory.getLogger(LogSenderService::class.java)
    private val webClient = WebClient.builder()
        .baseUrl(config.collectorUrl)
        .build()
    
    @Async
    fun sendLog(apiLog: ApiLog) {
        try {
            webClient.post()
                .uri("/api/logs")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(apiLog)
                .retrieve()
                .bodyToMono(String::class.java)
                .onErrorResume { error ->
                    logger.error("Failed to send API log to collector", error)
                    Mono.empty()
                }
                .subscribe()
        } catch (e: Exception) {
            logger.error("Error sending API log", e)
        }
    }
    
    @Async
    fun sendRateLimitHit(rateLimitLog: RateLimitHitLog) {
        try {
            webClient.post()
                .uri("/api/logs/rate-limit")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(rateLimitLog)
                .retrieve()
                .bodyToMono(String::class.java)
                .onErrorResume { error ->
                    logger.error("Failed to send rate limit hit log to collector", error)
                    Mono.empty()
                }
                .subscribe()
        } catch (e: Exception) {
            logger.error("Error sending rate limit hit log", e)
        }
    }
}

