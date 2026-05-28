package io.github.liaolinyuan.javainframcp.xxljob.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * MCP-specific configuration for XXL-JOB tools.
 */
@Data
@ConfigurationProperties(prefix = "mcp.xxl-job")
public class XxlJobMcpProperties {

    /**
     * Whether write tools (trigger, start, stop) are enabled.
     * Disabled by default for safety.
     */
    private boolean writeToolsEnabled = false;

    /**
     * HTTP request timeout in milliseconds for XXL-JOB Admin API calls.
     */
    private int requestTimeoutMs = 5000;
}
