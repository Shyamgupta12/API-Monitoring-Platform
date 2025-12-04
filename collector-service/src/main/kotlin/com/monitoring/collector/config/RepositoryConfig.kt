package com.monitoring.collector.config

import com.monitoring.collector.repository.logs.ApiLogRepository
import com.monitoring.collector.repository.logs.RateLimitHitRepository
import com.monitoring.collector.repository.metadata.*
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Configuration
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories

@Configuration
@EnableMongoRepositories(
    basePackageClasses = [ApiLogRepository::class, RateLimitHitRepository::class],
    mongoTemplateRef = "logsMongoTemplate"
)
class LogsRepositoryConfig

@Configuration
@EnableMongoRepositories(
    basePackageClasses = [
        UserRepository::class,
        IncidentRepository::class,
        AlertRepository::class,
        RateLimitConfigRepository::class,
        ResolutionAuditRepository::class
    ],
    mongoTemplateRef = "metadataMongoTemplate"
)
class MetadataRepositoryConfig

