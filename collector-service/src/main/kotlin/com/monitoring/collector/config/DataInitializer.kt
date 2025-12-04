package com.monitoring.collector.config

import com.monitoring.collector.model.metadata.User
import com.monitoring.collector.repository.metadata.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class DataInitializer(
    private val userRepository: UserRepository
) : CommandLineRunner {
    
    private val logger = LoggerFactory.getLogger(DataInitializer::class.java)
    
    override fun run(vararg args: String?) {
        try {
            logger.info("Initializing default users...")
            
            if (userRepository.findByUsername("admin").isEmpty) {
                val passwordEncoder = BCryptPasswordEncoder()
                val admin = User(
                    username = "admin",
                    password = passwordEncoder.encode("admin123"),
                    email = "admin@monitoring.com",
                    roles = listOf("ADMIN", "USER")
                )
                userRepository.save(admin)
                logger.info("Created admin user")
            } else {
                logger.info("Admin user already exists")
            }
            
            if (userRepository.findByUsername("developer").isEmpty) {
                val passwordEncoder = BCryptPasswordEncoder()
                val developer = User(
                    username = "developer",
                    password = passwordEncoder.encode("dev123"),
                    email = "dev@monitoring.com",
                    roles = listOf("USER")
                )
                userRepository.save(developer)
                logger.info("Created developer user")
            } else {
                logger.info("Developer user already exists")
            }
            
            val userCount = userRepository.count()
            logger.info("Total users in database: $userCount")
        } catch (e: Exception) {
            logger.error("Error initializing users. Check MongoDB connection.", e)
        }
    }
}

