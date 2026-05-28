package io.github.liaolinyuan.javainframcp.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Standard error codes for MCP tools.
 */
@Getter
@RequiredArgsConstructor
public enum McpErrorCode {

    // General errors
    INTERNAL_ERROR("INTERNAL_ERROR", "Internal server error"),
    INVALID_PARAMETER("INVALID_PARAMETER", "Invalid parameter"),
    MISSING_PARAMETER("MISSING_PARAMETER", "Missing required parameter"),

    // Security errors
    ACCESS_DENIED("ACCESS_DENIED", "Access denied"),
    READONLY_MODE("READONLY_MODE", "Operation not allowed in readonly mode"),
    RISK_LEVEL_BLOCKED("RISK_LEVEL_BLOCKED", "Operation blocked due to risk level"),
    TOOL_DISABLED("TOOL_DISABLED", "Tool is disabled"),
    TOOL_BLOCKED("TOOL_DISABLED", "Tool is blocked in current environment"),

    // Rate limiting
    RATE_LIMITED("RATE_LIMITED", "Rate limit exceeded"),

    // Timeout
    TIMEOUT("TIMEOUT", "Operation timed out"),

    // External system errors
    EXTERNAL_SYSTEM_ERROR("EXTERNAL_SYSTEM_ERROR", "External system error"),
    CONNECTION_FAILED("CONNECTION_FAILED", "Connection to external system failed"),

    // Data errors
    QUERY_REJECTED("QUERY_REJECTED", "Query rejected by security policy"),
    SQL_NOT_ALLOWED("SQL_NOT_ALLOWED", "SQL statement type not allowed"),
    MULTI_STATEMENT_NOT_ALLOWED("MULTI_STATEMENT_NOT_ALLOWED", "Multi-statement SQL not allowed"),
    BLOCKED_TABLE("BLOCKED_TABLE", "Access to this table is blocked"),

    // Validation
    VALIDATION_ERROR("VALIDATION_ERROR", "Validation error");

    private final String code;
    private final String defaultMessage;
}
