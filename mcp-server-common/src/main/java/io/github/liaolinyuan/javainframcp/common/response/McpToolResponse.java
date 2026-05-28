package io.github.liaolinyuan.javainframcp.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

/**
 * Unified MCP tool response wrapper.
 * All tools return this structured JSON response.
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpToolResponse {

    private boolean success;
    private Object data;
    private McpResultMetadata metadata;
    private McpToolError error;
    private long durationMs;
    private String timestamp;

    public static McpToolResponse ok(Object data) {
        return McpToolResponse.builder()
                .success(true)
                .data(data)
                .timestamp(Instant.now().toString())
                .build();
    }

    public static McpToolResponse ok(Object data, long durationMs) {
        return McpToolResponse.builder()
                .success(true)
                .data(data)
                .durationMs(durationMs)
                .timestamp(Instant.now().toString())
                .build();
    }

    public static McpToolResponse ok(Object data, McpResultMetadata metadata, long durationMs) {
        return McpToolResponse.builder()
                .success(true)
                .data(data)
                .metadata(metadata)
                .durationMs(durationMs)
                .timestamp(Instant.now().toString())
                .build();
    }

    public static McpToolResponse error(McpErrorCode errorCode, String message) {
        return McpToolResponse.builder()
                .success(false)
                .error(McpToolError.builder()
                        .code(errorCode.getCode())
                        .message(message)
                        .build())
                .timestamp(Instant.now().toString())
                .build();
    }

    public static McpToolResponse error(McpErrorCode errorCode, String message, Object details) {
        return McpToolResponse.builder()
                .success(false)
                .error(McpToolError.builder()
                        .code(errorCode.getCode())
                        .message(message)
                        .details(details)
                        .build())
                .timestamp(Instant.now().toString())
                .build();
    }

    public static McpToolResponse error(String code, String message) {
        return McpToolResponse.builder()
                .success(false)
                .error(McpToolError.builder()
                        .code(code)
                        .message(message)
                        .build())
                .timestamp(Instant.now().toString())
                .build();
    }
}
