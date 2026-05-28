package io.github.liaolinyuan.javainframcp.common.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Auto-configuration for mcp-server-common module.
 * Enables AOP, component scanning, and configuration properties.
 */
@Configuration
@EnableAspectJAutoProxy
@ComponentScan(basePackages = "io.github.liaolinyuan.javainframcp.common")
@EnableConfigurationProperties({
        McpServerProperties.class,
        McpSecurityProperties.class,
        McpAuditProperties.class,
        McpRateLimitProperties.class,
        McpMaskingProperties.class,
        McpToolPolicyProperties.class
})
public class McpCommonAutoConfiguration {
}
