package io.github.liaolinyuan.javainframcp.kafka.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Kafka-specific MCP configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.kafka")
public class KafkaMcpProperties {

    /**
     * Timeout in seconds for AdminClient operations.
     */
    private int adminTimeoutSeconds = 10;

    /**
     * Whether peek_messages tool is enabled.
     */
    private boolean peekEnabled = false;

    /**
     * Maximum number of messages to peek from a partition.
     */
    private int maxPeekCount = 20;
}
