package io.github.liaolinyuan.javainframcp.common.rate;

/**
 * Rate limiter interface for MCP tools.
 */
public interface McpRateLimiter {

    /**
     * Check if a request is allowed for the given tool.
     * Throws McpRateLimitException if rate limit is exceeded.
     */
    void checkRateLimit(String toolName);
}
