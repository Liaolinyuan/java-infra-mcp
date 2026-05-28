package io.github.liaolinyuan.javainframcp.common.rate;

import io.github.liaolinyuan.javainframcp.common.config.McpRateLimitProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory sliding window rate limiter.
 * Uses a per-second counter for each tool.
 */
@Slf4j
@Component
public class InMemoryMcpRateLimiter implements McpRateLimiter {

    private final McpRateLimitProperties rateLimitProperties;
    private final Map<String, RateWindow> windows = new ConcurrentHashMap<>();

    public InMemoryMcpRateLimiter(McpRateLimitProperties rateLimitProperties) {
        this.rateLimitProperties = rateLimitProperties;
    }

    @Override
    public void checkRateLimit(String toolName) {
        if (!rateLimitProperties.isEnabled()) {
            return;
        }

        int qps = getQps(toolName);
        RateWindow window = windows.computeIfAbsent(toolName, k -> new RateWindow());

        synchronized (window) {
            long now = System.currentTimeMillis();
            // Reset window if second has changed
            if (now - window.windowStart >= 1000) {
                window.windowStart = now;
                window.count.set(0);
            }

            if (window.count.incrementAndGet() > qps) {
                throw new McpRateLimitException(toolName, qps);
            }
        }
    }

    private int getQps(String toolName) {
        Map<String, Integer> toolQps = rateLimitProperties.getTools();
        if (toolQps != null && toolQps.containsKey(toolName)) {
            return toolQps.get(toolName);
        }
        return rateLimitProperties.getDefaultQps();
    }

    private static class RateWindow {
        long windowStart = System.currentTimeMillis();
        AtomicInteger count = new AtomicInteger(0);
    }
}
