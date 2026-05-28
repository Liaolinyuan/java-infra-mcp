# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial project structure
- mcp-server-common: unified response model, configuration, tool annotations, tool policy, audit logging, data masking, rate limiting, exception handling, AOP interception
- mcp-server-jdbc: JDBC tools for safe database querying (list_tables, describe_table, sample_rows, count_table, explain_query, execute_readonly_query)
- mcp-server-redis: Redis read-only tools (get_value, list_keys, get_key_info, get_server_info, analyze_memory, get_slow_log)
- mcp-server-kafka: Kafka cluster monitoring tools (list_topics, get_topic_info, list_consumer_groups, get_consumer_group_lag, get_cluster_info, peek_messages)
- mcp-server-elasticsearch: Elasticsearch query tools (list_indices, get_mapping, simple_search, search, get_cluster_health, get_index_stats)
- mcp-server-nacos: Nacos configuration and service discovery tools (get_namespace_list, list_configs, get_config, get_config_history, list_services, get_service_instances)
- mcp-server-xxl-job: XXL-JOB monitoring tools (list_job_groups, list_jobs, get_job_log, get_running_jobs, get_log_detail)
- GitHub Actions CI pipeline
- Docker support for all modules
- Comprehensive documentation

## [0.1.0] - 2025-01-01

### Added
- Initial release
