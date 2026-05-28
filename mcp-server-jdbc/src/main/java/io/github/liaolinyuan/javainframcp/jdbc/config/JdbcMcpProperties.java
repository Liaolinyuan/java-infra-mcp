package io.github.liaolinyuan.javainframcp.jdbc.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * JDBC-specific MCP configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.jdbc")
public class JdbcMcpProperties {

    private boolean allowFreeSql = false;
    private List<String> allowedSchemas = new ArrayList<>();
    private List<String> blockedTables = new ArrayList<>();
    private int queryTimeoutSeconds = 10;
    private int maxRows = 100;
    private int sampleRows = 20;
}
