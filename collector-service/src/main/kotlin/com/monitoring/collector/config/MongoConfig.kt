package com.monitoring.collector.config

import com.mongodb.ConnectionString
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.mongodb.MongoDatabaseFactory
import org.springframework.data.mongodb.MongoTransactionManager
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory

@Configuration
class MongoConfig {
    
    @Value("\${spring.data.mongodb.logs.uri:mongodb://localhost:27017/logs_db}")
    private lateinit var logsUri: String
    
    @Value("\${spring.data.mongodb.metadata.uri:mongodb://localhost:27018/metadata_db}")
    private lateinit var metadataUri: String
    
    @Primary
    @Bean(name = ["logsMongoClient"])
    fun logsMongoClient(): MongoClient {
        return MongoClients.create(logsUri)
    }
    
    @Bean(name = ["metadataMongoClient"])
    fun metadataMongoClient(): MongoClient {
        return MongoClients.create(metadataUri)
    }
    
    @Primary
    @Bean(name = ["logsMongoDatabaseFactory"])
    fun logsMongoDatabaseFactory(
        @Qualifier("logsMongoClient") mongoClient: MongoClient
    ): MongoDatabaseFactory {
        val connectionString = ConnectionString(logsUri)
        val databaseName = connectionString.database ?: "logs_db"
        return SimpleMongoClientDatabaseFactory(mongoClient, databaseName)
    }
    
    @Bean(name = ["metadataMongoDatabaseFactory"])
    fun metadataMongoDatabaseFactory(
        @Qualifier("metadataMongoClient") mongoClient: MongoClient
    ): MongoDatabaseFactory {
        val connectionString = ConnectionString(metadataUri)
        val databaseName = connectionString.database ?: "metadata_db"
        return SimpleMongoClientDatabaseFactory(mongoClient, databaseName)
    }
    
    @Primary
    @Bean(name = ["logsMongoTemplate"])
    fun logsMongoTemplate(
        @Qualifier("logsMongoDatabaseFactory") factory: MongoDatabaseFactory
    ): MongoTemplate {
        return MongoTemplate(factory)
    }
    
    @Bean(name = ["metadataMongoTemplate"])
    fun metadataMongoTemplate(
        @Qualifier("metadataMongoDatabaseFactory") factory: MongoDatabaseFactory
    ): MongoTemplate {
        return MongoTemplate(factory)
    }
    
    @Primary
    @Bean(name = ["logsTransactionManager"])
    fun logsTransactionManager(
        @Qualifier("logsMongoDatabaseFactory") factory: MongoDatabaseFactory
    ): MongoTransactionManager {
        return MongoTransactionManager(factory)
    }
    
    @Bean(name = ["metadataTransactionManager"])
    fun metadataTransactionManager(
        @Qualifier("metadataMongoDatabaseFactory") factory: MongoDatabaseFactory
    ): MongoTransactionManager {
        return MongoTransactionManager(factory)
    }
}

