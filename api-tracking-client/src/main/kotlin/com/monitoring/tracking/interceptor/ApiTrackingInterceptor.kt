package com.monitoring.tracking.interceptor

import com.monitoring.tracking.config.TrackingConfig
import com.monitoring.tracking.model.ApiLog
import com.monitoring.tracking.model.RateLimitHitLog
import com.monitoring.tracking.ratelimit.RateLimiterManager
import com.monitoring.tracking.service.LogSenderService
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.ModelAndView
import java.time.Instant
import java.util.UUID

@Component
class ApiTrackingInterceptor(
    private val config: TrackingConfig,
    private val logSenderService: LogSenderService,
    private val rateLimiterManager: RateLimiterManager
) : HandlerInterceptor {
    
    private val logger = LoggerFactory.getLogger(ApiTrackingInterceptor::class.java)
    private val requestStartTime = ThreadLocal<Long>()
    private val requestIds = ThreadLocal<String>()
    
    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any
    ): Boolean {
        requestStartTime.set(System.currentTimeMillis())
        requestIds.set(UUID.randomUUID().toString())
        return true
    }
    
    override fun postHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        modelAndView: ModelAndView?
    ) {
        try {
            val startTime = requestStartTime.get() ?: return
            val requestId = requestIds.get() ?: UUID.randomUUID().toString()
            val latency = System.currentTimeMillis() - startTime
            
            // Check rate limit
            val rateLimit = config.rateLimit
            val limiter = rateLimiterManager.getLimiter(
                rateLimit.service.ifEmpty { config.serviceName },
                rateLimit.limit
            )
            
            val rateLimitExceeded = !limiter.tryAcquire()
            
            if (rateLimitExceeded) {
                // Log rate limit hit but continue request normally
                val rateLimitLog = RateLimitHitLog(
                    serviceName = config.serviceName,
                    endpoint = request.requestURI ?: "",
                    timestamp = Instant.now(),
                    limit = rateLimit.limit,
                    currentCount = limiter.getCurrentCount()
                )
                
                logSenderService.sendRateLimitHit(rateLimitLog)
                logger.warn("Rate limit exceeded for service: ${config.serviceName}, endpoint: ${request.requestURI}")
            }
            
            // Calculate request size
            val requestSize = request.contentLengthLong.takeIf { it > 0 } 
                ?: request.inputStream.available().toLong()
            
            // Create API log
            val apiLog = ApiLog(
                serviceName = config.serviceName,
                endpoint = request.requestURI ?: "",
                method = request.method,
                requestSize = requestSize,
                responseSize = response.bufferSize.toLong(), // Approximate
                statusCode = response.status,
                timestamp = Instant.now(),
                latency = latency,
                requestId = requestId
            )
            
            // Send log asynchronously (non-blocking)
            logSenderService.sendLog(apiLog)
            
        } catch (e: Exception) {
            logger.error("Error in API tracking interceptor", e)
        } finally {
            requestStartTime.remove()
            requestIds.remove()
        }
    }
}

