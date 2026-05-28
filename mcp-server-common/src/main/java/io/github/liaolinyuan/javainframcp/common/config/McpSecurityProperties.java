package io.github.liaolinyuan.javainframcp.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Security policy configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.security")
public class McpSecurityProperties {

    private boolean enabled = true;
    private boolean readonlyFirst = true;
    private boolean blockDangerousOperationsInProd = true;
    private List<String> allowedTools = new ArrayList<>();
    private List<String> blockedTools = new ArrayList<>();
}
