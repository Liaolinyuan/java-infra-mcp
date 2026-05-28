package io.github.liaolinyuan.javainframcp.common.audit;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * Audit event record for a tool call.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpAuditEvent {

    private Instant timestamp;
    private String traceId;
    private String serverName;
    private String environment;
    private String toolName;
    private McpToolRiskLevel riskLevel;
    private boolean readonly;
    private String inputSummary;
    private McpAuditResult result;
    private long durationMs;
    private Integer rowsReturned;
    private String errorCode;
    private String errorMessage;
    private String clientName;
    private String remoteAddress;
}
