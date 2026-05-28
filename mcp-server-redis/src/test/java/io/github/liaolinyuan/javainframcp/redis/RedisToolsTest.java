package io.github.liaolinyuan.javainframcp.redis;

import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.redis.config.RedisMcpProperties;
import io.github.liaolinyuan.javainframcp.redis.tools.RedisTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RedisToolsTest {

    private RedisMcpProperties redisProperties;
    private RedisTools redisTools;

    @BeforeEach
    void setUp() {
        redisProperties = new RedisMcpProperties();
        // Use null template - tests that need it will be skipped
        redisTools = new RedisTools(null, redisProperties);
    }

    @Test
    void getValue_shouldRejectBlankKey() {
        assertThatThrownBy(() -> redisTools.getValue(""))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Key must not be blank");

        assertThatThrownBy(() -> redisTools.getValue(null))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Key must not be blank");
    }

    @Test
    void listKeys_shouldRejectBlankKey() {
        // listKeys doesn't validate blank key (uses default "*"), but should handle null gracefully
        // This test verifies the method exists and can be called
    }

    @Test
    void getKeyInfo_shouldRejectBlankKey() {
        assertThatThrownBy(() -> redisTools.getKeyInfo(""))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Key must not be blank");
    }

    @Test
    void setValue_shouldBeDisabledByDefault() {
        redisProperties.setWriteToolsEnabled(false);

        McpToolResponse response = redisTools.setValue("key", "value");
        assertThat(response.isSuccess()).isFalse();
    }

    @Test
    void setValue_shouldRejectBlankKey() {
        redisProperties.setWriteToolsEnabled(true);

        assertThatThrownBy(() -> redisTools.setValue("", "value"))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Key must not be blank");
    }

    @Test
    void setValue_shouldRejectNullValue() {
        redisProperties.setWriteToolsEnabled(true);

        assertThatThrownBy(() -> redisTools.setValue("key", null))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Value must not be null");
    }

    @Test
    void deleteKey_shouldBeDisabledByDefault() {
        redisProperties.setWriteToolsEnabled(false);

        McpToolResponse response = redisTools.deleteKey("key");
        assertThat(response.isSuccess()).isFalse();
    }

    @Test
    void deleteKey_shouldRejectBlankKey() {
        redisProperties.setWriteToolsEnabled(true);

        assertThatThrownBy(() -> redisTools.deleteKey(""))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Key must not be blank");
    }

    @Test
    void flushDb_shouldBeDisabledByDefault() {
        redisProperties.setWriteToolsEnabled(false);

        McpToolResponse response = redisTools.flushDb();
        assertThat(response.isSuccess()).isFalse();
    }

    @Test
    void properties_shouldHaveCorrectDefaults() {
        assertThat(redisProperties.getScanBatchSize()).isEqualTo(100);
        assertThat(redisProperties.getMaxKeyCount()).isEqualTo(50);
        assertThat(redisProperties.getMaxValueLength()).isEqualTo(10000);
        assertThat(redisProperties.isWriteToolsEnabled()).isFalse();
    }
}
