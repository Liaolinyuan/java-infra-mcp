package io.github.liaolinyuan.javainframcp.common.audit;

import lombok.Builder;
import lombok.Data;

/**
 * Context for audit logging, carrying request-level metadata.
 */
@Data
@Builder
public class McpAuditContext {

    private String traceId;
    private String clientName;
    private String remoteAddress;
}
