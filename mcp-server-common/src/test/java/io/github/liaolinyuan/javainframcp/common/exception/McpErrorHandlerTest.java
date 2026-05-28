package io.github.liaolinyuan.javainframcp.common.exception;

import io.github.liaolinyuan.javainframcp.common.policy.McpAccessDeniedException;
import io.github.liaolinyuan.javainframcp.common.rate.McpRateLimitException;
import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class McpErrorHandlerTest {

    private McpErrorHandler errorHandler;

    @BeforeEach
    void setUp() {
        errorHandler = new McpErrorHandler();
    }

    @Test
    void shouldHandleMcpToolException() {
        McpToolException ex = new McpValidationException("Invalid table name");
        McpToolResponse response = errorHandler.handleError(ex, "trace123");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getError()).isNotNull();
        assertThat(response.getError().getCode()).isEqualTo(McpErrorCode.INVALID_PARAMETER.getCode());
    }

    @Test
    void shouldHandleAccessDeniedException() {
        McpAccessDeniedException ex = new McpAccessDeniedException("flush_db", "blocked in prod");
        McpToolResponse response = errorHandler.handleError(ex, "trace123");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getError().getCode()).isEqualTo(McpErrorCode.ACCESS_DENIED.getCode());
    }

    @Test
    void shouldHandleRateLimitException() {
        McpRateLimitException ex = new McpRateLimitException("search", 10);
        McpToolResponse response = errorHandler.handleError(ex, "trace123");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getError().getCode()).isEqualTo(McpErrorCode.RATE_LIMITED.getCode());
    }

    @Test
    void shouldHandleUnknownException() {
        RuntimeException ex = new RuntimeException("unexpected");
        McpToolResponse response = errorHandler.handleError(ex, "trace123");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getError().getCode()).isEqualTo(McpErrorCode.INTERNAL_ERROR.getCode());
        assertThat(response.getError().getMessage()).doesNotContain("unexpected");
    }
}
