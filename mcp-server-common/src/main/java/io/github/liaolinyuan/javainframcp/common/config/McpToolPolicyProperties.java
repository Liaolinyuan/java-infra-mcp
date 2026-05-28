package io.github.liaolinyuan.javainframcp.common.config;

import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Tool-level policy configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.tool-policy")
public class McpToolPolicyProperties {

    private Map<String, ToolPolicyEntry> tools = new HashMap<>();

    @Data
    public static class ToolPolicyEntry {
        private boolean enabled = true;
        private McpToolRiskLevel maxRiskLevel;
        private Integer timeoutSeconds;
        private Integer maxResultSize;
    }
}
