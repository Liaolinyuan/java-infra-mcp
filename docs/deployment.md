# Deployment Guide

## Docker Deployment

### Build Images

Each module includes a Dockerfile. Build with:
```bash
# Build JDBC server
docker build -t java-infra-mcp/jdbc-server:latest mcp-server-jdbc/

# Build Redis server
docker build -t java-infra-mcp/redis-server:latest mcp-server-redis/

# Build Kafka server
docker build -t java-infra-mcp/kafka-server:latest mcp-server-kafka/

# Build Elasticsearch server
docker build -t java-infra-mcp/elasticsearch-server:latest mcp-server-elasticsearch/

# Build Nacos server
docker build -t java-infra-mcp/nacos-server:latest mcp-server-nacos/

# Build XXL-JOB server
docker build -t java-infra-mcp/xxljob-server:latest mcp-server-xxl-job/
```

### Docker Compose

Example compose files are provided in `examples/docker-compose/`:
- `docker-compose-jdbc-redis.yml` - MySQL + Redis + their MCP servers
- `docker-compose-kafka.yml` - Kafka + its MCP server
- `docker-compose-elasticsearch.yml` - Elasticsearch + its MCP server
- `docker-compose-nacos-xxl-job.yml` - Nacos + XXL-JOB + their MCP servers

## Kubernetes Deployment

### ConfigMap
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: jdbc-mcp-config
data:
  MCP_ENV: "prod"
  MCP_SERVER_READONLY_MODE: "true"
  MCP_JDBC_ALLOW_FREE_SQL: "false"
```

### Secret
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: jdbc-mcp-secret
type: Opaque
stringData:
  SPRING_DATASOURCE_URL: "jdbc:mysql://read-replica:3306/mydb"
  SPRING_DATASOURCE_USERNAME: "readonly"
  SPRING_DATASOURCE_PASSWORD: "your-password"
```

### Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: jdbc-mcp-server
spec:
  replicas: 2
  selector:
    matchLabels:
      app: jdbc-mcp-server
  template:
    metadata:
      labels:
        app: jdbc-mcp-server
    spec:
      containers:
        - name: jdbc-mcp-server
          image: java-infra-mcp/jdbc-server:latest
          ports:
            - containerPort: 8080
          envFrom:
            - configMapRef:
                name: jdbc-mcp-config
            - secretRef:
                name: jdbc-mcp-secret
          livenessProbe:
            httpGet:
              path: /mcp/health
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 10
          readinessProbe:
            httpGet:
              path: /mcp/health
              port: 8080
            initialDelaySeconds: 10
            periodSeconds: 5
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `MCP_ENV` | Environment (dev/test/staging/prod) | dev |
| `MCP_SERVER_READONLY_MODE` | Force read-only mode | false |
| `MCP_SERVER_MAX_RESULT_SIZE` | Max results per query | 100 |
| `MCP_SECURITY_ENABLED` | Enable security policies | true |
| `MCP_AUDIT_ENABLED` | Enable audit logging | true |
| `MCP_MASKING_ENABLED` | Enable data masking | true |
| `MCP_RATE_LIMIT_ENABLED` | Enable rate limiting | true |
| `SPRING_PROFILES_ACTIVE` | Spring profiles | stdio,dev |
