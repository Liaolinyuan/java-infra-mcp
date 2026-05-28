package io.github.liaolinyuan.javainframcp.jdbc.security;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.show.ShowTablesStatement;

/**
 * Detects SQL statement type using JSqlParser.
 */
public final class JdbcSqlTypeDetector {

    private JdbcSqlTypeDetector() {
    }

    public enum SqlType {
        SELECT, SHOW, DESCRIBE, EXPLAIN,
        INSERT, UPDATE, DELETE, DROP, ALTER, CREATE, TRUNCATE, REPLACE,
        MERGE, GRANT, REVOKE, CALL, UNKNOWN
    }

    /**
     * Detect the type of SQL statement.
     */
    public static SqlType detect(String sql) {
        if (sql == null || sql.isBlank()) {
            return SqlType.UNKNOWN;
        }
        String trimmed = sql.trim().toUpperCase();

        // Quick checks for common statements
        if (trimmed.startsWith("SELECT") || trimmed.startsWith("WITH")) {
            return SqlType.SELECT;
        }
        if (trimmed.startsWith("SHOW")) {
            return SqlType.SHOW;
        }
        if (trimmed.startsWith("DESCRIBE") || trimmed.startsWith("DESC ")) {
            return SqlType.DESCRIBE;
        }
        if (trimmed.startsWith("EXPLAIN")) {
            return SqlType.EXPLAIN;
        }
        if (trimmed.startsWith("INSERT")) {
            return SqlType.INSERT;
        }
        if (trimmed.startsWith("UPDATE")) {
            return SqlType.UPDATE;
        }
        if (trimmed.startsWith("DELETE")) {
            return SqlType.DELETE;
        }
        if (trimmed.startsWith("DROP")) {
            return SqlType.DROP;
        }
        if (trimmed.startsWith("ALTER")) {
            return SqlType.ALTER;
        }
        if (trimmed.startsWith("CREATE")) {
            return SqlType.CREATE;
        }
        if (trimmed.startsWith("TRUNCATE")) {
            return SqlType.TRUNCATE;
        }
        if (trimmed.startsWith("REPLACE")) {
            return SqlType.REPLACE;
        }
        if (trimmed.startsWith("MERGE")) {
            return SqlType.MERGE;
        }
        if (trimmed.startsWith("GRANT")) {
            return SqlType.GRANT;
        }
        if (trimmed.startsWith("REVOKE")) {
            return SqlType.REVOKE;
        }
        if (trimmed.startsWith("CALL")) {
            return SqlType.CALL;
        }

        return SqlType.UNKNOWN;
    }

    /**
     * Check if the SQL is a read-only statement.
     */
    public static boolean isReadOnly(String sql) {
        SqlType type = detect(sql);
        return type == SqlType.SELECT || type == SqlType.SHOW
                || type == SqlType.DESCRIBE || type == SqlType.EXPLAIN;
    }
}
