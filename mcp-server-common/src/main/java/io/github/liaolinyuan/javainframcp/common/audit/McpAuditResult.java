package io.github.liaolinyuan.javainframcp.common.audit;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Result of an audited tool operation.
 */
@Getter
@RequiredArgsConstructor
public enum McpAuditResult {
    SUCCESS("SUCCESS"),
    DENIED("DENIED"),
    ERROR("ERROR"),
    TIMEOUT("TIMEOUT"),
    RATE_LIMITED("RATE_LIMITED");

    private final String value;
}
