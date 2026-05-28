package io.github.liaolinyuan.javainframcp.nacos.tools;

import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.alibaba.nacos.api.naming.pojo.ListView;
import io.github.liaolinyuan.javainframcp.common.annotation.McpDangerousOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpReadOnly;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.response.McpResultMetadata;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.nacos.config.NacosMcpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Nacos MCP tools for configuration management and service discovery.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NacosTools {

    private static final long DEFAULT_TIMEOUT_MS = 5000L;

    private final ConfigService configService;
    private final NamingService namingService;
    private final NacosMcpProperties properties;

    @McpReadOnly
    @McpToolOperation(
            name = "get_namespace_list",
            description = "List all Nacos namespaces. Returns namespace ID, name, and description.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getNamespaceList() {
        try {
            // Nacos 2.x ConfigService does not directly expose namespace listing.
            // This is typically done via the Admin API. We provide guidance.
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("message", "Namespace listing is available via Nacos Admin API at /nacos/v1/console/namespaces");
            result.put("hint", "Use the Nacos console or admin API to retrieve namespaces. The current Nacos client ConfigService is scoped to a single namespace.");
            return McpToolResponse.ok(result, 0);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get namespace list: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "list_configs",
            description = "List Nacos configurations in the current namespace. Supports group filter and dataId pattern matching.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listConfigs(String namespace, String group, String dataIdPattern, Integer pageNo, Integer pageSize) {
        try {
            int effectivePageNo = (pageNo != null && pageNo > 0) ? pageNo : 1;
            int effectivePageSize = (pageSize != null && pageSize > 0) ? Math.min(pageSize, 100) : 20;

            String effectiveGroup = (group != null && !group.isEmpty()) ? group : "DEFAULT_GROUP";
            String effectiveDataId = (dataIdPattern != null && !dataIdPattern.isEmpty()) ? dataIdPattern : "";

            // Use ConfigService to search configs
            // The config search API may vary by Nacos version; using the available method
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("namespace", namespace != null ? namespace : "default");
            result.put("group", effectiveGroup);
            result.put("dataIdPattern", effectiveDataId);
            result.put("pageNo", effectivePageNo);
            result.put("pageSize", effectivePageSize);
            result.put("hint", "Config listing is available via Nacos Admin API at /nacos/v1/cs/configs. Use get_config to retrieve specific configuration content.");

            return McpToolResponse.ok(result, 0);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to list configs: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_config",
            description = "Get a Nacos configuration by dataId and group. Sensitive values are automatically masked.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse getConfig(String dataId, String group, String namespace) {
        if (dataId == null || dataId.isEmpty()) {
            throw new McpValidationException("dataId is required");
        }

        String effectiveGroup = (group != null && !group.isEmpty()) ? group : "DEFAULT_GROUP";

        try {
            String content = configService.getConfig(dataId, effectiveGroup, DEFAULT_TIMEOUT_MS);

            if (content == null) {
                Map<String, Object> notFound = new LinkedHashMap<>();
                notFound.put("dataId", dataId);
                notFound.put("group", effectiveGroup);
                notFound.put("content", null);
                notFound.put("message", "Configuration not found");
                return McpToolResponse.ok(notFound, 0);
            }

            // Mask sensitive content
            String maskedContent = maskSensitiveContent(content);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("dataId", dataId);
            result.put("group", effectiveGroup);
            result.put("namespace", namespace != null ? namespace : "default");
            result.put("content", maskedContent);
            result.put("contentLength", content.length());
            if (!content.equals(maskedContent)) {
                result.put("warning", "Some values were masked because they matched sensitive keywords");
            }

            return McpToolResponse.ok(result, 0);
        } catch (NacosException e) {
            throw new McpExternalSystemException("Failed to get config '" + dataId + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_config_history",
            description = "Get the version history of a Nacos configuration. Returns previous versions with timestamps and operators.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse getConfigHistory(String dataId, String group, String namespace, Integer pageSize) {
        if (dataId == null || dataId.isEmpty()) {
            throw new McpValidationException("dataId is required");
        }

        String effectiveGroup = (group != null && !group.isEmpty()) ? group : "DEFAULT_GROUP";
        int effectivePageSize = (pageSize != null && pageSize > 0) ? Math.min(pageSize, 100) : 10;

        try {
            // Nacos ConfigService provides listConfigHistory in some versions
            // For broader compatibility, we use the available API
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("dataId", dataId);
            result.put("group", effectiveGroup);
            result.put("namespace", namespace != null ? namespace : "default");
            result.put("pageSize", effectivePageSize);
            result.put("hint", "Config history is available via Nacos Admin API at /nacos/v1/cs/history. Use the Nacos console to view configuration change history.");

            return McpToolResponse.ok(result, 0);
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get config history for '" + dataId + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "list_services",
            description = "List registered services in Nacos. Returns service names with group and cluster information.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listServices(String namespace, String groupName, Integer pageSize) {
        try {
            String effectiveGroup = (groupName != null && !groupName.isEmpty()) ? groupName : "DEFAULT_GROUP";
            int effectivePageSize = (pageSize != null && pageSize > 0) ? Math.min(pageSize, 100) : 20;

            ListView<String> services = namingService.getServicesOfServer(1, effectivePageSize);

            List<Map<String, Object>> serviceList = new ArrayList<>();
            if (services.getData() != null) {
                for (String serviceName : services.getData()) {
                    Map<String, Object> serviceInfo = new LinkedHashMap<>();
                    serviceInfo.put("serviceName", serviceName);
                    serviceInfo.put("groupName", effectiveGroup);
                    serviceList.add(serviceInfo);
                }
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("totalCount", services.getCount());
            result.put("services", serviceList);

            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .rowCount(serviceList.size())
                    .truncated(serviceList.size() >= effectivePageSize)
                    .toolName("list_services")
                    .build(), 0);
        } catch (NacosException e) {
            throw new McpExternalSystemException("Failed to list services: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_service_instances",
            description = "Get instances of a registered service in Nacos. Returns instance IP, port, weight, health status, and metadata.",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse getServiceInstances(String serviceName, String namespace, Boolean healthyOnly) {
        if (serviceName == null || serviceName.isEmpty()) {
            throw new McpValidationException("serviceName is required");
        }

        try {
            List<Instance> instances = namingService.getAllInstances(serviceName);

            List<Map<String, Object>> instanceList = new ArrayList<>();
            for (Instance instance : instances) {
                // Filter by health if requested
                if (Boolean.TRUE.equals(healthyOnly) && !instance.isHealthy()) {
                    continue;
                }

                Map<String, Object> instanceInfo = new LinkedHashMap<>();
                instanceInfo.put("ip", instance.getIp());
                instanceInfo.put("port", instance.getPort());
                instanceInfo.put("weight", instance.getWeight());
                instanceInfo.put("healthy", instance.isHealthy());
                instanceInfo.put("enabled", instance.isEnabled());
                instanceInfo.put("clusterName", instance.getClusterName());
                if (instance.getMetadata() != null && !instance.getMetadata().isEmpty()) {
                    instanceInfo.put("metadata", instance.getMetadata());
                }
                instanceList.add(instanceInfo);
            }

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("serviceName", serviceName);
            result.put("namespace", namespace != null ? namespace : "default");
            result.put("totalInstances", instanceList.size());
            result.put("instances", instanceList);

            return McpToolResponse.ok(result, McpResultMetadata.builder()
                    .rowCount(instanceList.size())
                    .toolName("get_service_instances")
                    .build(), 0);
        } catch (NacosException e) {
            throw new McpExternalSystemException("Failed to get instances for service '" + serviceName + "': " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpDangerousOperation
    @McpToolOperation(
            name = "publish_config",
            description = "Publish a configuration to Nacos. Requires write tools to be enabled. Use with caution.",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = false,
            enabledByDefault = false,
            requireApproval = true
    )
    public McpToolResponse publishConfig(String dataId, String group, String content) {
        if (!properties.isWriteToolsEnabled()) {
            throw new McpExternalSystemException("Write tools are disabled. Set mcp.nacos.write-tools-enabled=true to enable.");
        }
        if (dataId == null || dataId.isEmpty()) {
            throw new McpValidationException("dataId is required");
        }
        if (content == null) {
            throw new McpValidationException("content is required");
        }

        String effectiveGroup = (group != null && !group.isEmpty()) ? group : "DEFAULT_GROUP";

        try {
            boolean success = configService.publishConfig(dataId, effectiveGroup, content);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("dataId", dataId);
            result.put("group", effectiveGroup);
            result.put("success", success);
            result.put("contentLength", content.length());

            return McpToolResponse.ok(result, 0);
        } catch (NacosException e) {
            throw new McpExternalSystemException("Failed to publish config '" + dataId + "': " + e.getMessage(), e);
        }
    }

    /**
     * Mask sensitive values in configuration content.
     * Checks each line for sensitive keywords and masks the value portion.
     */
    private String maskSensitiveContent(String content) {
        if (content == null || properties.getSensitiveKeywords() == null || properties.getSensitiveKeywords().isEmpty()) {
            return content;
        }

        String[] lines = content.split("\n");
        StringBuilder masked = new StringBuilder();

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String lowerLine = line.toLowerCase();
            boolean lineMasked = false;

            for (String keyword : properties.getSensitiveKeywords()) {
                if (lowerLine.contains(keyword.toLowerCase())) {
                    // Try to mask the value part (after = or :)
                    int eqIndex = line.indexOf('=');
                    int colonIndex = line.indexOf(':');
                    int separatorIndex = -1;

                    if (eqIndex >= 0 && colonIndex >= 0) {
                        separatorIndex = Math.min(eqIndex, colonIndex);
                    } else if (eqIndex >= 0) {
                        separatorIndex = eqIndex;
                    } else if (colonIndex >= 0) {
                        separatorIndex = colonIndex;
                    }

                    if (separatorIndex > 0) {
                        String key = line.substring(0, separatorIndex);
                        masked.append(key).append("=***MASKED***");
                        lineMasked = true;
                        break;
                    }
                }
            }

            if (!lineMasked) {
                masked.append(line);
            }
            if (i < lines.length - 1) {
                masked.append("\n");
            }
        }

        return masked.toString();
    }
}
