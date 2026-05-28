package io.github.liaolinyuan.javainframcp.elasticsearch;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.ElasticsearchIndicesClient;
import co.elastic.clients.elasticsearch.indices.GetIndexRequest;
import co.elastic.clients.elasticsearch.indices.GetIndexResponse;
import co.elastic.clients.elasticsearch.indices.IndexState;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.elasticsearch.config.ElasticsearchMcpProperties;
import io.github.liaolinyuan.javainframcp.elasticsearch.tools.ElasticsearchTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ElasticsearchToolsTest {

    @Mock
    private ElasticsearchClient elasticsearchClient;

    @Mock
    private ElasticsearchIndicesClient indicesClient;

    private ElasticsearchTools elasticsearchTools;
    private ElasticsearchMcpProperties properties;

    @BeforeEach
    void setUp() {
        properties = new ElasticsearchMcpProperties();
        properties.setMaxResultSize(100);
        properties.setAllowRawDsl(false);
        elasticsearchTools = new ElasticsearchTools(elasticsearchClient, properties);
    }

    @Test
    void shouldListIndices() throws Exception {
        when(elasticsearchClient.indices()).thenReturn(indicesClient);
        when(indicesClient.get(any(GetIndexRequest.class))).thenReturn(
                GetIndexResponse.of(g -> g.result("test-index", IndexState.of(i -> i)))
        );

        McpToolResponse response = elasticsearchTools.listIndices("*");
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldRejectRawDslWhenDisabled() {
        properties.setAllowRawDsl(false);

        assertThatThrownBy(() -> elasticsearchTools.search("test-index", "{\"match_all\":{}}", 10, 0))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("disabled");
    }

    @Test
    void shouldRejectSearchWithNullIndex() {
        assertThatThrownBy(() -> elasticsearchTools.simpleSearch(null, "keyword", null, 10))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("Index name is required");
    }

    @Test
    void shouldRejectSearchWithNullKeyword() {
        assertThatThrownBy(() -> elasticsearchTools.simpleSearch("test-index", null, null, 10))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("Keyword is required");
    }

    @Test
    void shouldRejectGetMappingWithNullIndex() {
        assertThatThrownBy(() -> elasticsearchTools.getMapping(null))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("Index name is required");
    }

    @Test
    void shouldRejectGetIndexStatsWithNullIndex() {
        assertThatThrownBy(() -> elasticsearchTools.getIndexStats(null))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("Index name is required");
    }

    @Test
    void shouldGetSlowLogsAnalysis() {
        McpToolResponse response = elasticsearchTools.getSlowLogsAnalysis();
        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void properties_shouldHaveCorrectDefaults() {
        assertThat(properties.getMaxResultSize()).isEqualTo(100);
        assertThat(properties.isAllowRawDsl()).isFalse();
    }
}
