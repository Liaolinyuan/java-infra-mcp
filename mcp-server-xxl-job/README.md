# mcp-server-xxl-job

MCP Server for XXL-JOB task monitoring. Enables AI agents to inspect executors, jobs, and execution logs.

## Features

- **list_job_groups** - List executors
- **list_jobs** - List jobs with filters
- **get_job_log** - Get job execution logs
- **get_running_jobs** - Get currently running jobs
- **get_log_detail** - Get detailed execution log
- **trigger_job** - Trigger job execution (disabled by default)
- **start_job** - Start job (disabled by default)
- **stop_job** - Stop job (disabled by default)

## Security

- Read-only operations by default
- Write operations require explicit enable
- Cookie management with auto re-login
- Password never logged
- Request timeouts enforced

## Quick Start

```bash
mvn clean package -pl mcp-server-xxl-job -am
java -jar target/mcp-server-xxl-job-0.1.0-SNAPSHOT.jar
```

## Configuration

```yaml
mcp:
  xxl-job:
    write-tools-enabled: false
    request-timeout-ms: 5000

xxl-job:
  admin:
    url: http://localhost:8080/xxl-job-admin
    username: admin
    password: ${XXL_JOB_PASSWORD}
```
