package io.github.liaolinyuan.javainframcp.elasticsearch.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Elasticsearch-specific MCP configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.elasticsearch")
public class ElasticsearchMcpProperties {

    /**
     * Maximum number of results to return from search operations.
     */
    private int maxResultSize = 100;

    /**
     * Whether to allow raw DSL queries.
     * When disabled, only simple keyword searches are allowed.
     */
    private boolean allowRawDsl = false;
}
