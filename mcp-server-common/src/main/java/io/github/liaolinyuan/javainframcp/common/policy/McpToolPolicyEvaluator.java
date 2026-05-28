package io.github.liaolinyuan.javainframcp.common.policy;

import io.github.liaolinyuan.javainframcp.common.annotation.McpEnvironment;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.config.McpSecurityProperties;
import io.github.liaolinyuan.javainframcp.common.config.McpServerProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Evaluates whether a tool call is allowed based on security policies.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class McpToolPolicyEvaluator {

    private final McpServerProperties serverProperties;
    private final McpSecurityProperties securityProperties;

    /**
     * Evaluate whether a tool call is allowed.
     */
    public McpToolAccessDecision evaluate(String toolName, McpToolOperation annotation) {
        if (!securityProperties.isEnabled()) {
            return McpToolAccessDecision.allowed(toolName);
        }

        // Check blocked tools
        List<String> blockedTools = securityProperties.getBlockedTools();
        if (blockedTools != null && blockedTools.contains(toolName)) {
            return McpToolAccessDecision.denied(toolName,
                    "Tool '" + toolName + "' is in the blocked tools list");
        }

        // Check allowed tools (if allowlist is configured)
        List<String> allowedTools = securityProperties.getAllowedTools();
        if (allowedTools != null && !allowedTools.isEmpty() && !allowedTools.contains(toolName)) {
            return McpToolAccessDecision.denied(toolName,
                    "Tool '" + toolName + "' is not in the allowed tools list");
        }

        // Check readonly mode
        if (serverProperties.isReadonlyMode() && !annotation.readonly()) {
            return McpToolAccessDecision.denied(toolName,
                    "Tool '" + toolName + "' is a write operation and readonly-mode is enabled");
        }

        // Check environment-specific restrictions
        McpEnvironment env = serverProperties.getEnv();
        if (env == McpEnvironment.PROD && securityProperties.isBlockDangerousOperationsInProd()) {
            // Block HIGH and CRITICAL write operations in production
            if (annotation.riskLevel().isHigherThan(McpToolRiskLevel.MEDIUM) && !annotation.readonly()) {
                return McpToolAccessDecision.denied(toolName,
                        "Tool '" + toolName + "' is a high-risk write operation blocked in production");
            }
        }

        return McpToolAccessDecision.allowed(toolName);
    }
}
