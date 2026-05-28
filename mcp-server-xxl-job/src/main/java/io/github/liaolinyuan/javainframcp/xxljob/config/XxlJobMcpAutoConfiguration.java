package io.github.liaolinyuan.javainframcp.xxljob.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for the XXL-JOB MCP server module.
 * Enables configuration properties and triggers component scanning.
 */
@Configuration
@ComponentScan(basePackages = "io.github.liaolinyuan.javainframcp.xxljob")
@EnableConfigurationProperties({XxlJobProperties.class, XxlJobMcpProperties.class})
public class XxlJobMcpAutoConfiguration {
}
