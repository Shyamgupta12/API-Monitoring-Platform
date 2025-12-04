package com.monitoring.collector.repository.logs

import com.monitoring.collector.model.logs.ApiLogEntity
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
interface ApiLogRepository : MongoRepository<ApiLogEntity, String> {
    
    fun findByServiceNameAndTimestampBetween(
        serviceName: String,
        startTime: Instant,
        endTime: Instant,
        pageable: Pageable
    ): Page<ApiLogEntity>
    
    fun findByEndpointAndTimestampBetween(
        endpoint: String,
        startTime: Instant,
        endTime: Instant,
        pageable: Pageable
    ): Page<ApiLogEntity>
    
    @Query("{'statusCode': {\$gte: 500}, 'timestamp': {\$gte: ?0, \$lte: ?1}}")
    fun findBrokenApis(startTime: Instant, endTime: Instant, pageable: Pageable): Page<ApiLogEntity>
    
    @Query("{'latency': {\$gt: 500}, 'timestamp': {\$gte: ?0, \$lte: ?1}}")
    fun findSlowApis(startTime: Instant, endTime: Instant, pageable: Pageable): Page<ApiLogEntity>
    
    @Query("{'timestamp': {\$gte: ?0, \$lte: ?1}}")
    fun findByTimestampBetween(startTime: Instant, endTime: Instant, pageable: Pageable): Page<ApiLogEntity>
}

