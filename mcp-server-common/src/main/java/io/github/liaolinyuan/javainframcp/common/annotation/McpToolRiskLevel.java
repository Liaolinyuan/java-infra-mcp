package io.github.liaolinyuan.javainframcp.common.annotation;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Risk level for MCP tools.
 */
@Getter
@RequiredArgsConstructor
public enum McpToolRiskLevel {

    LOW(1, "Low risk - metadata and health checks"),
    MEDIUM(2, "Medium risk - data sampling and limited queries"),
    HIGH(3, "High risk - free-form queries and sensitive data"),
    CRITICAL(4, "Critical risk - destructive operations");

    private final int level;
    private final String description;

    public boolean isHigherThan(McpToolRiskLevel other) {
        return this.level > other.level;
    }
}
