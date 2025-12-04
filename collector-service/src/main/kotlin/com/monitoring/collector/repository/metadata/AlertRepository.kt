package com.monitoring.collector.repository.metadata

import com.monitoring.collector.model.metadata.Alert
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface AlertRepository : MongoRepository<Alert, String> {
    
    fun findByResolvedAtIsNull(pageable: Pageable): Page<Alert>
    
    fun findByAlertTypeAndDetectedAtBetween(
        alertType: String,
        startTime: Instant,
        endTime: Instant,
        pageable: Pageable
    ): Page<Alert>
    
    @Query("{'resolvedAt': null, 'detectedAt': {\$gte: ?0}}")
    fun findUnresolvedAlertsSince(startTime: Instant, pageable: Pageable): Page<Alert>
}

