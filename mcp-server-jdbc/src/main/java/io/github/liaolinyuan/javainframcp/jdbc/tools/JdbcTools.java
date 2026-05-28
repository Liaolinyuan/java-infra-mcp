package io.github.liaolinyuan.javainframcp.jdbc.tools;

import io.github.liaolinyuan.javainframcp.common.annotation.McpDangerousOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpReadOnly;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;
import io.github.liaolinyuan.javainframcp.common.response.McpResultMetadata;
import io.github.liaolinyuan.javainframcp.common.response.McpTableResult;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.jdbc.config.JdbcMcpProperties;
import io.github.liaolinyuan.javainframcp.jdbc.security.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * JDBC MCP tools for safe database access.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JdbcTools {

    private final JdbcTemplate jdbcTemplate;
    private final JdbcMcpProperties jdbcProperties;

    @McpReadOnly
    @McpToolOperation(
            name = "list_tables",
            description = "List database tables with their schema, type, and remarks",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listTables(String schema, String pattern) {
        try {
            List<Map<String, Object>> tables = new ArrayList<>();
            Connection connection = jdbcTemplate.getDataSource().getConnection();
            DatabaseMetaData metaData = connection.getMetaData();

            String schemaPattern = (schema != null && !schema.isEmpty()) ? schema : null;
            String tablePattern = (pattern != null && !pattern.isEmpty()) ? pattern : "%";

            try (ResultSet rs = metaData.getTables(null, schemaPattern, tablePattern, null)) {
                while (rs.next()) {
                    Map<String, Object> table = new LinkedHashMap<>();
                    table.put("tableName", rs.getString("TABLE_NAME"));
                    table.put("schema", rs.getString("TABLE_SCHEM"));
                    table.put("tableType", rs.getString("TABLE_TYPE"));
                    table.put("remarks", rs.getString("REMARKS"));
                    tables.add(table);
                }
            }
            connection.close();

            return McpToolResponse.ok(tables, McpResultMetadata.builder()
                    .rowCount(tables.size())
                    .toolName("list_tables")
                    .build(), 0);

        } catch (SQLException e) {
            throw new McpExternalSystemException("Failed to list tables: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "describe_table",
            description = "Describe table structure including columns, types, keys, and indexes",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse describeTable(String tableName, String schema) {
        JdbcIdentifierValidator.requireValidIdentifier(tableName, "table");
        if (schema != null && !schema.isEmpty()) {
            JdbcIdentifierValidator.requireValidIdentifier(schema, "schema");
        }

        try {
            Connection connection = jdbcTemplate.getDataSource().getConnection();
            DatabaseMetaData metaData = connection.getMetaData();

            Map<String, Object> result = new LinkedHashMap<>();

            // Get columns
            List<Map<String, Object>> columns = new ArrayList<>();
            try (ResultSet rs = metaData.getColumns(null, schema, tableName, null)) {
                while (rs.next()) {
                    Map<String, Object> column = new LinkedHashMap<>();
                    column.put("name", rs.getString("COLUMN_NAME"));
                    column.put("type", rs.getString("TYPE_NAME"));
                    column.put("size", rs.getInt("COLUMN_SIZE"));
                    column.put("nullable", rs.getInt("NULLABLE") == DatabaseMetaData.columnNullable);
                    column.put("defaultValue", rs.getString("COLUMN_DEF"));
                    column.put("remarks", rs.getString("REMARKS"));
                    columns.add(column);
                }
            }
            result.put("columns", columns);

            // Get primary keys
            List<String> primaryKeys = new ArrayList<>();
            try (ResultSet rs = metaData.getPrimaryKeys(null, schema, tableName)) {
                while (rs.next()) {
                    primaryKeys.add(rs.getString("COLUMN_NAME"));
                }
            }
            result.put("primaryKeys", primaryKeys);

            // Get indexes
            List<Map<String, Object>> indexes = new ArrayList<>();
            try (ResultSet rs = metaData.getIndexInfo(null, schema, tableName, false, false)) {
                while (rs.next()) {
                    Map<String, Object> index = new LinkedHashMap<>();
                    index.put("name", rs.getString("INDEX_NAME"));
                    index.put("column", rs.getString("COLUMN_NAME"));
                    index.put("unique", !rs.getBoolean("NON_UNIQUE"));
                    indexes.add(index);
                }
            }
            result.put("indexes", indexes);

            connection.close();
            return McpToolResponse.ok(result, 0);

        } catch (SQLException e) {
            throw new McpExternalSystemException("Failed to describe table: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "sample_rows",
            description = "Sample rows from a table with automatic limit and masking",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true,
            maxResultSize = 100
    )
    public McpToolResponse sampleRows(String tableName, String schema, Integer limit) {
        JdbcIdentifierValidator.requireValidIdentifier(tableName, "table");

        int effectiveLimit = (limit != null && limit > 0)
                ? Math.min(limit, jdbcProperties.getSampleRows())
                : jdbcProperties.getSampleRows();

        String qualifiedName = buildQualifiedName(tableName, schema);
        String sql = "SELECT * FROM " + qualifiedName + " LIMIT " + effectiveLimit;

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            return McpToolResponse.ok(rows, McpResultMetadata.builder()
                    .rowCount(rows.size())
                    .truncated(rows.size() >= effectiveLimit)
                    .toolName("sample_rows")
                    .build(), 0);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to sample rows: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "count_table",
            description = "Count total rows in a table",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse countTable(String tableName, String schema) {
        JdbcIdentifierValidator.requireValidIdentifier(tableName, "table");

        String qualifiedName = buildQualifiedName(tableName, schema);
        String sql = "SELECT COUNT(*) AS cnt FROM " + qualifiedName;

        try {
            Long count = jdbcTemplate.queryForObject(sql, Long.class);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("tableName", tableName);
            result.put("count", count);
            return McpToolResponse.ok(result, 0);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to count table: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "explain_query",
            description = "Explain SQL execution plan (SELECT only)",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse explainQuery(String sql) {
        JdbcSqlSanitizer.validateReadOnlySql(sql);

        JdbcSqlTypeDetector.SqlType type = JdbcSqlTypeDetector.detect(sql);
        if (type != JdbcSqlTypeDetector.SqlType.SELECT) {
            throw new McpValidationException("EXPLAIN is only supported for SELECT queries");
        }

        String explainSql = "EXPLAIN " + sql;
        try {
            List<Map<String, Object>> plan = jdbcTemplate.queryForList(explainSql);
            return McpToolResponse.ok(plan, McpResultMetadata.builder()
                    .rowCount(plan.size())
                    .toolName("explain_query")
                    .build(), 0);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to explain query: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "execute_readonly_query",
            description = "Execute a read-only SQL query (SELECT/SHOW/DESCRIBE/EXPLAIN only)",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = true,
            maxResultSize = 100
    )
    public McpToolResponse executeReadonlyQuery(String sql, Integer maxRows) {
        // Validate SQL safety
        JdbcSqlSanitizer.validateReadOnlySql(sql);

        // Append limit
        int effectiveMaxRows = (maxRows != null && maxRows > 0)
                ? Math.min(maxRows, jdbcProperties.getMaxRows())
                : jdbcProperties.getMaxRows();

        String limitedSql = JdbcLimitAppender.appendLimit(sql, effectiveMaxRows);

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(limitedSql);
            return McpToolResponse.ok(rows, McpResultMetadata.builder()
                    .rowCount(rows.size())
                    .truncated(rows.size() >= effectiveMaxRows)
                    .toolName("execute_readonly_query")
                    .build(), 0);
        } catch (Exception e) {
            throw new McpExternalSystemException("Query execution failed: " + e.getMessage(), e);
        }
    }

    private String buildQualifiedName(String tableName, String schema) {
        if (schema != null && !schema.isEmpty()) {
            return schema + "." + tableName;
        }
        return tableName;
    }
}
