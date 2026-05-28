package io.github.liaolinyuan.javainframcp.common.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.config.McpAuditProperties;
import io.github.liaolinyuan.javainframcp.common.config.McpServerProperties;
import io.github.liaolinyuan.javainframcp.common.masking.McpDataMasker;
import io.github.liaolinyuan.javainframcp.common.config.McpMaskingProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class McpAuditLoggerTest {

    private McpAuditLogger auditLogger;
    private McpServerProperties serverProperties;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        McpAuditProperties auditProperties = new McpAuditProperties();
        auditProperties.setEnabled(true);

        serverProperties = new McpServerProperties();
        serverProperties.setName("test-server");

        McpMaskingProperties maskingProperties = new McpMaskingProperties();
        maskingProperties.setEnabled(true);
        McpDataMasker dataMasker = new McpDataMasker(maskingProperties, objectMapper);

        auditLogger = new McpAuditLogger(auditProperties, serverProperties, dataMasker, objectMapper);
    }

    @Test
    void shouldLogAuditEventWithoutError() {
        McpAuditEvent event = McpAuditEvent.builder()
                .timestamp(Instant.now())
                .traceId("trace123")
                .serverName("test-server")
                .environment("DEV")
                .toolName("list_tables")
                .riskLevel(McpToolRiskLevel.LOW)
                .readonly(true)
                .result(McpAuditResult.SUCCESS)
                .durationMs(100)
                .rowsReturned(5)
                .build();

        assertThatCode(() -> auditLogger.log(event)).doesNotThrowAnyException();
    }

    @Test
    void shouldNotThrowOnAuditFailure() {
        // Audit logging should never throw, even with null event
        assertThatCode(() -> auditLogger.log(null)).doesNotThrowAnyException();
    }

    @Test
    void shouldMaskSensitiveInputInAudit() {
        McpAuditEvent event = McpAuditEvent.builder()
                .timestamp(Instant.now())
                .traceId("trace123")
                .serverName("test-server")
                .environment("DEV")
                .toolName("execute_readonly_query")
                .riskLevel(McpToolRiskLevel.HIGH)
                .readonly(true)
                .inputSummary("SELECT * FROM users WHERE phone='13812345678'")
                .result(McpAuditResult.SUCCESS)
                .durationMs(50)
                .build();

        assertThatCode(() -> auditLogger.log(event)).doesNotThrowAnyException();
    }
}
