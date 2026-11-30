package com.placement.portal.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Generate our own request IDs (never trust incoming headers as log data).
 * A dedicated Logback appender collects ONLY this logger's controlled messages.
 * No paths, queries, bodies, headers, user IDs or exception messages are logged.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(RequestCorrelationFilter.class);
    private static final Set<String> SAFE_METHODS = Set.of(
        "GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS");

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString();
        response.setHeader("X-Request-ID", requestId);
        long started = System.nanoTime();
        try (MDC.MDCCloseable ignored = MDC.putCloseable("requestId", requestId)) {
            try {
                chain.doFilter(request, response);
            } finally {
                long elapsedMs = Math.max(0L, (System.nanoTime() - started) / 1_000_000L);
                String method = SAFE_METHODS.contains(request.getMethod())
                    ? request.getMethod() : "OTHER";
                int status = response.getStatus();
                // Values here are strictly generated or allowlisted. Keep it that way.
                log.info("method={} status={} duration_ms={}", method, status, elapsedMs);
            }
        }
    }
}
