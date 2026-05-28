package io.github.liaolinyuan.javainframcp.common.exception;

import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;

/**
 * Thrown when an external system call fails.
 */
public class McpExternalSystemException extends McpToolException {

    public McpExternalSystemException(String message) {
        super(McpErrorCode.EXTERNAL_SYSTEM_ERROR, message);
    }

    public McpExternalSystemException(String message, Throwable cause) {
        super(McpErrorCode.EXTERNAL_SYSTEM_ERROR, message, cause);
    }
}
