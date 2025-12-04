package com.monitoring.collector.repository.metadata

import com.monitoring.collector.model.metadata.RateLimitConfig
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface RateLimitConfigRepository : MongoRepository<RateLimitConfig, String> {
    fun findByServiceName(serviceName: String): Optional<RateLimitConfig>
}

