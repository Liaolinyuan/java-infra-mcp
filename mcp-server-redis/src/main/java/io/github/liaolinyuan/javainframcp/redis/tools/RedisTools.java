package io.github.liaolinyuan.javainframcp.redis.tools;

import io.github.liaolinyuan.javainframcp.common.annotation.McpDangerousOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpReadOnly;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpResultMetadata;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.redis.config.RedisMcpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Redis MCP tools for cache inspection and management.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisTools {

    private final StringRedisTemplate stringRedisTemplate;
    private final RedisMcpProperties redisProperties;

    @McpReadOnly
    @McpToolOperation(
            name = "get_value",
            description = "Get the value of a Redis key with type and TTL. Auto-detects String, Hash, List, Set, and ZSet types.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getValue(String key) {
        if (key == null || key.isBlank()) {
            throw new McpValidationException("Key must not be blank");
        }

        try {
            return stringRedisTemplate.execute((RedisCallback<McpToolResponse>) connection -> {
                byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);

                // Check if key exists
                if (!Boolean.TRUE.equals(connection.exists(keyBytes))) {
                    return McpToolResponse.error("KEY_NOT_FOUND", "Key does not exist: " + key);
                }

                // Get type and TTL
                String type = connection.type(keyBytes).code();
                Long ttl = connection.ttl(keyBytes);

                Map<String, Object> result = new LinkedHashMap<>();
                result.put("key", key);
                result.put("type", type);
                result.put("ttl", ttl != null && ttl >= 0 ? ttl + "s" : (ttl == null ? "unknown" : "no expiry"));

                // Get value based on type
                Object value = switch (type) {
                    case "string" -> {
                        byte[] val = connection.get(keyBytes);
                        yield val != null ? truncateValue(new String(val, StandardCharsets.UTF_8)) : null;
                    }
                    case "hash" -> {
                        Map<byte[], byte[]> hashEntries = connection.hGetAll(keyBytes);
                        if (hashEntries == null) {
                            yield Collections.emptyMap();
                        }
                        Map<String, String> hash = new LinkedHashMap<>();
                        hashEntries.forEach((k, v) -> hash.put(
                                new String(k, StandardCharsets.UTF_8),
                                truncateValue(new String(v, StandardCharsets.UTF_8))
                        ));
                        yield hash;
                    }
                    case "list" -> {
                        List<byte[]> list = connection.lRange(keyBytes, 0, redisProperties.getMaxKeyCount() - 1);
                        if (list == null) {
                            yield Collections.emptyList();
                        }
                        List<String> listValues = list.stream()
                                .map(v -> truncateValue(new String(v, StandardCharsets.UTF_8)))
                                .toList();
                        Long size = connection.lLen(keyBytes);
                        result.put("size", size);
                        yield listValues;
                    }
                    case "set" -> {
                        Set<byte[]> setMembers = connection.sMembers(keyBytes);
                        if (setMembers == null) {
                            yield Collections.emptySet();
                        }
                        Set<String> setValues = new LinkedHashSet<>();
                        int count = 0;
                        for (byte[] member : setMembers) {
                            if (count++ >= redisProperties.getMaxKeyCount()) {
                                break;
                            }
                            setValues.add(truncateValue(new String(member, StandardCharsets.UTF_8)));
                        }
                        Long size = connection.sCard(keyBytes);
                        result.put("size", size);
                        yield setValues;
                    }
                    case "zset" -> {
                        Set<byte[]> zsetMembers = connection.zRange(keyBytes, 0, redisProperties.getMaxKeyCount() - 1);
                        if (zsetMembers == null) {
                            yield Collections.emptyList();
                        }
                        List<String> zsetValues = zsetMembers.stream()
                                .map(v -> truncateValue(new String(v, StandardCharsets.UTF_8)))
                                .toList();
                        Long size = connection.zCard(keyBytes);
                        result.put("size", size);
                        yield zsetValues;
                    }
                    default -> "unsupported type: " + type;
                };

                result.put("value", value);
                return McpToolResponse.ok(result);
            });
        } catch (McpValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get value for key '" + key + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "list_keys",
            description = "List Redis keys matching a pattern using SCAN (not KEYS). Supports glob-style patterns.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true,
            maxResultSize = 50
    )
    public McpToolResponse listKeys(String pattern, Integer count) {
        String effectivePattern = (pattern != null && !pattern.isBlank()) ? pattern : "*";
        int effectiveCount = (count != null && count > 0)
                ? Math.min(count, redisProperties.getMaxKeyCount())
                : redisProperties.getMaxKeyCount();

        try {
            return stringRedisTemplate.execute((RedisCallback<McpToolResponse>) connection -> {
                List<String> keys = new ArrayList<>();
                ScanOptions options = ScanOptions.scanOptions()
                        .match(effectivePattern)
                        .count(redisProperties.getScanBatchSize())
                        .build();

                try (Cursor<byte[]> cursor = connection.scan(options)) {
                    while (cursor.hasNext() && keys.size() < effectiveCount) {
                        keys.add(new String(cursor.next(), StandardCharsets.UTF_8));
                    }
                }

                Map<String, Object> result = new LinkedHashMap<>();
                result.put("pattern", effectivePattern);
                result.put("keys", keys);
                result.put("returned", keys.size());
                result.put("truncated", keys.size() >= effectiveCount);

                return McpToolResponse.ok(result, McpResultMetadata.builder()
                        .rowCount(keys.size())
                        .truncated(keys.size() >= effectiveCount)
                        .toolName("list_keys")
                        .build(), 0);
            });
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to list keys: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_key_info",
            description = "Get detailed information about a Redis key including type, TTL, memory usage, encoding, and idle time.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getKeyInfo(String key) {
        if (key == null || key.isBlank()) {
            throw new McpValidationException("Key must not be blank");
        }

        try {
            return stringRedisTemplate.execute((RedisCallback<McpToolResponse>) connection -> {
                byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);

                if (!Boolean.TRUE.equals(connection.exists(keyBytes))) {
                    return McpToolResponse.error("KEY_NOT_FOUND", "Key does not exist: " + key);
                }

                Map<String, Object> info = new LinkedHashMap<>();
                info.put("key", key);
                info.put("type", connection.type(keyBytes).code());

                Long ttl = connection.ttl(keyBytes);
                info.put("ttl", ttl != null && ttl >= 0 ? ttl + "s" : (ttl == null ? "unknown" : "no expiry"));

                // MEMORY USAGE, OBJECT ENCODING, OBJECT IDLETIME via raw commands
                try {
                    List<Object> results = connection.serverCommands().info("memory").entrySet().stream()
                            .map(e -> e.getKey() + "=" + e.getValue())
                            .collect(java.util.stream.Collectors.toList());
                    // Use raw command for MEMORY USAGE
                    Object memResult = connection.execute("MEMORY", "USAGE".getBytes(), keyBytes);
                    if (memResult instanceof Long memBytes && memBytes > 0) {
                        info.put("memoryUsage", memBytes + " bytes (" + formatBytes(memBytes) + ")");
                    }
                } catch (Exception e) {
                    log.debug("MEMORY USAGE not available: {}", e.getMessage());
                    info.put("memoryUsage", "unavailable (requires Redis 4.0+)");
                }

                try {
                    Object encResult = connection.execute("OBJECT", "ENCODING".getBytes(), keyBytes);
                    if (encResult instanceof byte[] encBytes) {
                        info.put("encoding", new String(encBytes, StandardCharsets.UTF_8));
                    }
                } catch (Exception e) {
                    log.debug("OBJECT ENCODING not available: {}", e.getMessage());
                }

                try {
                    Object idleResult = connection.execute("OBJECT", "IDLETIME".getBytes(), keyBytes);
                    if (idleResult instanceof Long idleTime) {
                        info.put("idleTime", idleTime + "s");
                    }
                } catch (Exception e) {
                    log.debug("OBJECT IDLETIME not available: {}", e.getMessage());
                }

                return McpToolResponse.ok(info);
            });
        } catch (McpValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get key info for '" + key + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_server_info",
            description = "Get Redis server information via the INFO command. Returns server, clients, memory, stats, and replication info.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getServerInfo() {
        try {
            return stringRedisTemplate.execute((RedisCallback<McpToolResponse>) connection -> {
                Properties info = connection.serverCommands().info();

                if (info == null || info.isEmpty()) {
                    return McpToolResponse.ok(Collections.emptyMap());
                }

                // Parse INFO output into structured sections
                Map<String, Map<String, String>> sections = new LinkedHashMap<>();
                String currentSection = "general";
                sections.put(currentSection, new LinkedHashMap<>());

                for (String key : info.stringPropertyNames()) {
                    String value = info.getProperty(key);
                    if (value == null) {
                        continue;
                    }
                    // Section headers in INFO are comments starting with #
                    if (key.startsWith("#")) {
                        currentSection = key.substring(1).trim().toLowerCase();
                        sections.put(currentSection, new LinkedHashMap<>());
                    } else {
                        sections.get(currentSection).put(key, value);
                    }
                }

                return McpToolResponse.ok(sections);
            });
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get server info: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "analyze_memory",
            description = "Analyze Redis memory usage by scanning keys and reporting top N keys by memory consumption.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true,
            timeoutSeconds = 60
    )
    public McpToolResponse analyzeMemory(Integer topN) {
        int effectiveTopN = (topN != null && topN > 0) ? Math.min(topN, 100) : 10;

        try {
            return stringRedisTemplate.execute((RedisCallback<McpToolResponse>) connection -> {
                List<Map<String, Object>> keyMemoryList = new ArrayList<>();
                int scanned = 0;

                ScanOptions options = ScanOptions.scanOptions()
                        .count(redisProperties.getScanBatchSize())
                        .build();

                try (Cursor<byte[]> cursor = connection.scan(options)) {
                    while (cursor.hasNext() && scanned < redisProperties.getAnalyzeMemoryScanLimit()) {
                        byte[] keyBytes = cursor.next();
                        scanned++;

                        try {
                            // Try MEMORY USAGE command via raw execute
                            Object memResult = connection.execute("MEMORY", "USAGE".getBytes(), keyBytes);
                            Long memBytes = (memResult instanceof Long) ? (Long) memResult : null;
                            if (memBytes != null && memBytes > 0) {
                                Map<String, Object> entry = new LinkedHashMap<>();
                                entry.put("key", new String(keyBytes, StandardCharsets.UTF_8));
                                entry.put("memoryBytes", memBytes);
                                entry.put("memory", formatBytes(memBytes));
                                keyMemoryList.add(entry);
                            }
                        } catch (Exception e) {
                            // MEMORY USAGE may not be available, skip this key
                            log.trace("Skipping key for memory analysis: {}", e.getMessage());
                        }
                    }
                }

                // Sort by memory usage descending and take top N
                keyMemoryList.sort((a, b) -> Long.compare(
                        (long) b.get("memoryBytes"),
                        (long) a.get("memoryBytes")
                ));

                List<Map<String, Object>> topKeys = keyMemoryList.size() > effectiveTopN
                        ? keyMemoryList.subList(0, effectiveTopN)
                        : keyMemoryList;

                Map<String, Object> result = new LinkedHashMap<>();
                result.put("scannedKeys", scanned);
                result.put("topKeys", topKeys);
                result.put("topN", effectiveTopN);

                // Total memory from INFO
                try {
                    Properties serverInfo = connection.serverCommands().info();
                    if (serverInfo != null) {
                        String usedMemory = serverInfo.getProperty("used_memory_human");
                        String peakMemory = serverInfo.getProperty("used_memory_peak_human");
                        if (usedMemory != null) {
                            result.put("totalUsedMemory", usedMemory);
                        }
                        if (peakMemory != null) {
                            result.put("peakMemory", peakMemory);
                        }
                    }
                } catch (Exception e) {
                    log.debug("Could not get server memory info: {}", e.getMessage());
                }

                return McpToolResponse.ok(result, McpResultMetadata.builder()
                        .rowCount(topKeys.size())
                        .toolName("analyze_memory")
                        .build(), 0);
            });
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to analyze memory: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_slow_log",
            description = "Get recent slow log entries from Redis. Useful for diagnosing performance issues.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getSlowLog(Integer count) {
        int effectiveCount = (count != null && count > 0) ? Math.min(count, 100) : 10;

        try {
            return stringRedisTemplate.execute((RedisCallback<McpToolResponse>) connection -> {
                // Use raw SLOWLOG GET command
                try {
                    Object slowLogResult = connection.execute("SLOWLOG", "GET".getBytes(),
                            String.valueOf(effectiveCount).getBytes());
                    // Slowlog returns a list of entries
                    if (slowLogResult instanceof List<?> slowLogEntries && !slowLogEntries.isEmpty()) {
                        List<Map<String, Object>> entries = new ArrayList<>();
                        for (Object entryObj : slowLogEntries) {
                            if (entryObj instanceof List<?> entry && entry.size() >= 3) {
                                Map<String, Object> logEntry = new LinkedHashMap<>();
                                logEntry.put("id", entry.get(0));
                                logEntry.put("timestamp", entry.get(1));
                                logEntry.put("durationMicros", entry.get(2));
                                if (entry.get(2) instanceof Number num) {
                                    logEntry.put("durationMs", num.longValue() / 1000.0);
                                }
                                entries.add(logEntry);
                            }
                        }
                        return McpToolResponse.ok(entries, McpResultMetadata.builder()
                                .rowCount(entries.size())
                                .toolName("get_slow_log")
                                .build(), 0);
                    }
                } catch (Exception e) {
                    log.debug("SLOWLOG not available: {}", e.getMessage());
                }

                return McpToolResponse.ok(Collections.emptyList());
            });
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get slow log: " + e.getMessage(), e);
        }
    }

    @McpToolOperation(
            name = "set_value",
            description = "Set a Redis key-value pair. This is a write operation and is disabled by default.",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = false,
            enabledByDefault = false,
            requireApproval = true
    )
    public McpToolResponse setValue(String key, String value) {
        if (!redisProperties.isWriteToolsEnabled()) {
            return McpToolResponse.error("TOOL_DISABLED", "Write tools are disabled. Set mcp.redis.write-tools-enabled=true to enable.");
        }

        if (key == null || key.isBlank()) {
            throw new McpValidationException("Key must not be blank");
        }
        if (value == null) {
            throw new McpValidationException("Value must not be null");
        }

        try {
            stringRedisTemplate.opsForValue().set(key, value);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("key", key);
            result.put("valueLength", value.length());
            result.put("status", "OK");
            return McpToolResponse.ok(result);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to set value for key '" + key + "': " + e.getMessage(), e);
        }
    }

    @McpToolOperation(
            name = "delete_key",
            description = "Delete a Redis key. This is a write operation and is disabled by default.",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = false,
            enabledByDefault = false,
            requireApproval = true
    )
    public McpToolResponse deleteKey(String key) {
        if (!redisProperties.isWriteToolsEnabled()) {
            return McpToolResponse.error("TOOL_DISABLED", "Write tools are disabled. Set mcp.redis.write-tools-enabled=true to enable.");
        }

        if (key == null || key.isBlank()) {
            throw new McpValidationException("Key must not be blank");
        }

        try {
            Boolean deleted = stringRedisTemplate.delete(key);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("key", key);
            result.put("deleted", Boolean.TRUE.equals(deleted));
            return McpToolResponse.ok(result);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to delete key '" + key + "': " + e.getMessage(), e);
        }
    }

    @McpDangerousOperation
    @McpToolOperation(
            name = "flush_db",
            description = "Flush the current Redis database. CRITICAL destructive operation - disabled by default.",
            riskLevel = McpToolRiskLevel.CRITICAL,
            readonly = false,
            enabledByDefault = false,
            requireApproval = true
    )
    public McpToolResponse flushDb() {
        if (!redisProperties.isWriteToolsEnabled()) {
            return McpToolResponse.error("TOOL_DISABLED", "Write tools are disabled. Set mcp.redis.write-tools-enabled=true to enable.");
        }

        try {
            stringRedisTemplate.getConnectionFactory().getConnection().serverCommands().flushDb();
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("status", "OK");
            result.put("warning", "All data in the current database has been deleted");
            return McpToolResponse.ok(result);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to flush database: " + e.getMessage(), e);
        }
    }

    /**
     * Truncate a value string if it exceeds the configured maximum length.
     */
    private String truncateValue(String value) {
        if (value == null) {
            return null;
        }
        if (value.length() > redisProperties.getMaxValueLength()) {
            return value.substring(0, redisProperties.getMaxValueLength()) + "... [truncated]";
        }
        return value;
    }

    /**
     * Format bytes into a human-readable string.
     */
    private String formatBytes(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.2f KB", bytes / 1024.0);
        } else if (bytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", bytes / (1024.0 * 1024));
        } else {
            return String.format("%.2f GB", bytes / (1024.0 * 1024 * 1024));
        }
    }
}
