package io.github.liaolinyuan.javainframcp.jdbc.security;

import io.github.liaolinyuan.javainframcp.common.exception.McpSecurityException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Sanitizes and validates SQL queries for safe execution.
 */
public final class JdbcSqlSanitizer {

    private static final Pattern MULTI_STATEMENT = Pattern.compile(";\\s*\\S");
    private static final Pattern COMMENT_PATTERN = Pattern.compile("(--|/\\*|\\*/)");
    private static final Set<String> DANGEROUS_KEYWORDS = Set.of(
            "INFORMATION_SCHEMA", "LOAD_FILE", "INTO OUTFILE", "INTO DUMPFILE",
            "BENCHMARK", "SLEEP", "WAITFOR"
    );

    private JdbcSqlSanitizer() {
    }

    /**
     * Validate that SQL is safe for read-only execution.
     *
     * @throws McpSecurityException if SQL is not allowed
     */
    public static void validateReadOnlySql(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new McpValidationException("SQL cannot be empty");
        }

        // Check for multi-statement
        if (MULTI_STATEMENT.matcher(sql).find()) {
            throw new McpSecurityException("Multi-statement SQL is not allowed");
        }

        // Check for dangerous comments
        if (COMMENT_PATTERN.matcher(sql).find()) {
            throw new McpSecurityException("SQL comments are not allowed");
        }

        // Check SQL type
        JdbcSqlTypeDetector.SqlType type = JdbcSqlTypeDetector.detect(sql);
        if (!isAllowedReadOnlyType(type)) {
            throw new McpSecurityException(
                    "SQL type '" + type + "' is not allowed. Only SELECT, SHOW, DESCRIBE, EXPLAIN are permitted.");
        }

        // Check for dangerous keywords
        String upperSql = sql.toUpperCase();
        for (String keyword : DANGEROUS_KEYWORDS) {
            if (upperSql.contains(keyword)) {
                throw new McpSecurityException("SQL contains dangerous keyword: " + keyword);
            }
        }
    }

    /**
     * Validate that a table name is not in the blocked list.
     */
    public static void validateTableAccess(String tableName, List<String> blockedTables) {
        if (blockedTables == null || blockedTables.isEmpty()) {
            return;
        }
        String lowerName = tableName.toLowerCase();
        for (String blocked : blockedTables) {
            if (lowerName.equals(blocked.toLowerCase())) {
                throw new McpSecurityException("Access to table '" + tableName + "' is blocked");
            }
        }
    }

    private static boolean isAllowedReadOnlyType(JdbcSqlTypeDetector.SqlType type) {
        return type == JdbcSqlTypeDetector.SqlType.SELECT
                || type == JdbcSqlTypeDetector.SqlType.SHOW
                || type == JdbcSqlTypeDetector.SqlType.DESCRIBE
                || type == JdbcSqlTypeDetector.SqlType.EXPLAIN;
    }
}
