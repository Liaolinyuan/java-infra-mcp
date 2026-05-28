# mcp-server-nacos

MCP Server for Nacos configuration and service discovery. Enables AI agents to inspect configurations and services.

## Features

- **get_namespace_list** - List namespaces
- **list_configs** - List configurations
- **get_config** - Get configuration content (with masking)
- **get_config_history** - Get configuration history
- **list_services** - List registered services
- **get_service_instances** - Get service instances
- **publish_config** - Publish configuration (disabled by default)

## Security

- Read-only operations by default
- Sensitive configuration values are masked
- Write operations require explicit enable
- Nacos credentials are never logged

## Quick Start

```bash
mvn clean package -pl mcp-server-nacos -am
java -jar target/mcp-server-nacos-0.1.0-SNAPSHOT.jar
```

## Configuration

```yaml
mcp:
  nacos:
    write-tools-enabled: false
    sensitive-keywords:
      - password
      - secret
      - token

nacos:
  server-addr: localhost:8848
  username: nacos
  password: nacos
```
