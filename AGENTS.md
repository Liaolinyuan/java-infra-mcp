# AGENTS.md - java-infra-mcp

## 1. Project Goal

java-infra-mcp is a production-grade, security-first MCP Server toolset for Java backend infrastructure. It enables AI agents (Claude Desktop, Cursor, Codex, internal AI Agents) to safely access JDBC, Redis, Kafka, Elasticsearch, Nacos, XXL-JOB, and other common Java backend infrastructure in a controlled manner.

Target environments: local development, test/staging integration, production read-only diagnostics, AI-assisted on-call troubleshooting.

## 2. Coding Standards

- Java 17+, Spring Boot 3.x
- Package: `io.github.liaolinyuan.javainframcp.*`
- Maven multi-module, consistent versioning
- Short, focused methods
- Clear class and method naming
- Key classes must have JavaDoc
- No over-abstraction, no unnecessary design patterns
- Proper exception handling with traceId
- No sensitive data in logs
- All external calls must have timeouts
- Result sets must be size-limited

## 3. Security Principles

- **readonly-first**: Default to read-only operations
- **secure-by-default**: All dangerous operations disabled by default
- **audit-friendly**: Every tool call is audited
- **data masking**: Sensitive fields are automatically masked
- **rate limiting**: All tools are rate-limited
- **least privilege**: Use minimal-permission accounts for external systems

## 4. Testing Requirements

- JUnit 5 + AssertJ + Mockito
- Testcontainers for integration tests
- H2 for lightweight SQL tests
- MockWebServer/WireMock for HTTP-based modules
- All tests must pass `mvn -B clean verify`
- No tests that depend on real external services

## 5. Documentation Requirements

- Root README.md (English) and README.zh-CN.md (Chinese)
- Each module must have its own README.md
- docs/architecture.md, docs/security-model.md, docs/production-usage.md
- docs/claude-desktop.md, docs/deployment.md, docs/tool-risk-matrix.md, docs/roadmap.md
- CHANGELOG.md, CONTRIBUTING.md, SECURITY.md, CODE_OF_CONDUCT.md

## 6. Prohibited Actions

- **NEVER** generate code that does not compile
- **NEVER** leave core logic as TODO
- **NEVER** put sensitive information (passwords, tokens, keys) in logs
- **NEVER** output normal logs to stdout in stdio mode
- **NEVER** expose internal exception stack traces to MCP clients
- **NEVER** write hardcoded passwords or absolute local paths
- **NEVER** depend on real external services in tests
- **NEVER** fake external system responses
- **NEVER** claim "production-ready" if tests are failing
- **NEVER** skip tests to pretend success

## 7. Verification Commands

After each change:
```bash
# Compile check
mvn -B clean compile

# Unit tests
mvn -B test

# Full verification
mvn -B verify

# Single module
mvn -pl mcp-server-common -am test
```

## 8. Production-Ready Definition

A module is production-ready when:
1. `mvn -B clean verify` passes
2. All unit tests pass
3. Integration tests pass (or documented environment limitations)
4. Security policies are enforced (readonly-first, masking, audit, rate-limit)
5. Dangerous operations are disabled by default
6. README documents usage, security model, and limitations
7. Dockerfile builds successfully
8. No TODO in core logic
9. No sensitive data leakage in any code path

## 9. MCP Tool Design Specification

- Every tool method must be annotated with `@McpToolOperation`
- Read-only tools must be annotated with `@McpReadOnly`
- Write/dangerous tools must be annotated with `@McpDangerousOperation`
- All tools return structured `McpToolResponse` JSON
- Success responses include: success, data, metadata, durationMs, timestamp
- Error responses include: success, error.code, error.message, timestamp
- Tools must implement proper timeout, max-result-size, and audit

## 10. Commit Message Convention

```
<type>(<scope>): <subject>

Types: feat, fix, docs, style, refactor, test, chore
Scope: common, jdbc, redis, kafka, elasticsearch, nacos, xxl-job, ci, docs
Subject: imperative mood, lowercase, no period

Example:
feat(jdbc): implement execute_readonly_query tool with SQL sanitization
```
