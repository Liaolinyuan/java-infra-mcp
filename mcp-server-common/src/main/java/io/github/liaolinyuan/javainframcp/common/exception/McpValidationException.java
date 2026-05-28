package io.github.liaolinyuan.javainframcp.common.exception;

import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;

/**
 * Thrown when input validation fails.
 */
public class McpValidationException extends McpToolException {

    public McpValidationException(String message) {
        super(McpErrorCode.INVALID_PARAMETER, message);
    }
}
