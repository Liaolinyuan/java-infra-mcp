package io.github.liaolinyuan.javainframcp.common.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.liaolinyuan.javainframcp.common.config.McpAuditProperties;
import io.github.liaolinyuan.javainframcp.common.config.McpServerProperties;
import io.github.liaolinyuan.javainframcp.common.masking.McpDataMasker;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Logs audit events to the dedicated audit logger.
 * Audit failures do not affect the main flow.
 */
@Slf4j
@Component
public class McpAuditLogger {

    private static final Logger auditLog = LoggerFactory.getLogger("MCP_AUDIT");

    private final McpAuditProperties auditProperties;
    private final McpServerProperties serverProperties;
    private final McpDataMasker dataMasker;
    private final ObjectMapper objectMapper;

    public McpAuditLogger(McpAuditProperties auditProperties,
                          McpServerProperties serverProperties,
                          McpDataMasker dataMasker,
                          ObjectMapper objectMapper) {
        this.auditProperties = auditProperties;
        this.serverProperties = serverProperties;
        this.dataMasker = dataMasker;
        this.objectMapper = objectMapper;
    }

    /**
     * Log an audit event. Failures are caught and logged but do not propagate.
     */
    public void log(McpAuditEvent event) {
        if (!auditProperties.isEnabled()) {
            return;
        }
        try {
            // Mask sensitive fields in the event
            McpAuditEvent maskedEvent = maskEvent(event);
            String json = objectMapper.writeValueAsString(maskedEvent);
            auditLog.info(json);
        } catch (Exception e) {
            log.warn("Failed to write audit log: {}", e.getMessage());
        }
    }

    private McpAuditEvent maskEvent(McpAuditEvent event) {
        if (event.getInputSummary() != null) {
            return McpAuditEvent.builder()
                    .timestamp(event.getTimestamp())
                    .traceId(event.getTraceId())
                    .serverName(event.getServerName())
                    .environment(event.getEnvironment())
                    .toolName(event.getToolName())
                    .riskLevel(event.getRiskLevel())
                    .readonly(event.isReadonly())
                    .inputSummary(dataMasker.maskString(event.getInputSummary()))
                    .result(event.getResult())
                    .durationMs(event.getDurationMs())
                    .rowsReturned(event.getRowsReturned())
                    .errorCode(event.getErrorCode())
                    .errorMessage(event.getErrorMessage())
                    .clientName(event.getClientName())
                    .remoteAddress(event.getRemoteAddress())
                    .build();
        }
        return event;
    }
}
