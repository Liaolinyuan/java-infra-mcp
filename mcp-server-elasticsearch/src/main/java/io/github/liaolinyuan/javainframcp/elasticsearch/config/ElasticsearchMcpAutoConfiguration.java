package io.github.liaolinyuan.javainframcp.elasticsearch.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for mcp-server-elasticsearch module.
 */
@Configuration
@ComponentScan(basePackages = "io.github.liaolinyuan.javainframcp.elasticsearch")
@EnableConfigurationProperties(ElasticsearchMcpProperties.class)
public class ElasticsearchMcpAutoConfiguration {
}
