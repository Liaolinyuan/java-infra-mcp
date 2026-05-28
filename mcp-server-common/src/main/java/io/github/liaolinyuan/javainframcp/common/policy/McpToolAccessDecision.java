package io.github.liaolinyuan.javainframcp.common.policy;

import lombok.Builder;
import lombok.Data;

/**
 * Decision result from tool policy evaluation.
 */
@Data
@Builder
public class McpToolAccessDecision {

    private boolean allowed;
    private String reason;
    private String toolName;

    public static McpToolAccessDecision allowed(String toolName) {
        return McpToolAccessDecision.builder()
                .allowed(true)
                .toolName(toolName)
                .build();
    }

    public static McpToolAccessDecision denied(String toolName, String reason) {
        return McpToolAccessDecision.builder()
                .allowed(false)
                .toolName(toolName)
                .reason(reason)
                .build();
    }
}
