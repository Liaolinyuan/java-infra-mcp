package io.github.liaolinyuan.javainframcp.jdbc.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "io.github.liaolinyuan.javainframcp.jdbc")
@EnableConfigurationProperties(JdbcMcpProperties.class)
public class JdbcMcpAutoConfiguration {
}
