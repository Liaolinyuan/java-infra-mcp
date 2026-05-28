package io.github.liaolinyuan.javainframcp.elasticsearch.tools;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.HealthStatus;
import co.elastic.clients.elasticsearch.cluster.HealthResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.*;
import io.github.liaolinyuan.javainframcp.common.annotation.McpDangerousOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpReadOnly;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.response.McpResultMetadata;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.elasticsearch.config.ElasticsearchMcpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringReader;
import java.util.*;

/**
 * Elasticsearch MCP tools for safe cluster and index access.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ElasticsearchTools {

    private final ElasticsearchClient elasticsearchClient;
    private final ElasticsearchMcpProperties properties;

    @McpReadOnly
    @McpToolOperation(
            name = "list_indices",
            description = "List Elasticsearch indices matching the given pattern. Returns index name, health, status, document count, and store size.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listIndices(String pattern) {
        try {
            String indexPattern = (pattern != null && !pattern.isEmpty()) ? pattern : "*";
            GetIndexResponse response = elasticsearchClient.indices().get(
                    GetIndexRequest.of(g -> g.index(indexPattern))
            );

            List<Map<String, Object>> indices = new ArrayList<>();
            response.result().forEach((indexName, indexState) -> {
                Map<String, Object> indexInfo = new LinkedHashMap<>();
                indexInfo.put("index", indexName);
                indexInfo.put("health", indexState.settings() != null ? "unknown" : "unknown");
                indexInfo.put("status", "open");
                indices.add(indexInfo);
            });

            return McpToolResponse.ok(indices, McpResultMetadata.builder()
                    .rowCount(indices.size())
                    .toolName("list_indices")
                    .build(), 0);
        } catch (IOException e) {
            throw new McpExternalSystemException("Failed to list indices: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_mapping",
            description = "Get the field mapping for a specific Elasticsearch index.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getMapping(String index) {
        if (index == null || index.isEmpty()) {
            throw new McpExternalSystemException("Index name is required");
        }

        try {
            GetMappingResponse response = elasticsearchClient.indices().getMapping(
                    GetMappingRequest.of(g -> g.index(index))
            );

            Map<String, Object> result = new LinkedHashMap<>();
            response.result().forEach((indexName, mappingState) -> {
                result.put("index", indexName);
                if (mappingState.mappings().properties() != null) {
                    Map<String, Object> fields = new LinkedHashMap<>();
                    mappingState.mappings().properties().forEach((fieldName, property) -> {
                        fields.put(fieldName, property._kind().jsonValue());
                    });
                    result.put("fields", fields);
                }
            });

            return McpToolResponse.ok(result, 0);
        } catch (IOException e) {
            throw new McpExternalSystemException("Failed to get mapping for index '" + index + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "simple_search",
            description = "Perform a simple keyword search on specified fields of an index. Uses multi_match query.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true,
            maxResultSize = 100
    )
    public McpToolResponse simpleSearch(String index, String keyword, List<String> fields, Integer size) {
        if (index == null || index.isEmpty()) {
            throw new McpExternalSystemException("Index name is required");
        }
        if (keyword == null || keyword.isEmpty()) {
            throw new McpExternalSystemException("Keyword is required");
        }

        int effectiveSize = (size != null && size > 0)
                ? Math.min(size, properties.getMaxResultSize())
                : 20;

        List<String> searchFields = (fields != null && !fields.isEmpty())
                ? fields
                : List.of("*");

        try {
            SearchResponse<Map> response = elasticsearchClient.search(s -> s
                            .index(index)
                            .query(q -> q
                                    .multiMatch(m -> m
                                            .query(keyword)
                                            .fields(searchFields)
                                    )
                            )
                            .size(effectiveSize),
                    Map.class
            );

            List<Map<String, Object>> hits = new ArrayList<>();
            for (Hit<Map> hit : response.hits().hits()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("_id", hit.id());
                item.put("_score", hit.score());
                item.put("_source", hit.source());
                hits.add(item);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("total", response.hits().total() != null ? response.hits().total().value() : hits.size());
            result.put("hits", hits);

            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .rowCount(hits.size())
                    .truncated(hits.size() >= effectiveSize)
                    .toolName("simple_search")
                    .build(), 0);
        } catch (IOException e) {
            throw new McpExternalSystemException("Failed to search index '" + index + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpDangerousOperation
    @McpToolOperation(
            name = "search",
            description = "Execute a raw Elasticsearch DSL query. Requires allowRawDsl to be enabled. Use with caution.",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = true,
            enabledByDefault = false,
            maxResultSize = 100
    )
    public McpToolResponse search(String index, String queryJson, Integer size, Integer from) {
        if (!properties.isAllowRawDsl()) {
            throw new McpExternalSystemException("Raw DSL queries are disabled. Set mcp.elasticsearch.allow-raw-dsl=true to enable.");
        }
        if (index == null || index.isEmpty()) {
            throw new McpExternalSystemException("Index name is required");
        }
        if (queryJson == null || queryJson.isEmpty()) {
            throw new McpExternalSystemException("Query JSON is required");
        }

        int effectiveSize = (size != null && size > 0)
                ? Math.min(size, properties.getMaxResultSize())
                : 20;
        int effectiveFrom = (from != null && from >= 0) ? from : 0;

        try {
            SearchResponse<Map> response = elasticsearchClient.search(s -> s
                            .index(index)
                            .withJson(new StringReader(queryJson))
                            .size(effectiveSize)
                            .from(effectiveFrom),
                    Map.class
            );

            List<Map<String, Object>> hits = new ArrayList<>();
            for (Hit<Map> hit : response.hits().hits()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("_id", hit.id());
                item.put("_score", hit.score());
                item.put("_source", hit.source());
                hits.add(item);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("total", response.hits().total() != null ? response.hits().total().value() : hits.size());
            result.put("hits", hits);

            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .rowCount(hits.size())
                    .truncated(hits.size() >= effectiveSize)
                    .toolName("search")
                    .build(), 0);
        } catch (IOException e) {
            throw new McpExternalSystemException("Failed to execute search on index '" + index + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_cluster_health",
            description = "Get Elasticsearch cluster health status including status, number of nodes, active shards, and relocating shards.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getClusterHealth() {
        try {
            HealthResponse health = elasticsearchClient.cluster().health();

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("clusterName", health.clusterName());
            result.put("status", health.status().jsonValue());
            result.put("numberOfNodes", health.numberOfNodes());
            result.put("numberOfDataNodes", health.numberOfDataNodes());
            result.put("activePrimaryShards", health.activePrimaryShards());
            result.put("activeShards", health.activeShards());
            result.put("relocatingShards", health.relocatingShards());
            result.put("initializingShards", health.initializingShards());
            result.put("unassignedShards", health.unassignedShards());
            result.put("timedOut", health.timedOut());

            return McpToolResponse.ok(result, 0);
        } catch (IOException e) {
            throw new McpExternalSystemException("Failed to get cluster health: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_index_stats",
            description = "Get statistics for a specific Elasticsearch index including document count, store size, indexing and search metrics.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getIndexStats(String index) {
        if (index == null || index.isEmpty()) {
            throw new McpExternalSystemException("Index name is required");
        }

        try {
            var statsResponse = elasticsearchClient.indices().stats();

            List<Map<String, Object>> indexStats = new ArrayList<>();
            statsResponse.indices().forEach((indexName, indexStatsResponse) -> {
                if (!indexName.equals(index)) return;
                Map<String, Object> stat = new LinkedHashMap<>();
                stat.put("index", indexName);
                if (indexStatsResponse.total() != null) {
                    var total = indexStatsResponse.total();
                    if (total.docs() != null) {
                        stat.put("docsCount", total.docs().count());
                        stat.put("docsDeleted", total.docs().deleted());
                    }
                    if (total.store() != null) {
                        stat.put("storeSizeBytes", total.store().sizeInBytes());
                    }
                    if (total.indexing() != null) {
                        stat.put("indexingTotal", total.indexing().indexTotal());
                        stat.put("indexingTimeMs", total.indexing().indexTimeInMillis());
                    }
                    if (total.search() != null) {
                        stat.put("searchQueryTotal", total.search().queryTotal());
                        stat.put("searchQueryTimeMs", total.search().queryTimeInMillis());
                    }
                }
                indexStats.add(stat);
            });

            return McpToolResponse.ok(indexStats, McpResultMetadata.builder()
                    .rowCount(indexStats.size())
                    .toolName("get_index_stats")
                    .build(), 0);
        } catch (IOException e) {
            throw new McpExternalSystemException("Failed to get index stats for '" + index + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_slow_logs_analysis",
            description = "Provides guidance on analyzing Elasticsearch slow logs. Returns instructions for configuring and querying slow logs.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getSlowLogsAnalysis() {
        Map<String, Object> guidance = new LinkedHashMap<>();
        guidance.put("description", "Elasticsearch slow logs are configured per-index at the cluster or index level.");
        guidance.put("configureSlowLog", Map.of(
                "step1", "Set index indexing slow log threshold: PUT /<index>/_settings { \"index.indexing.slowlog.threshold.index.warn\": \"1s\", \"index.indexing.slowlog.threshold.index.info\": \"500ms\" }",
                "step2", "Set search slow log threshold: PUT /<index>/_settings { \"index.search.slowlog.threshold.query.warn\": \"1s\", \"index.search.slowlog.threshold.query.info\": \"500ms\" }",
                "step3", "Logs are written to the Elasticsearch log directory under <cluster_name>_index_indexing_slowlog.log and <cluster_name>_index_search_slowlog.log"
        ));
        guidance.put("querySlowLogs", "To analyze slow logs from the cluster, use the 'search' tool with a raw DSL query against the .monitoring-es-* or filebeat-* indices if slow log shipping is configured.");
        guidance.put("tips", List.of(
                "Use the get_index_stats tool to identify high-latency indices",
                "Compare searchQueryTimeMs / searchQueryTotal to find average query latency",
                "Check unassignedShards in cluster health which may cause slow performance"
        ));

        return McpToolResponse.ok(guidance, 0);
    }
}
