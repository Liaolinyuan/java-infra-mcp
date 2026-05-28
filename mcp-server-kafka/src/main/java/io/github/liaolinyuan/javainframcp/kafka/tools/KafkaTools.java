package io.github.liaolinyuan.javainframcp.kafka.tools;

import io.github.liaolinyuan.javainframcp.common.annotation.McpDangerousOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpReadOnly;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;
import io.github.liaolinyuan.javainframcp.common.response.McpResultMetadata;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.kafka.config.KafkaMcpProperties;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.Admin;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.admin.ConsumerGroupDescription;
import org.apache.kafka.clients.admin.ConsumerGroupListing;
import org.apache.kafka.clients.admin.DescribeTopicsResult;
import org.apache.kafka.clients.admin.ListOffsetsResult;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.Node;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.TopicPartitionInfo;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.header.Header;
import org.apache.kafka.common.header.Headers;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Kafka MCP tools for cluster monitoring and inspection.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaTools {

    private final KafkaMcpProperties kafkaProperties;

    private Admin adminClient;

    @PostConstruct
    public void init() {
        try {
            Properties props = new Properties();
            props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
                    System.getProperty("spring.kafka.bootstrap-servers",
                            System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092")));
            adminClient = AdminClient.create(props);
            log.info("Kafka AdminClient initialized");
        } catch (Exception e) {
            log.warn("Failed to initialize Kafka AdminClient: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void destroy() {
        if (adminClient != null) {
            adminClient.close();
            log.info("Kafka AdminClient closed");
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "list_topics",
            description = "List Kafka topics matching a regex pattern. Returns topic names and their partition count.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listTopics(String pattern) {
        ensureAdminClient();

        try {
            Set<String> topicNames = getWithTimeout(adminClient.listTopics().names());
            long start = System.currentTimeMillis();

            if (pattern != null && !pattern.isEmpty()) {
                Pattern regex = Pattern.compile(pattern);
                topicNames = topicNames.stream()
                        .filter(name -> regex.matcher(name).find())
                        .collect(Collectors.toSet());
            }

            // Get partition info for matching topics
            Map<String, TopicDescription> descriptions = getWithTimeout(
                    adminClient.describeTopics(topicNames).allTopicNames());

            List<Map<String, Object>> result = new ArrayList<>();
            for (Map.Entry<String, TopicDescription> entry : descriptions.entrySet()) {
                Map<String, Object> topicInfo = new LinkedHashMap<>();
                topicInfo.put("name", entry.getKey());
                topicInfo.put("partitions", entry.getValue().partitions().size());
                topicInfo.put("isInternal", entry.getValue().isInternal());
                result.add(topicInfo);
            }

            result.sort(Comparator.comparing(t -> (String) t.get("name")));

            long duration = System.currentTimeMillis() - start;
            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .rowCount(result.size())
                    .toolName("list_topics")
                    .build(), duration);

        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to list topics: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_topic_info",
            description = "Get detailed information about a Kafka topic including partitions, leaders, replicas, ISR, offsets, and configs.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse getTopicInfo(String topic) {
        requireNonEmpty(topic, "topic");
        ensureAdminClient();

        try {
            long start = System.currentTimeMillis();

            // Describe topic
            TopicDescription description = getWithTimeout(
                    adminClient.describeTopics(Collections.singleton(topic)).allTopicNames())
                    .get(topic);

            if (description == null) {
                return McpToolResponse.error(McpErrorCode.INVALID_PARAMETER,
                        "Topic not found: " + topic);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("name", topic);
            result.put("isInternal", description.isInternal());

            // Partition details
            List<Map<String, Object>> partitions = new ArrayList<>();
            List<TopicPartition> tps = new ArrayList<>();
            for (TopicPartitionInfo pInfo : description.partitions()) {
                Map<String, Object> pMap = new LinkedHashMap<>();
                pMap.put("partition", pInfo.partition());
                pMap.put("leader", pInfo.leader() != null ? pInfo.leader().host() + ":" + pInfo.leader().port() : "none");
                pMap.put("replicas", nodeInfos(pInfo.replicas()));
                pMap.put("isr", nodeInfos(pInfo.isr()));
                partitions.add(pMap);
                tps.add(new TopicPartition(topic, pInfo.partition()));
            }
            result.put("partitions", partitions);

            // Offsets (beginning and end)
            // End offsets are fetched per-partition below via listOffsets
            // Use a simpler approach: describe offsets via ListOffsets
            Map<Integer, Map<String, Long>> offsets = new LinkedHashMap<>();
            for (TopicPartition tp : tps) {
                Map<String, Long> offMap = new LinkedHashMap<>();
                try {
                    ListOffsetsResult.ListOffsetsResultInfo beginning = getWithTimeout(
                            adminClient.listOffsets(
                                    Collections.singletonMap(tp,
                                            OffsetSpec.earliest())).partitionResult(tp));
                    offMap.put("beginningOffset", beginning.offset());
                } catch (Exception ex) {
                    offMap.put("beginningOffset", -1L);
                }
                try {
                    ListOffsetsResult.ListOffsetsResultInfo end = getWithTimeout(
                            adminClient.listOffsets(
                                    Collections.singletonMap(tp,
                                            OffsetSpec.latest())).partitionResult(tp));
                    offMap.put("endOffset", end.offset());
                } catch (Exception ex) {
                    offMap.put("endOffset", -1L);
                }
                offsets.put(tp.partition(), offMap);
            }
            result.put("offsets", offsets);

            // Topic configs
            ConfigResource configResource = new ConfigResource(ConfigResource.Type.TOPIC, topic);
            Map<ConfigResource, Config> configs = getWithTimeout(
                    adminClient.describeConfigs(Collections.singleton(configResource)).all());
            Config config = configs.get(configResource);
            if (config != null) {
                Map<String, String> configMap = new LinkedHashMap<>();
                config.entries().stream()
                        .filter(entry -> !entry.isDefault() || entry.value() != null)
                        .forEach(entry -> configMap.put(entry.name(), entry.value()));
                result.put("configs", configMap);
            }

            long duration = System.currentTimeMillis() - start;
            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .toolName("get_topic_info")
                    .build(), duration);

        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get topic info: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "list_consumer_groups",
            description = "List consumer groups, optionally filtered by state (e.g. Stable, PreparingRebalance, Empty, Dead).",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listConsumerGroups(String state) {
        ensureAdminClient();

        try {
            long start = System.currentTimeMillis();

            Collection<ConsumerGroupListing> groups = getWithTimeout(
                    adminClient.listConsumerGroups().all());

            List<Map<String, Object>> result = new ArrayList<>();
            for (ConsumerGroupListing group : groups) {
                Map<String, Object> gMap = new LinkedHashMap<>();
                gMap.put("groupId", group.groupId());
                gMap.put("isSimpleConsumerGroup", group.isSimpleConsumerGroup());

                if (group.state().isPresent()) {
                    gMap.put("state", group.state().get().toString());
                }

                // Filter by state if specified
                if (state != null && !state.isEmpty()) {
                    if (group.state().isPresent() &&
                            !group.state().get().toString().equalsIgnoreCase(state)) {
                        continue;
                    }
                }

                result.add(gMap);
            }

            // Enrich with member info
            if (!result.isEmpty()) {
                List<String> groupIds = result.stream()
                        .map(g -> (String) g.get("groupId"))
                        .collect(Collectors.toList());

                Map<String, ConsumerGroupDescription> descriptions = getWithTimeout(
                        adminClient.describeConsumerGroups(groupIds).all());

                for (Map<String, Object> gMap : result) {
                    String groupId = (String) gMap.get("groupId");
                    ConsumerGroupDescription desc = descriptions.get(groupId);
                    if (desc != null) {
                        gMap.put("partitionAssignor", desc.partitionAssignor());
                        gMap.put("memberCount", desc.members().size());
                        gMap.put("coordinator", desc.coordinator() != null
                                ? desc.coordinator().host() + ":" + desc.coordinator().port()
                                : "unknown");
                    }
                }
            }

            long duration = System.currentTimeMillis() - start;
            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .rowCount(result.size())
                    .toolName("list_consumer_groups")
                    .build(), duration);

        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to list consumer groups: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_consumer_group_lag",
            description = "Get consumer group lag for a specific topic. Shows per-partition current offset, end offset, and lag.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse getConsumerGroupLag(String groupId, String topic) {
        requireNonEmpty(groupId, "groupId");
        requireNonEmpty(topic, "topic");
        ensureAdminClient();

        try {
            long start = System.currentTimeMillis();

            // Get committed offsets
            Map<TopicPartition, OffsetAndMetadata> committed = getWithTimeout(
                    adminClient.listConsumerGroupOffsets(groupId)
                            .partitionsToOffsetAndMetadata());

            // Filter for the target topic
            List<TopicPartition> tps = committed.keySet().stream()
                    .filter(tp -> tp.topic().equals(topic))
                    .collect(Collectors.toList());

            if (tps.isEmpty()) {
                return McpToolResponse.error(McpErrorCode.INVALID_PARAMETER,
                        "No committed offsets found for group '" + groupId + "' on topic '" + topic + "'");
            }

            // Get end offsets
            Map<TopicPartition, ListOffsetsResult.ListOffsetsResultInfo> endOffsetResults = new LinkedHashMap<>();
            for (TopicPartition tp : tps) {
                try {
                    ListOffsetsResult.ListOffsetsResultInfo info = getWithTimeout(
                            adminClient.listOffsets(
                                    Collections.singletonMap(tp, OffsetSpec.latest()))
                                    .partitionResult(tp));
                    endOffsetResults.put(tp, info);
                } catch (Exception ex) {
                    log.warn("Failed to get end offset for {}: {}", tp, ex.getMessage());
                }
            }

            long totalLag = 0;
            List<Map<String, Object>> partitionDetails = new ArrayList<>();
            for (TopicPartition tp : tps) {
                Map<String, Object> detail = new LinkedHashMap<>();
                detail.put("partition", tp.partition());

                long currentOffset = committed.get(tp).offset();
                detail.put("currentOffset", currentOffset);

                if (endOffsetResults.containsKey(tp)) {
                    long endOffset = endOffsetResults.get(tp).offset();
                    long lag = Math.max(0, endOffset - currentOffset);
                    detail.put("endOffset", endOffset);
                    detail.put("lag", lag);
                    totalLag += lag;
                } else {
                    detail.put("endOffset", -1L);
                    detail.put("lag", -1L);
                }

                partitionDetails.add(detail);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("groupId", groupId);
            result.put("topic", topic);
            result.put("totalLag", totalLag);
            result.put("partitionCount", tps.size());
            result.put("partitions", partitionDetails);

            long duration = System.currentTimeMillis() - start;
            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .toolName("get_consumer_group_lag")
                    .build(), duration);

        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get consumer group lag: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_cluster_info",
            description = "Get Kafka cluster information including controller, brokers, and cluster ID.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getClusterInfo() {
        ensureAdminClient();

        try {
            long start = System.currentTimeMillis();
            Map<String, Object> result = new LinkedHashMap<>();

            // Cluster ID
            result.put("clusterId", getWithTimeout(adminClient.describeCluster().clusterId()));

            // Controller
            Node controller = getWithTimeout(adminClient.describeCluster().controller());
            result.put("controller", nodeToMap(controller));

            // Brokers
            Collection<Node> nodes = getWithTimeout(adminClient.describeCluster().nodes());
            List<Map<String, Object>> brokers = new ArrayList<>();
            for (Node node : nodes) {
                brokers.add(nodeToMap(node));
            }
            result.put("brokers", brokers);
            result.put("brokerCount", brokers.size());

            long duration = System.currentTimeMillis() - start;
            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .toolName("get_cluster_info")
                    .build(), duration);

        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get cluster info: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpDangerousOperation
    @McpToolOperation(
            name = "peek_messages",
            description = "Peek messages from a specific topic and partition starting at a given offset. " +
                    "Default disabled; requires mcp.kafka.peek-enabled=true.",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = true,
            enabledByDefault = false
    )
    public McpToolResponse peekMessages(String topic, Integer partition, Long offset, Integer count) {
        if (!kafkaProperties.isPeekEnabled()) {
            return McpToolResponse.error(McpErrorCode.TOOL_DISABLED,
                    "peek_messages is disabled. Set mcp.kafka.peek-enabled=true to enable.");
        }

        requireNonEmpty(topic, "topic");
        ensureAdminClient();

        int effectivePartition = partition != null ? partition : 0;
        int effectiveCount = count != null
                ? Math.min(count, kafkaProperties.getMaxPeekCount())
                : kafkaProperties.getMaxPeekCount();

        if (effectiveCount <= 0) {
            throw new McpValidationException("count must be positive");
        }

        try {
            long start = System.currentTimeMillis();
            TopicPartition tp = new TopicPartition(topic, effectivePartition);

            // Determine start offset
            long startOffset;
            if (offset != null) {
                startOffset = offset;
            } else {
                ListOffsetsResult.ListOffsetsResultInfo earliest = getWithTimeout(
                        adminClient.listOffsets(
                                Collections.singletonMap(tp, OffsetSpec.earliest()))
                                .partitionResult(tp));
                startOffset = earliest.offset();
            }

            // Get end offset to bound the read
            ListOffsetsResult.ListOffsetsResultInfo endInfo = getWithTimeout(
                    adminClient.listOffsets(
                            Collections.singletonMap(tp, OffsetSpec.latest()))
                            .partitionResult(tp));
            long endOffset = endInfo.offset();

            if (startOffset >= endOffset) {
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("topic", topic);
                result.put("partition", effectivePartition);
                result.put("messages", Collections.emptyList());
                result.put("count", 0);
                result.put("message", "No messages available at the specified offset");
                return McpToolResponse.ok(result, McpResultMetadata.builder()
                        .toolName("peek_messages").build(), System.currentTimeMillis() - start);
            }

            // Use a temporary consumer to read messages
            long actualCount = Math.min(effectiveCount, endOffset - startOffset);
            List<Map<String, Object>> messages = readWithConsumer(topic, effectivePartition,
                    startOffset, actualCount);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("topic", topic);
            result.put("partition", effectivePartition);
            result.put("startOffset", startOffset);
            result.put("count", messages.size());
            result.put("messages", messages);

            long duration = System.currentTimeMillis() - start;
            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .rowCount(messages.size())
                    .truncated(actualCount < endOffset - startOffset)
                    .toolName("peek_messages")
                    .build(), duration);

        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to peek messages: " + e.getMessage(), e);
        }
    }

    // ---- Internal helpers ----

    private List<Map<String, Object>> readWithConsumer(String topic, int partition,
                                                        long startOffset, long count) throws Exception {
        Properties props = new Properties();
        props.put("bootstrap.servers",
                System.getProperty("spring.kafka.bootstrap-servers",
                        System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092")));
        props.put("group.id", "mcp-peek-" + UUID.randomUUID());
        props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        props.put("enable.auto.commit", "false");
        props.put("isolation.level", "read_committed");

        try (org.apache.kafka.clients.consumer.KafkaConsumer<String, String> consumer =
                     new org.apache.kafka.clients.consumer.KafkaConsumer<>(props)) {
            TopicPartition tp = new TopicPartition(topic, partition);
            consumer.assign(Collections.singleton(tp));
            consumer.seek(tp, startOffset);

            List<Map<String, Object>> messages = new ArrayList<>();
            long readCount = 0;
            long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(
                    kafkaProperties.getAdminTimeoutSeconds());

            while (readCount < count && System.currentTimeMillis() < deadline) {
                var records = consumer.poll(java.time.Duration.ofMillis(500));
                for (var record : records) {
                    if (readCount >= count) break;
                    Map<String, Object> msg = new LinkedHashMap<>();
                    msg.put("offset", record.offset());
                    msg.put("timestamp", record.timestamp());
                    msg.put("key", record.key());
                    msg.put("value", record.value());
                    msg.put("headers", headersToMap(record.headers()));
                    messages.add(msg);
                    readCount++;
                }
            }
            return messages;
        }
    }

    private Map<String, String> headersToMap(Headers headers) {
        Map<String, String> map = new LinkedHashMap<>();
        for (Header header : headers) {
            map.put(header.key(), header.value() != null ? new String(header.value()) : null);
        }
        return map;
    }

    private <T> T getWithTimeout(KafkaFuture<T> future) {
        try {
            return future.get(kafkaProperties.getAdminTimeoutSeconds(), TimeUnit.SECONDS);
        } catch (java.util.concurrent.TimeoutException e) {
            throw new McpExternalSystemException("Kafka operation timed out after "
                    + kafkaProperties.getAdminTimeoutSeconds() + " seconds");
        } catch (Exception e) {
            if (e.getCause() instanceof McpExternalSystemException) {
                throw (McpExternalSystemException) e.getCause();
            }
            throw new McpExternalSystemException("Kafka operation failed: " + e.getMessage(), e);
        }
    }

    private void ensureAdminClient() {
        if (adminClient == null) {
            throw new McpExternalSystemException("Kafka AdminClient is not initialized");
        }
    }

    private void requireNonEmpty(String value, String paramName) {
        if (value == null || value.trim().isEmpty()) {
            throw new McpValidationException("Parameter '" + paramName + "' must not be empty");
        }
    }

    private List<String> nodeInfos(List<Node> nodes) {
        return nodes.stream()
                .map(n -> n.host() + ":" + n.port() + " (id=" + n.id() + ")")
                .collect(Collectors.toList());
    }

    private Map<String, Object> nodeToMap(Node node) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", node.id());
        map.put("host", node.host());
        map.put("port", node.port());
        if (node.rack() != null) {
            map.put("rack", node.rack());
        }
        return map;
    }
}
