package com.financeflow.backend.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitingInterceptor implements HandlerInterceptor {

    private final Map<String, TokenBucket> limiters = new ConcurrentHashMap<>();
    
    private static final int MAX_TOKENS = 5;
    private static final long REFILL_DURATION_SECONDS = 60;

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler
    ) throws Exception {
        String path = request.getRequestURI();
        if (path.contains("/api/auth/login")) {
            String ip = getClientIp(request);
            TokenBucket bucket = limiters.computeIfAbsent(ip, k -> new TokenBucket(MAX_TOKENS, REFILL_DURATION_SECONDS));
            
            if (!bucket.tryConsume()) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\": \"Too Many Requests\", \"message\": \"Rate limit exceeded. Try again in a minute.\"}");
                return false;
            }
        }
        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }

    private static class TokenBucket {
        private final long capacity;
        private final long refillDuration;
        private double tokens;
        private Instant lastRefill;

        public TokenBucket(long capacity, long refillDurationSeconds) {
            this.capacity = capacity;
            this.refillDuration = refillDurationSeconds;
            this.tokens = capacity;
            this.lastRefill = Instant.now();
        }

        public synchronized boolean tryConsume() {
            refill();
            if (tokens >= 1.0) {
                tokens -= 1.0;
                return true;
            }
            return false;
        }

        private void refill() {
            Instant now = Instant.now();
            double secondsPassed = java.time.Duration.between(lastRefill, now).toMillis() / 1000.0;
            double tokensToAdd = secondsPassed * ((double) capacity / refillDuration);
            if (tokensToAdd > 0) {
                tokens = Math.min(capacity, tokens + tokensToAdd);
                lastRefill = now;
            }
        }
    }
}
