# mcp-server-kafka

MCP Server for Kafka cluster monitoring. Enables AI agents to inspect Kafka topics, consumer groups, and lag.

## Features

- **list_topics** - List Kafka topics
- **get_topic_info** - Get topic details (partitions, leaders, replicas)
- **list_consumer_groups** - List consumer groups
- **get_consumer_group_lag** - Get consumer lag per partition
- **get_cluster_info** - Get cluster information
- **peek_messages** - Preview messages (disabled by default)

## Security

- All operations are read-only
- Peek messages requires explicit enable
- AdminClient operations have timeouts
- No topic deletion or configuration changes

## Quick Start

```bash
mvn clean package -pl mcp-server-kafka -am
java -jar target/mcp-server-kafka-0.1.0-SNAPSHOT.jar
```

## Configuration

```yaml
mcp:
  kafka:
    admin-timeout-seconds: 10
    peek-enabled: false
    max-peek-count: 20

spring:
  kafka:
    bootstrap-servers: localhost:9092
```
