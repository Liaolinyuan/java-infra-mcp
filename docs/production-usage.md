# Production Usage Guide

## Environment-Specific Configuration

### Development Environment
```yaml
mcp:
  env: dev
  server:
    readonly-mode: false
  jdbc:
    allow-free-sql: true
```
- Full access for debugging
- Free SQL queries allowed
- Write operations available

### Test/Staging Environment
```yaml
mcp:
  env: test
  server:
    readonly-mode: true
  jdbc:
    allow-free-sql: true
```
- Read-only by default
- Free SQL for investigation
- Write operations require explicit enable

### Production Environment
```yaml
mcp:
  env: prod
  server:
    readonly-mode: true
    max-result-size: 50
  security:
    readonly-first: true
    block-dangerous-operations-in-prod: true
  audit:
    enabled: true
  masking:
    enabled: true
  rate-limit:
    enabled: true
    default-qps: 5
```
- Forced read-only
- All security features enforced
- Aggressive rate limiting
- Full audit trail

## Recommended Architecture

```
AI Client (Claude/Cursor/Internal Agent)
    ↓
MCP Gateway (API Key Auth, Rate Limiting)
    ↓
java-infra-mcp (Security Policies, Audit)
    ↓
Read-Only Replica / Observability Platform
```

**Never** connect AI agents directly to production primary databases.

## Deployment

### Docker
```bash
docker run -d \
  -e MCP_ENV=prod \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://read-replica:3306/mydb \
  -e SPRING_DATASOURCE_USERNAME=readonly \
  -e SPRING_DATASOURCE_PASSWORD=*** \
  -p 8080:8080 \
  java-infra-mcp/jdbc-server:latest
```

### Kubernetes
Use ConfigMaps and Secrets for configuration. Deploy with read-only service accounts.

## Prohibited Actions

1. Do NOT connect AI to production primary database with write access
2. Do NOT enable write operations in production without audit
3. Do NOT bypass the MCP Gateway security layer
4. Do NOT expose the MCP server to the public internet
5. Do NOT share credentials between environments
6. Do NOT disable audit logging in production
