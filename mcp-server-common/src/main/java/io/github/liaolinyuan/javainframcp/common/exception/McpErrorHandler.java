package io.github.liaolinyuan.javainframcp.common.exception;

import io.github.liaolinyuan.javainframcp.common.policy.McpAccessDeniedException;
import io.github.liaolinyuan.javainframcp.common.rate.McpRateLimitException;
import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Converts exceptions to structured MCP tool responses.
 * Never exposes internal stack traces to clients.
 */
@Slf4j
@Component
public class McpErrorHandler {

    /**
     * Convert an exception to a structured McpToolResponse.
     */
    public McpToolResponse handleError(Throwable throwable, String traceId) {
        if (throwable instanceof McpToolException) {
            McpToolException ex = (McpToolException) throwable;
            log.warn("Tool error [{}]: {} - {}", traceId, ex.getErrorCode().getCode(), ex.getMessage());
            return McpToolResponse.error(ex.getErrorCode(), ex.getMessage());
        }

        if (throwable instanceof McpAccessDeniedException) {
            McpAccessDeniedException ex = (McpAccessDeniedException) throwable;
            log.warn("Access denied [{}]: {}", traceId, ex.getMessage());
            return McpToolResponse.error(McpErrorCode.ACCESS_DENIED, ex.getReason());
        }

        if (throwable instanceof McpRateLimitException) {
            McpRateLimitException ex = (McpRateLimitException) throwable;
            log.warn("Rate limited [{}]: {}", traceId, ex.getMessage());
            return McpToolResponse.error(McpErrorCode.RATE_LIMITED, ex.getMessage());
        }

        // Unknown error - log full stack trace internally, return generic message
        log.error("Unexpected error [{}]", traceId, throwable);
        return McpToolResponse.error(McpErrorCode.INTERNAL_ERROR,
                "An internal error occurred. Check server logs for details.");
    }
}
