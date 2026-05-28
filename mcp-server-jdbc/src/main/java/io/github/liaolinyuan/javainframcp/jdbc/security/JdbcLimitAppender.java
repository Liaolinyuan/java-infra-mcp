package io.github.liaolinyuan.javainframcp.jdbc.security;

/**
 * Appends LIMIT clause to SQL queries for different databases.
 */
public final class JdbcLimitAppender {

    private JdbcLimitAppender() {
    }

    /**
     * Append a LIMIT clause to the SQL if it doesn't already have one.
     * Compatible with MySQL, PostgreSQL, and H2.
     */
    public static String appendLimit(String sql, int maxRows) {
        if (sql == null || maxRows <= 0) {
            return sql;
        }

        String upperSql = sql.trim().toUpperCase();

        // Don't append if already has LIMIT
        if (upperSql.contains("LIMIT ")) {
            return sql;
        }

        // Remove trailing semicolon
        String trimmed = sql.trim();
        if (trimmed.endsWith(";")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1).trim();
        }

        return trimmed + " LIMIT " + maxRows;
    }
}
