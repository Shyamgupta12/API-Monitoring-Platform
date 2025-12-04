package com.monitoring.collector.repository.metadata

import com.monitoring.collector.model.metadata.Incident
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface IncidentRepository : MongoRepository<Incident, String> {
    
    fun findByStatus(status: String, pageable: Pageable): Page<Incident>
    
    fun findByServiceNameAndStatus(
        serviceName: String,
        status: String,
        pageable: Pageable
    ): Page<Incident>
    
    @Query("{'status': 'OPEN', 'detectedAt': {\$gte: ?0}}")
    fun findOpenIncidentsSince(startTime: Instant, pageable: Pageable): Page<Incident>
}

