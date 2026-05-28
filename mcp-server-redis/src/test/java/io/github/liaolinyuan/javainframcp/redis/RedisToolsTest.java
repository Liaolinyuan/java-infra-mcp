package io.github.liaolinyuan.javainframcp.redis;

import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.redis.config.RedisMcpProperties;
import io.github.liaolinyuan.javainframcp.redis.tools.RedisTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.DataType;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisServerCommands;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RedisToolsTest {

    private StringRedisTemplate stringRedisTemplate;
    private RedisMcpProperties redisProperties;
    private RedisTools redisTools;
    private RedisConnection redisConnection;

    @BeforeEach
    void setUp() {
        stringRedisTemplate = mock(StringRedisTemplate.class);
        redisConnection = mock(RedisConnection.class);
        redisProperties = new RedisMcpProperties();

        redisTools = new RedisTools(stringRedisTemplate, redisProperties);

        when(stringRedisTemplate.execute(any(org.springframework.data.redis.core.RedisCallback.class)))
                .thenAnswer(invocation -> {
                    var callback = invocation.getArgument(0, org.springframework.data.redis.core.RedisCallback.class);
                    return callback.doInRedis(redisConnection);
                });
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
    void getValue_shouldReturnErrorForNonExistentKey() {
        byte[] keyBytes = "test-key".getBytes(StandardCharsets.UTF_8);
        when(redisConnection.exists(keyBytes)).thenReturn(false);

        McpToolResponse response = redisTools.getValue("test-key");
        assertThat(response.isSuccess()).isFalse();
    }

    @Test
    void getValue_shouldReturnStringValue() {
        byte[] keyBytes = "test-key".getBytes(StandardCharsets.UTF_8);
        when(redisConnection.exists(keyBytes)).thenReturn(true);
        when(redisConnection.type(keyBytes)).thenReturn(DataType.STRING);
        when(redisConnection.ttl(keyBytes)).thenReturn(300L);
        when(redisConnection.get(keyBytes)).thenReturn("test-value".getBytes(StandardCharsets.UTF_8));

        McpToolResponse response = redisTools.getValue("test-key");
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void listKeys_shouldUseDefaultPatternWhenNull() {
        Cursor<byte[]> cursor = mock(Cursor.class);
        when(cursor.hasNext()).thenReturn(false);
        when(redisConnection.scan(any(ScanOptions.class))).thenReturn(cursor);

        McpToolResponse response = redisTools.listKeys(null, null);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void listKeys_shouldRespectMaxCount() {
        Cursor<byte[]> cursor = mock(Cursor.class);
        when(cursor.hasNext()).thenReturn(false);
        when(redisConnection.scan(any(ScanOptions.class))).thenReturn(cursor);

        redisProperties.setMaxKeyCount(5);
        McpToolResponse response = redisTools.listKeys("test:*", 100);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void getKeyInfo_shouldRejectBlankKey() {
        assertThatThrownBy(() -> redisTools.getKeyInfo(""))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Key must not be blank");
    }

    @Test
    void getKeyInfo_shouldReturnErrorForNonExistentKey() {
        byte[] keyBytes = "missing-key".getBytes(StandardCharsets.UTF_8);
        when(redisConnection.exists(keyBytes)).thenReturn(false);

        McpToolResponse response = redisTools.getKeyInfo("missing-key");
        assertThat(response.isSuccess()).isFalse();
    }

    @Test
    void getServerInfo_shouldReturnInfo() {
        Properties info = new Properties();
        info.setProperty("redis_version", "7.0.0");
        info.setProperty("used_memory", "1048576");
        RedisServerCommands serverCommands = mock(RedisServerCommands.class);
        when(redisConnection.serverCommands()).thenReturn(serverCommands);
        when(serverCommands.info()).thenReturn(info);

        McpToolResponse response = redisTools.getServerInfo();
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void analyzeMemory_shouldReturnAnalysis() {
        Cursor<byte[]> cursor = mock(Cursor.class);
        when(cursor.hasNext()).thenReturn(false);
        when(redisConnection.scan(any(ScanOptions.class))).thenReturn(cursor);

        RedisServerCommands serverCommands = mock(RedisServerCommands.class);
        when(redisConnection.serverCommands()).thenReturn(serverCommands);
        Properties info = new Properties();
        info.setProperty("used_memory_human", "1.00M");
        info.setProperty("used_memory_peak_human", "2.00M");
        when(serverCommands.info()).thenReturn(info);

        McpToolResponse response = redisTools.analyzeMemory(5);
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void getSlowLog_shouldReturnEntries() {
        when(redisConnection.execute("SLOWLOG", "GET".getBytes(), "10".getBytes()))
                .thenReturn(Collections.emptyList());

        McpToolResponse response = redisTools.getSlowLog(null);
        assertThat(response.isSuccess()).isTrue();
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
    void setValue_shouldSetValueWhenEnabled() {
        redisProperties.setWriteToolsEnabled(true);
        when(stringRedisTemplate.opsForValue()).thenReturn(
                mock(org.springframework.data.redis.core.ValueOperations.class));

        McpToolResponse response = redisTools.setValue("key", "value");
        assertThat(response.isSuccess()).isTrue();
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
    void deleteKey_shouldDeleteKeyWhenEnabled() {
        redisProperties.setWriteToolsEnabled(true);
        when(stringRedisTemplate.delete("key")).thenReturn(true);

        McpToolResponse response = redisTools.deleteKey("key");
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void flushDb_shouldBeDisabledByDefault() {
        redisProperties.setWriteToolsEnabled(false);

        McpToolResponse response = redisTools.flushDb();
        assertThat(response.isSuccess()).isFalse();
    }

    @Test
    void flushDb_shouldFlushWhenEnabled() {
        redisProperties.setWriteToolsEnabled(true);
        var connectionFactory = mock(org.springframework.data.redis.connection.RedisConnectionFactory.class);
        when(stringRedisTemplate.getConnectionFactory()).thenReturn(connectionFactory);
        when(connectionFactory.getConnection()).thenReturn(redisConnection);
        RedisServerCommands serverCommands = mock(RedisServerCommands.class);
        when(redisConnection.serverCommands()).thenReturn(serverCommands);

        McpToolResponse response = redisTools.flushDb();
        assertThat(response.isSuccess()).isTrue();
        verify(serverCommands).flushDb();
    }
}
