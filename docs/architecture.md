# Architecture

## Overview

java-infra-mcp is a modular MCP Server toolset built with Spring Boot and Spring AI MCP.

## Module Structure

```
java-infra-mcp/
├── mcp-server-common/      # Shared foundation (response models, security, audit, masking)
├── mcp-server-jdbc/        # JDBC database access
├── mcp-server-redis/       # Redis cache access
├── mcp-server-kafka/       # Kafka cluster monitoring
├── mcp-server-elasticsearch/ # Elasticsearch querying
├── mcp-server-nacos/       # Nacos config/service discovery
└── mcp-server-xxl-job/     # XXL-JOB task monitoring
```

## Dependency Graph

```
mcp-server-common (base)
├── mcp-server-jdbc
├── mcp-server-redis
├── mcp-server-kafka
├── mcp-server-elasticsearch
├── mcp-server-nacos
└── mcp-server-xxl-job
```

All infrastructure modules depend on `mcp-server-common` for shared security, audit, masking, and response handling.

## Transport Modes

### stdio Mode
- For Claude Desktop local use
- No web server started
- Logs go to stderr or files only
- No stdout pollution

### Web Mode
- For team/internal deployment
- Streamable HTTP or SSE transport
- Health/info/tools endpoints exposed
- API key authentication supported

### Prod Mode
- Read-only by default
- All security features enforced
- Dangerous operations disabled
- Full audit logging

## Security Architecture

1. **Tool Policy Layer**: Evaluates whether a tool can execute based on environment, risk level, and configuration
2. **Rate Limiting Layer**: Controls QPS per tool
3. **Audit Layer**: Logs every tool call with metadata
4. **Masking Layer**: Automatically masks sensitive data in results
5. **AOP Interceptor**: Orchestrates the above layers via aspect-oriented programming

## Data Flow

```
MCP Client Request
    → MCP Transport (stdio/HTTP)
    → Spring AI MCP Server
    → Tool Method (annotated with @McpToolOperation)
    → McpToolAspect (intercept)
        → Tool Policy Check
        → Rate Limit Check
        → Execute Tool
        → Mask Results
        → Audit Log
    → McpToolResponse (structured JSON)
    → MCP Client
```
