package io.github.liaolinyuan.javainframcp.nacos.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for mcp-server-nacos module.
 */
@Configuration
@ComponentScan(basePackages = "io.github.liaolinyuan.javainframcp.nacos")
@EnableConfigurationProperties(NacosMcpProperties.class)
public class NacosMcpAutoConfiguration {
}
