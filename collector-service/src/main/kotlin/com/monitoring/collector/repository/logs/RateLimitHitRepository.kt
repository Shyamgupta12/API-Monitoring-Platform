package com.monitoring.collector.repository.logs

import com.monitoring.collector.model.logs.RateLimitHitEntity
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface RateLimitHitRepository : MongoRepository<RateLimitHitEntity, String> {
    
    fun findByServiceNameAndTimestampBetween(
        serviceName: String,
        startTime: Instant,
        endTime: Instant
    ): List<RateLimitHitEntity>
}

