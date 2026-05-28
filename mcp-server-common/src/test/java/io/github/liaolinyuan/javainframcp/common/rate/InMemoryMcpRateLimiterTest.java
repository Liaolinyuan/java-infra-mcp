package io.github.liaolinyuan.javainframcp.common.rate;

import io.github.liaolinyuan.javainframcp.common.config.McpRateLimitProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryMcpRateLimiterTest {

    private InMemoryMcpRateLimiter rateLimiter;
    private McpRateLimitProperties properties;

    @BeforeEach
    void setUp() {
        properties = new McpRateLimitProperties();
        properties.setEnabled(true);
        properties.setDefaultQps(5);
        rateLimiter = new InMemoryMcpRateLimiter(properties);
    }

    @Test
    void shouldAllowRequestsWithinQpsLimit() {
        for (int i = 0; i < 5; i++) {
            rateLimiter.checkRateLimit("test_tool");
        }
    }

    @Test
    void shouldRejectRequestsExceedingQpsLimit() {
        for (int i = 0; i < 5; i++) {
            rateLimiter.checkRateLimit("test_tool");
        }
        assertThatThrownBy(() -> rateLimiter.checkRateLimit("test_tool"))
                .isInstanceOf(McpRateLimitException.class)
                .hasMessageContaining("Rate limit exceeded");
    }

    @Test
    void shouldUsePerToolQps() {
        Map<String, Integer> toolQps = new HashMap<>();
        toolQps.put("slow_tool", 2);
        properties.setTools(toolQps);

        rateLimiter.checkRateLimit("slow_tool");
        rateLimiter.checkRateLimit("slow_tool");
        assertThatThrownBy(() -> rateLimiter.checkRateLimit("slow_tool"))
                .isInstanceOf(McpRateLimitException.class);
    }

    @Test
    void shouldAllowRequestsWhenDisabled() {
        properties.setEnabled(false);
        for (int i = 0; i < 100; i++) {
            rateLimiter.checkRateLimit("test_tool");
        }
    }

    @Test
    void shouldTrackDifferentToolsIndependently() {
        for (int i = 0; i < 5; i++) {
            rateLimiter.checkRateLimit("tool_a");
        }
        // tool_b should still be allowed
        rateLimiter.checkRateLimit("tool_b");
    }
}
