# Tool Risk Matrix

## JDBC Module (mcp-server-jdbc)

| Tool | Risk Level | Read-Only | Prod Default | Description |
|------|-----------|-----------|--------------|-------------|
| list_tables | LOW | Yes | Allowed | List database tables |
| describe_table | LOW | Yes | Allowed | Describe table structure |
| sample_rows | MEDIUM | Yes | Allowed (masked) | Sample table data |
| count_table | MEDIUM | Yes | Allowed | Count table rows |
| explain_query | MEDIUM | Yes | Allowed | Explain SQL execution plan |
| execute_readonly_query | HIGH | Yes | Blocked (unless allow-free-sql=true) | Execute read-only SQL |

## Redis Module (mcp-server-redis)

| Tool | Risk Level | Read-Only | Prod Default | Description |
|------|-----------|-----------|--------------|-------------|
| get_value | MEDIUM | Yes | Allowed | Get key value |
| list_keys | MEDIUM | Yes | Allowed | List keys by pattern |
| get_key_info | LOW | Yes | Allowed | Get key metadata |
| get_server_info | LOW | Yes | Allowed | Get Redis server info |
| analyze_memory | HIGH | Yes | Blocked (rate-limited) | Analyze memory usage |
| get_slow_log | MEDIUM | Yes | Allowed | Get slow log entries |
| set_value | HIGH | No | Blocked | Set key value |
| delete_key | HIGH | No | Blocked | Delete key |
| flush_db | CRITICAL | No | Blocked (always) | Flush database |

## Kafka Module (mcp-server-kafka)

| Tool | Risk Level | Read-Only | Prod Default | Description |
|------|-----------|-----------|--------------|-------------|
| list_topics | LOW | Yes | Allowed | List Kafka topics |
| get_topic_info | MEDIUM | Yes | Allowed | Get topic details |
| list_consumer_groups | LOW | Yes | Allowed | List consumer groups |
| get_consumer_group_lag | MEDIUM | Yes | Allowed | Get consumer lag |
| get_cluster_info | LOW | Yes | Allowed | Get cluster info |
| peek_messages | HIGH | Yes | Blocked | Peek at messages |

## Elasticsearch Module (mcp-server-elasticsearch)

| Tool | Risk Level | Read-Only | Prod Default | Description |
|------|-----------|-----------|--------------|-------------|
| list_indices | LOW | Yes | Allowed | List indices |
| get_mapping | LOW | Yes | Allowed | Get index mapping |
| simple_search | MEDIUM | Yes | Allowed | Search with keywords |
| search | HIGH | Yes | Blocked (unless allow-raw-dsl=true) | Raw DSL search |
| get_cluster_health | LOW | Yes | Allowed | Get cluster health |
| get_index_stats | LOW | Yes | Allowed | Get index statistics |
| get_slow_logs_analysis | LOW | Yes | Allowed | Slow log guidance |

## Nacos Module (mcp-server-nacos)

| Tool | Risk Level | Read-Only | Prod Default | Description |
|------|-----------|-----------|--------------|-------------|
| get_namespace_list | LOW | Yes | Allowed | List namespaces |
| list_configs | LOW | Yes | Allowed | List configurations |
| get_config | MEDIUM | Yes | Allowed (masked) | Get config content |
| get_config_history | MEDIUM | Yes | Allowed | Get config history |
| list_services | LOW | Yes | Allowed | List services |
| get_service_instances | LOW | Yes | Allowed | Get service instances |
| publish_config | HIGH | No | Blocked | Publish configuration |

## XXL-JOB Module (mcp-server-xxl-job)

| Tool | Risk Level | Read-Only | Prod Default | Description |
|------|-----------|-----------|--------------|-------------|
| list_job_groups | LOW | Yes | Allowed | List executors |
| list_jobs | LOW | Yes | Allowed | List jobs |
| get_job_log | MEDIUM | Yes | Allowed | Get job execution logs |
| get_running_jobs | MEDIUM | Yes | Allowed | Get running jobs |
| get_log_detail | MEDIUM | Yes | Allowed (masked) | Get log detail |
| trigger_job | HIGH | No | Blocked | Trigger job execution |
| start_job | HIGH | No | Blocked | Start job |
| stop_job | HIGH | No | Blocked | Stop job |
