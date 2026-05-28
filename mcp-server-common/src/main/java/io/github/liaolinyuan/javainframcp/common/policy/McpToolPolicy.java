package io.github.liaolinyuan.javainframcp.common.policy;

import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import lombok.Builder;
import lombok.Data;

/**
 * Policy definition for a specific tool.
 */
@Data
@Builder
public class McpToolPolicy {

    private String toolName;
    private boolean enabled;
    private boolean readonly;
    private McpToolRiskLevel riskLevel;
    private boolean requireApproval;
}
