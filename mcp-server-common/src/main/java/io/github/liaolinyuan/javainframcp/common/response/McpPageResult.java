package io.github.liaolinyuan.javainframcp.common.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Paginated result wrapper.
 */
@Data
@Builder
public class McpPageResult<T> {

    private List<T> items;
    private int pageNo;
    private int pageSize;
    private long total;
    private boolean hasMore;
}
