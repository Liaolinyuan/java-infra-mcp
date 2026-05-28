# java-infra-mcp

Production-grade MCP Server toolset for Java backend infrastructure.

## Overview

java-infra-mcp enables AI agents (Claude Desktop, Cursor, Codex, internal AI Agents) to safely access Java backend infrastructure including JDBC databases, Redis, Kafka, Elasticsearch, Nacos, and XXL-JOB in a controlled, read-only manner.

## Why java-infra-mcp?

- **Safe by Default**: Read-only operations, automatic data masking, rate limiting
- **Production Ready**: Audit logging, tool policies, environment-aware security
- **Modular**: Use only the modules you need
- **Standard**: Built on Spring Boot and Spring AI MCP

## Supported Modules

| Module | Description | Status |
|--------|-------------|--------|
| mcp-server-common | Shared foundation (security, audit, masking) | Ready |
| mcp-server-jdbc | JDBC database access | Ready |
| mcp-server-redis | Redis cache inspection | Ready |
| mcp-server-kafka | Kafka cluster monitoring | Ready |
| mcp-server-elasticsearch | Elasticsearch querying | Ready |
| mcp-server-nacos | Nacos config/service discovery | Ready |
| mcp-server-xxl-job | XXL-JOB task monitoring | Ready |

## Security Model

- **Readonly-First**: All tools default to read-only
- **Secure-by-Default**: Dangerous operations disabled in production
- **Audit-Friendly**: Every tool call is logged
- **Data Masking**: Sensitive fields automatically masked
- **Rate Limiting**: All tools are rate-limited
- **Tool Policy**: Environment-aware access control

## Quick Start

### Build
```bash
mvn clean package -DskipTests
```

### Run JDBC Server (stdio mode)
```bash
java -jar mcp-server-jdbc/target/mcp-server-jdbc-0.1.0-SNAPSHOT.jar \
  --spring.profiles.active=stdio \
  --SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/mydb \
  --SPRING_DATASOURCE_USERNAME=readonly \
  --SPRING_DATASOURCE_PASSWORD=pass
```

### Run JDBC Server (web mode)
```bash
java -jar mcp-server-jdbc/target/mcp-server-jdbc-0.1.0-SNAPSHOT.jar \
  --spring.profiles.active=web
```

## Claude Desktop Configuration

See `examples/claude-desktop/` for configuration examples for each module.

## Documentation

- [Architecture](docs/architecture.md)
- [Security Model](docs/security-model.md)
- [Production Usage](docs/production-usage.md)
- [Claude Desktop Setup](docs/claude-desktop.md)
- [Deployment Guide](docs/deployment.md)
- [Tool Risk Matrix](docs/tool-risk-matrix.md)
- [Roadmap](docs/roadmap.md)

## License

[MIT](LICENSE)
