# java-infra-mcp

面向 Java 后端基础设施的生产级 MCP Server 工具集。

## 概述

java-infra-mcp 让 AI 代理（Claude Desktop、Cursor、Codex、内部 AI Agent）以受控的只读方式访问 Java 后端基础设施，包括 JDBC 数据库、Redis、Kafka、Elasticsearch、Nacos 和 XXL-JOB。

## 为什么需要 java-infra-mcp？

- **默认安全**：只读操作、自动数据脱敏、限流
- **生产可用**：审计日志、工具策略、环境感知安全
- **模块化**：只使用需要的模块
- **标准化**：基于 Spring Boot 和 Spring AI MCP 构建

## 适用场景

- 本地开发排查
- 测试/预发环境联调
- 生产环境只读诊断
- AI 辅助值班排障
- Java 后端基础设施状态分析

## 不建议用于

- 让 AI 直接连接生产主库高权限账号
- 让 AI 自动执行生产写操作
- 绕过公司现有权限系统
- 替代审计、审批和变更流程
- 暴露敏感数据给不可信 MCP Client

## 支持模块

| 模块 | 描述 | 状态 |
|------|------|------|
| mcp-server-common | 公共基础（安全、审计、脱敏） | 就绪 |
| mcp-server-jdbc | JDBC 数据库访问 | 就绪 |
| mcp-server-redis | Redis 缓存查看 | 就绪 |
| mcp-server-kafka | Kafka 集群监控 | 就绪 |
| mcp-server-elasticsearch | Elasticsearch 查询 | 就绪 |
| mcp-server-nacos | Nacos 配置/服务发现 | 就绪 |
| mcp-server-xxl-job | XXL-JOB 任务监控 | 就绪 |

## 安全模型

- **只读优先**：所有工具默认只读
- **默认安全**：生产环境禁用危险操作
- **可审计**：每次工具调用都有日志
- **数据脱敏**：敏感字段自动脱敏
- **限流**：所有工具都有频率限制
- **工具策略**：环境感知的访问控制

## 快速开始

### 构建
```bash
mvn clean package -DskipTests
```

### 运行 JDBC 服务器（stdio 模式）
```bash
java -jar mcp-server-jdbc/target/mcp-server-jdbc-0.1.0-SNAPSHOT.jar \
  --spring.profiles.active=stdio \
  --SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/mydb \
  --SPRING_DATASOURCE_USERNAME=readonly \
  --SPRING_DATASOURCE_PASSWORD=pass
```

## Claude Desktop 配置

参见 `examples/claude-desktop/` 目录中的配置示例。

## 文档

- [架构设计](docs/architecture.md)
- [安全模型](docs/security-model.md)
- [生产使用指南](docs/production-usage.md)
- [Claude Desktop 配置](docs/claude-desktop.md)
- [部署指南](docs/deployment.md)
- [工具风险矩阵](docs/tool-risk-matrix.md)
- [开发路线图](docs/roadmap.md)

## 许可证

[MIT](LICENSE)
