package io.github.liaolinyuan.javainframcp.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Audit logging configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.audit")
public class McpAuditProperties {

    private boolean enabled = true;
    private String logPath = "./logs/audit.log";
}
