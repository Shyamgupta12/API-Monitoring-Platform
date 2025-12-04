package com.monitoring.collector.service

import com.monitoring.collector.dto.LoginResponse
import com.monitoring.collector.model.metadata.User
import com.monitoring.collector.repository.metadata.UserRepository
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import java.util.*
import javax.crypto.SecretKey

@Service
class AuthService(
    private val userRepository: UserRepository,
    @Value("\${jwt.secret:mySecretKeyForJWTTokenGenerationThatIsAtLeast256BitsLong}") private val jwtSecret: String
) {
    private val passwordEncoder = BCryptPasswordEncoder()
    
    fun login(username: String, password: String): LoginResponse {
        val user = userRepository.findByUsername(username)
            .orElseThrow { RuntimeException("Invalid credentials") }
        
        if (!passwordEncoder.matches(password, user.password)) {
            throw RuntimeException("Invalid credentials")
        }
        
        val token = generateToken(user)
        
        return LoginResponse(
            token = token,
            username = user.username,
            roles = user.roles
        )
    }
    
    private fun generateToken(user: User): String {
        val key: SecretKey = Keys.hmacShaKeyFor(jwtSecret.toByteArray())
        val expiration = Date(System.currentTimeMillis() + 86400000) // 24 hours
        
        return Jwts.builder()
            .subject(user.username)
            .claim("roles", user.roles)
            .issuedAt(Date())
            .expiration(expiration)
            .signWith(key)
            .compact()
    }
    
    fun validateToken(token: String): String? {
        return try {
            val key: SecretKey = Keys.hmacShaKeyFor(jwtSecret.toByteArray())
            val claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload
            
            claims.subject
        } catch (e: Exception) {
            null
        }
    }
}

