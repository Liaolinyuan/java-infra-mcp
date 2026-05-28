package io.github.liaolinyuan.javainframcp.nacos.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

/**
 * Nacos-specific MCP configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.nacos")
public class NacosMcpProperties {

    /**
     * Whether write tools (e.g. publish_config) are enabled.
     * Disabled by default for safety.
     */
    private boolean writeToolsEnabled = false;

    /**
     * Keywords that indicate sensitive content in configuration values.
     * Matching values will be masked in get_config responses.
     */
    private List<String> sensitiveKeywords = Arrays.asList(
            "password", "secret", "token", "private-key", "access-key"
    );
}
