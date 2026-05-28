package io.github.liaolinyuan.javainframcp.common.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Table-structured result for SQL query results.
 */
@Data
@Builder
public class McpTableResult {

    private List<String> columns;
    private List<Map<String, Object>> rows;
    private int rowCount;
    private boolean truncated;
}
