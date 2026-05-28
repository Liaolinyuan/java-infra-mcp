# mcp-server-elasticsearch

MCP Server for Elasticsearch querying. Enables AI agents to search indices, inspect mappings, and monitor cluster health.

## Features

- **list_indices** - List Elasticsearch indices
- **get_mapping** - Get index field mappings
- **simple_search** - Search with keywords (no DSL required)
- **search** - Execute raw DSL queries (disabled by default)
- **get_cluster_health** - Get cluster health status
- **get_index_stats** - Get index statistics

## Security

- Read-only operations only
- Raw DSL queries disabled by default
- Results limited by max-result-size
- Simple search uses safe query construction

## Quick Start

```bash
mvn clean package -pl mcp-server-elasticsearch -am
java -jar target/mcp-server-elasticsearch-0.1.0-SNAPSHOT.jar
```

## Configuration

```yaml
mcp:
  elasticsearch:
    max-result-size: 100
    allow-raw-dsl: false

elasticsearch:
  uris: http://localhost:9200
```
