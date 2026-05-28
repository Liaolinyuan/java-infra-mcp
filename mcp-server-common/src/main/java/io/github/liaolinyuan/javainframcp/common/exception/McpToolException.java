package io.github.liaolinyuan.javainframcp.common.exception;

import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;
import lombok.Getter;

/**
 * Base exception for MCP tool errors.
 */
@Getter
public class McpToolException extends RuntimeException {

    private final McpErrorCode errorCode;

    public McpToolException(McpErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public McpToolException(McpErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
