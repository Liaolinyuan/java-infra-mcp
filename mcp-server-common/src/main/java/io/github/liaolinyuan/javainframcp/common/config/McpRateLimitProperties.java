package io.github.liaolinyuan.javainframcp.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.Map;

/**
 * Rate limiting configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.rate-limit")
public class McpRateLimitProperties {

    private boolean enabled = true;
    private int defaultQps = 10;
    private Map<String, Integer> tools = new HashMap<>();
}
