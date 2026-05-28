package io.github.liaolinyuan.javainframcp.redis.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Redis-specific MCP configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.redis")
public class RedisMcpProperties {

    /**
     * Number of keys to fetch per SCAN iteration.
     */
    private int scanBatchSize = 100;

    /**
     * Maximum number of keys to return from list_keys.
     */
    private int maxKeyCount = 50;

    /**
     * Maximum length of a value string before truncation.
     */
    private int maxValueLength = 10000;

    /**
     * Maximum number of keys to scan during memory analysis.
     */
    private int analyzeMemoryScanLimit = 10000;

    /**
     * Whether write tools (set_value, delete_key, flush_db) are enabled.
     */
    private boolean writeToolsEnabled = false;
}
