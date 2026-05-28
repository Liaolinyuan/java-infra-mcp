# mcp-server-redis

MCP Server for Redis cache access. Enables AI agents to inspect Redis data for debugging and analysis.

## Features

- **get_value** - Get key value with automatic type detection
- **list_keys** - List keys using SCAN (not KEYS)
- **get_key_info** - Get key metadata (type, TTL, memory, encoding)
- **get_server_info** - Get Redis server info
- **analyze_memory** - Analyze memory usage (top N keys)
- **get_slow_log** - Get slow log entries
- **set_value** - Set key value (disabled by default)
- **delete_key** - Delete key (disabled by default)
- **flush_db** - Flush database (CRITICAL, disabled by default)

## Security

- Read-only operations by default
- SCAN instead of KEYS to avoid blocking Redis
- Memory analysis is rate-limited
- Write operations require explicit enable
- Results are automatically masked

## Quick Start

```bash
mvn clean package -pl mcp-server-redis -am
java -jar target/mcp-server-redis-0.1.0-SNAPSHOT.jar
```

## Configuration

```yaml
mcp:
  redis:
    scan-batch-size: 100
    max-key-count: 50
    max-value-length: 10000
    write-tools-enabled: false

spring:
  data:
    redis:
      host: localhost
      port: 6379
```
