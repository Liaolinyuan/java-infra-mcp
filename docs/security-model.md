# Security Model

## Core Principles

### 1. Readonly-First
All tools default to read-only operations. Write operations require explicit configuration.

### 2. Secure-by-Default
- Dangerous operations are disabled by default
- Production environment enforces strict security
- Sensitive data is automatically masked

### 3. Tool Policy
Every tool call goes through a policy evaluation:
- Is the tool enabled?
- Is it allowed in the current environment?
- Is readonly-mode blocking it?
- Does it hit blocked-tools?
- Is it in allowed-tools (if configured)?

### 4. Risk Levels
| Level | Description | Prod Default |
|-------|-------------|--------------|
| LOW | Metadata, health checks | Allowed |
| MEDIUM | Data sampling, limited queries | Allowed with audit |
| HIGH | Free-form queries, sensitive data | Requires explicit enable |
| CRITICAL | Destructive operations | Blocked |

### 5. Audit Logging
Every tool call is logged with:
- Timestamp, traceId, tool name
- Risk level, readonly flag
- Input summary (sanitized)
- Result summary, duration, row count
- Error code/message if failed

### 6. Data Masking
Sensitive fields are automatically masked:
- Phone: `138****1234`
- Email: `ab***@example.com`
- ID Card: `110101********1234`
- Credit Card: `**** **** **** 1234`
- Password/Secret/Token: `******`

### 7. Rate Limiting
- Default QPS per tool
- Configurable per-tool QPS
- Structured error response on limit exceeded

### 8. Production Restrictions
In production environment:
- `readonly-mode` is forced to `true`
- `masking.enabled` is forced to `true`
- `audit.enabled` is forced to `true`
- `rate-limit.enabled` is forced to `true`
- All HIGH/CRITICAL write operations are blocked by default
- Free SQL, raw ES DSL, Kafka peek are blocked by default

## Data Source Account Recommendations

| System | Recommended Permission |
|--------|----------------------|
| MySQL/PostgreSQL | Read-only replica account |
| Redis | Read-only commands only |
| Kafka | Consumer-only ACL |
| Elasticsearch | Read-only role |
| Nacos | Read-only access |
| XXL-JOB | Read-only API access |

## Security Disclaimer

This tool is designed for controlled access to infrastructure. Users are responsible for:
- Using appropriate account permissions
- Configuring security policies for their environment
- Monitoring audit logs
- Not exposing the MCP server to untrusted networks
