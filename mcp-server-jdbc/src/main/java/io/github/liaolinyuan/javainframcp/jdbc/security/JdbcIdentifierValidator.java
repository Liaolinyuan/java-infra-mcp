package io.github.liaolinyuan.javainframcp.jdbc.security;

import java.util.regex.Pattern;

/**
 * Validates SQL identifiers to prevent injection.
 */
public final class JdbcIdentifierValidator {

    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");
    private static final Pattern SAFE_SCHEMA = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_.]*$");

    private JdbcIdentifierValidator() {
    }

    /**
     * Validate that a table or column name is safe (no injection).
     */
    public static boolean isValidIdentifier(String identifier) {
        if (identifier == null || identifier.isEmpty()) {
            return false;
        }
        return SAFE_IDENTIFIER.matcher(identifier).matches();
    }

    /**
     * Validate that a schema name is safe.
     */
    public static boolean isValidSchema(String schema) {
        if (schema == null || schema.isEmpty()) {
            return true;
        }
        return SAFE_SCHEMA.matcher(schema).matches();
    }

    /**
     * Validate and throw if identifier is not safe.
     */
    public static void requireValidIdentifier(String identifier, String type) {
        if (!isValidIdentifier(identifier)) {
            throw new IllegalArgumentException(
                    "Invalid " + type + " identifier: '" + identifier + "'. Only alphanumeric characters and underscores are allowed.");
        }
    }
}
