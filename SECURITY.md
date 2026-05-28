# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 0.1.x   | :white_check_mark: |

## Reporting a Vulnerability

If you discover a security vulnerability, please report it responsibly:

1. **Do NOT** open a public GitHub issue
2. Email the maintainer directly
3. Include a description of the vulnerability
4. Include steps to reproduce
5. We will respond within 48 hours

## Security Model

java-infra-mcp follows a **readonly-first, secure-by-default** model:

- All tools default to read-only operations
- Dangerous operations are disabled by default in production
- All tool calls are audited
- Sensitive data is automatically masked
- Rate limiting is enforced
- Tool access is controlled by policy

## Best Practices

When deploying java-infra-mcp:

1. **Use read-only database accounts** for JDBC connections
2. **Never connect AI agents to production write endpoints** without explicit configuration
3. **Enable audit logging** in all environments
4. **Review the tool risk matrix** before enabling tools
5. **Use environment-specific configuration** (dev/test/staging/prod)
6. **Rotate credentials regularly**
7. **Monitor audit logs** for suspicious activity

## Production Deployment

For production use:
- Deploy behind a secure gateway
- Use API key authentication
- Enable all security features (masking, audit, rate-limit)
- Restrict to read-only operations
- Monitor and alert on tool usage
