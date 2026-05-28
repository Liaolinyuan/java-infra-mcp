package io.github.liaolinyuan.javainframcp.common.exception;

import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;

/**
 * Thrown when a security policy is violated.
 */
public class McpSecurityException extends McpToolException {

    public McpSecurityException(String message) {
        super(McpErrorCode.ACCESS_DENIED, message);
    }
}
