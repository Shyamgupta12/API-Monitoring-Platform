package com.monitoring.tracking.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "monitoring")
data class TrackingConfig(
    var serviceName: String = "unknown-service",
    var collectorUrl: String = "http://localhost:8080",
    var rateLimit: RateLimitConfig = RateLimitConfig()
) {
    data class RateLimitConfig(
        var service: String = "default",
        var limit: Int = 100  // requests per second
    )
}

