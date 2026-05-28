# Claude Desktop Configuration

## JDBC Server

```json
{
  "mcpServers": {
    "java-infra-jdbc": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-server-jdbc/target/mcp-server-jdbc-0.1.0-SNAPSHOT.jar"
      ],
      "env": {
        "MCP_ENV": "dev",
        "SPRING_DATASOURCE_URL": "jdbc:mysql://localhost:3306/mydb",
        "SPRING_DATASOURCE_USERNAME": "readonly",
        "SPRING_DATASOURCE_PASSWORD": "your-password"
      }
    }
  }
}
```

## Redis Server

```json
{
  "mcpServers": {
    "java-infra-redis": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-server-redis/target/mcp-server-redis-0.1.0-SNAPSHOT.jar"
      ],
      "env": {
        "MCP_ENV": "dev",
        "SPRING_DATA_REDIS_HOST": "localhost",
        "SPRING_DATA_REDIS_PORT": "6379"
      }
    }
  }
}
```

## Kafka Server

```json
{
  "mcpServers": {
    "java-infra-kafka": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-server-kafka/target/mcp-server-kafka-0.1.0-SNAPSHOT.jar"
      ],
      "env": {
        "MCP_ENV": "dev",
        "SPRING_KAFKA_BOOTSTRAP_SERVERS": "localhost:9092"
      }
    }
  }
}
```

## Elasticsearch Server

```json
{
  "mcpServers": {
    "java-infra-elasticsearch": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-server-elasticsearch/target/mcp-server-elasticsearch-0.1.0-SNAPSHOT.jar"
      ],
      "env": {
        "MCP_ENV": "dev",
        "ELASTSEARCH_URIS": "http://localhost:9200"
      }
    }
  }
}
```

## Nacos Server

```json
{
  "mcpServers": {
    "java-infra-nacos": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-server-nacos/target/mcp-server-nacos-0.1.0-SNAPSHOT.jar"
      ],
      "env": {
        "MCP_ENV": "dev",
        "NACOS_SERVER_ADDR": "localhost:8848",
        "NACOS_USERNAME": "nacos",
        "NACOS_PASSWORD": "nacos"
      }
    }
  }
}
```

## XXL-JOB Server

```json
{
  "mcpServers": {
    "java-infra-xxljob": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-server-xxl-job/target/mcp-server-xxl-job-0.1.0-SNAPSHOT.jar"
      ],
      "env": {
        "MCP_ENV": "dev",
        "XXL_JOB_ADMIN_URL": "http://localhost:8080/xxl-job-admin",
        "XXL_JOB_USERNAME": "admin",
        "XXL_JOB_PASSWORD": "123456"
      }
    }
  }
}
```

## Notes

- Replace `/path/to/` with the actual path to the built JAR files
- Use `spring.profiles.active=stdio` for stdio mode
- Logs are written to `./logs/` directory by default
- In stdio mode, no normal logs are output to stdout
