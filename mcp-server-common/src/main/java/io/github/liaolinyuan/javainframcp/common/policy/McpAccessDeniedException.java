package io.github.liaolinyuan.javainframcp.common.policy;

/**
 * Thrown when a tool access is denied by policy.
 */
public class McpAccessDeniedException extends RuntimeException {

    private final String toolName;
    private final String reason;

    public McpAccessDeniedException(String toolName, String reason) {
        super("Access denied for tool '" + toolName + "': " + reason);
        this.toolName = toolName;
        this.reason = reason;
    }

    public String getToolName() {
        return toolName;
    }

    public String getReason() {
        return reason;
    }
}
