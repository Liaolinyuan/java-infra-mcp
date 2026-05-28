package io.github.liaolinyuan.javainframcp.common.config;

import io.github.liaolinyuan.javainframcp.common.annotation.McpEnvironment;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Core MCP server configuration properties.
 */
@Data
@ConfigurationProperties(prefix = "mcp.server")
public class McpServerProperties {

    private String name = "java-infra-mcp";
    private String version = "0.1.0";
    private boolean readonlyMode = true;
    private int maxResultSize = 100;
    private McpEnvironment env = McpEnvironment.DEV;
}
