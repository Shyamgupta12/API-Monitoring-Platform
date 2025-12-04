package com.monitoring.tracking.ratelimit

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * Token bucket rate limiter implementation
 * Thread-safe and per-service rate limiting
 */
class RateLimiter(private val requestsPerSecond: Int) {
    private val tokens = AtomicLong(requestsPerSecond.toLong())
    private val lastRefill = AtomicLong(System.currentTimeMillis())
    private val lock = ReentrantLock()
    
    /**
     * Try to acquire a token
     * @return true if token acquired, false if rate limit exceeded
     */
    fun tryAcquire(): Boolean {
        refillTokens()
        
        return if (tokens.get() > 0) {
            tokens.decrementAndGet() > 0
        } else {
            false
        }
    }
    
    private fun refillTokens() {
        lock.withLock {
            val now = System.currentTimeMillis()
            val elapsed = now - lastRefill.get()
            
            if (elapsed >= 1000) {
                val tokensToAdd = (elapsed / 1000) * requestsPerSecond
                val newTokens = (tokens.get() + tokensToAdd).coerceAtMost(requestsPerSecond.toLong())
                tokens.set(newTokens)
                lastRefill.set(now)
            }
        }
    }
    
    fun getCurrentCount(): Int {
        return (requestsPerSecond - tokens.get().toInt()).coerceAtLeast(0)
    }
}

/**
 * Rate limiter manager for multiple services
 */
class RateLimiterManager {
    private val limiters = ConcurrentHashMap<String, RateLimiter>()
    
    fun getLimiter(serviceName: String, limit: Int): RateLimiter {
        return limiters.computeIfAbsent(serviceName) { RateLimiter(limit) }
    }
}

