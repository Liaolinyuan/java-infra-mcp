package io.github.liaolinyuan.javainframcp.common.exception;

import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;

/**
 * Thrown when an operation times out.
 */
public class McpTimeoutException extends McpToolException {

    public McpTimeoutException(String message) {
        super(McpErrorCode.TIMEOUT, message);
    }
}
