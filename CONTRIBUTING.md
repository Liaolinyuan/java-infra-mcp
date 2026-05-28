# Contributing to java-infra-mcp

Thank you for your interest in contributing to java-infra-mcp!

## How to Contribute

### Reporting Issues
- Use GitHub Issues to report bugs
- Include reproduction steps, expected behavior, and actual behavior
- Include Java version, OS, and relevant configuration

### Submitting Changes
1. Fork the repository
2. Create a feature branch from `main`
3. Make your changes following our coding standards
4. Add tests for new functionality
5. Ensure all tests pass: `mvn -B clean verify`
6. Submit a Pull Request

### Coding Standards
- Java 17+
- Follow existing code style
- All public methods must have JavaDoc
- No sensitive data in logs
- All external calls must have timeouts
- New tools must follow the `@McpToolOperation` annotation pattern

### Testing
- Unit tests for all new code
- Integration tests using Testcontainers where applicable
- No dependencies on real external services
- Tests must pass in CI

### Commit Messages
```
<type>(<scope>): <subject>

Types: feat, fix, docs, style, refactor, test, chore
Scope: common, jdbc, redis, kafka, elasticsearch, nacos, xxl-job, ci, docs
```

## Security

Please report security vulnerabilities privately via email. Do not open a public issue for security vulnerabilities.

## License

By contributing, you agree that your contributions will be licensed under the MIT License.
