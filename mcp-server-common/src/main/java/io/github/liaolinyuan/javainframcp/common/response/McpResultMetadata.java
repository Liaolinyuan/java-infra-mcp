package io.github.liaolinyuan.javainframcp.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

/**
 * Metadata attached to tool responses.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpResultMetadata {

    private Integer rowCount;
    private Boolean truncated;
    private String toolName;
    private String traceId;
}
