package io.github.liaolinyuan.javainframcp.common.rate;

/**
 * Thrown when rate limit is exceeded.
 */
public class McpRateLimitException extends RuntimeException {

    private final String toolName;
    private final int qps;

    public McpRateLimitException(String toolName, int qps) {
        super("Rate limit exceeded for tool '" + toolName + "' (QPS: " + qps + ")");
        this.toolName = toolName;
        this.qps = qps;
    }

    public String getToolName() {
        return toolName;
    }

    public int getQps() {
        return qps;
    }
}
