package io.github.liaolinyuan.javainframcp.kafka;

import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.kafka.config.KafkaMcpProperties;
import io.github.liaolinyuan.javainframcp.kafka.tools.KafkaTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for KafkaTools.
 *
 * <p>Tests that depend on a real Kafka cluster use Testcontainers (see IT classes).
 * This unit test class covers configuration-driven behavior and guard clauses
 * that do not require a running AdminClient.</p>
 */
class KafkaToolsTest {

    private KafkaMcpProperties kafkaProperties;
    private KafkaTools kafkaTools;

    @BeforeEach
    void setUp() {
        kafkaProperties = new KafkaMcpProperties();
        kafkaTools = new KafkaTools(kafkaProperties);
        // AdminClient is null by default (not initialized), which lets us test guard behavior
    }

    // ---- peek_messages: disabled by default ----

    @Test
    void peekMessages_shouldReturnErrorWhenDisabled() {
        kafkaProperties.setPeekEnabled(false);

        McpToolResponse response = kafkaTools.peekMessages("test-topic", 0, 0L, 10);
        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getError()).isNotNull();
        assertThat(response.getError().getMessage()).contains("disabled");
    }

    @Test
    void peekMessages_shouldThrowWhenEnabledButAdminClientNull() {
        kafkaProperties.setPeekEnabled(true);

        // AdminClient is null; should throw McpExternalSystemException
        assertThatThrownBy(() -> kafkaTools.peekMessages("test-topic", 0, 0L, 10))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("not initialized");
    }

    // ---- Guard clauses: null adminClient ----

    @Test
    void listTopics_shouldThrowWhenAdminClientNotInitialized() {
        assertThatThrownBy(() -> kafkaTools.listTopics(null))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("not initialized");
    }

    @Test
    void getTopicInfo_shouldThrowWhenAdminClientNotInitialized() {
        assertThatThrownBy(() -> kafkaTools.getTopicInfo("test-topic"))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("not initialized");
    }

    @Test
    void listConsumerGroups_shouldThrowWhenAdminClientNotInitialized() {
        assertThatThrownBy(() -> kafkaTools.listConsumerGroups(null))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("not initialized");
    }

    @Test
    void getConsumerGroupLag_shouldThrowWhenAdminClientNotInitialized() {
        assertThatThrownBy(() -> kafkaTools.getConsumerGroupLag("group", "topic"))
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("not initialized");
    }

    @Test
    void getClusterInfo_shouldThrowWhenAdminClientNotInitialized() {
        assertThatThrownBy(() -> kafkaTools.getClusterInfo())
                .isInstanceOf(McpExternalSystemException.class)
                .hasMessageContaining("not initialized");
    }

    // ---- Validation: empty required params ----

    @Test
    void getTopicInfo_shouldThrowWhenTopicEmpty() {
        assertThatThrownBy(() -> kafkaTools.getTopicInfo(""))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("topic");
    }

    @Test
    void getTopicInfo_shouldThrowWhenTopicNull() {
        assertThatThrownBy(() -> kafkaTools.getTopicInfo(null))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("topic");
    }

    @Test
    void getConsumerGroupLag_shouldThrowWhenGroupIdEmpty() {
        assertThatThrownBy(() -> kafkaTools.getConsumerGroupLag("", "topic"))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("groupId");
    }

    @Test
    void getConsumerGroupLag_shouldThrowWhenTopicEmpty() {
        assertThatThrownBy(() -> kafkaTools.getConsumerGroupLag("group", ""))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("topic");
    }

    @Test
    void peekMessages_shouldThrowWhenTopicEmpty() {
        kafkaProperties.setPeekEnabled(true);

        assertThatThrownBy(() -> kafkaTools.peekMessages("", 0, 0L, 10))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("topic");
    }

    // ---- Configuration defaults ----

    @Test
    void properties_shouldHaveCorrectDefaults() {
        KafkaMcpProperties props = new KafkaMcpProperties();
        assertThat(props.getAdminTimeoutSeconds()).isEqualTo(10);
        assertThat(props.isPeekEnabled()).isFalse();
        assertThat(props.getMaxPeekCount()).isEqualTo(20);
    }

    @Test
    void properties_shouldAllowCustomization() {
        KafkaMcpProperties props = new KafkaMcpProperties();
        props.setAdminTimeoutSeconds(30);
        props.setPeekEnabled(true);
        props.setMaxPeekCount(50);

        assertThat(props.getAdminTimeoutSeconds()).isEqualTo(30);
        assertThat(props.isPeekEnabled()).isTrue();
        assertThat(props.getMaxPeekCount()).isEqualTo(50);
    }
}
