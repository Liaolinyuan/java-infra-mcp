# mcp-server-jdbc

MCP Server for safe JDBC database access. Enables AI agents to query databases in a controlled, read-only manner.

## Features

- **list_tables** - List database tables with metadata
- **describe_table** - Describe table structure (columns, types, keys, indexes)
- **sample_rows** - Sample data from tables with automatic limit
- **count_table** - Count total rows in a table
- **explain_query** - Get SQL execution plan
- **execute_readonly_query** - Execute read-only SQL queries

## Security

- All queries are validated for read-only operations
- Multi-statement SQL is blocked
- Dangerous SQL keywords are blocked
- SQL comments are blocked to prevent bypass
- Table access can be blocked via configuration
- Results are automatically masked for sensitive fields
- Query timeout and row limits are enforced

## Quick Start

### Build
```bash
mvn clean package -pl mcp-server-jdbc -am
```

### Run (stdio mode)
```bash
java -jar target/mcp-server-jdbc-0.1.0-SNAPSHOT.jar --spring.profiles.active=stdio
```

### Run (web mode)
```bash
java -jar target/mcp-server-jdbc-0.1.0-SNAPSHOT.jar --spring.profiles.active=web
```

## Configuration

```yaml
mcp:
  env: dev
  server:
    name: jdbc-mcp-server
    readonly-mode: true
  jdbc:
    allow-free-sql: false
    blocked-tables:
      - user_password
    query-timeout-seconds: 10
    max-rows: 100
    sample-rows: 20

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mydb
    username: readonly
    password: ${DB_PASSWORD}
```

## Docker

```bash
docker build -t java-infra-mcp/jdbc-server .
docker run -e SPRING_DATASOURCE_URL=jdbc:mysql://host:3306/db \
           -e SPRING_DATASOURCE_USERNAME=readonly \
           -e SPRING_DATASOURCE_PASSWORD=pass \
           -p 8080:8080 java-infra-mcp/jdbc-server
```

## Claude Desktop Config

See `examples/claude-desktop/jdbc.json` for configuration example.
