package io.github.liaolinyuan.javainframcp.xxljob.tools;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.liaolinyuan.javainframcp.common.annotation.McpDangerousOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpReadOnly;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.masking.McpDataMasker;
import io.github.liaolinyuan.javainframcp.common.response.McpErrorCode;
import io.github.liaolinyuan.javainframcp.common.response.McpResultMetadata;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.xxljob.client.XxlJobAdminClient;
import io.github.liaolinyuan.javainframcp.xxljob.config.XxlJobMcpProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * MCP tools for XXL-JOB task monitoring and management.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class XxlJobTools {

    private final XxlJobAdminClient adminClient;
    private final XxlJobMcpProperties mcpProperties;
    private final McpDataMasker dataMasker;
    private final ObjectMapper objectMapper;

    // ==================== Read-only tools ====================

    @McpReadOnly
    @McpToolOperation(
            name = "list_job_groups",
            description = "List all XXL-JOB executor groups (applications)",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listJobGroups() {
        try {
            String body = adminClient.get("/api/jobgroup/pageList",
                    Map.of("start", "0", "length", "1000"));

            Map<String, Object> result = parseResponse(body);
            List<?> data = extractDataList(result);

            return McpToolResponse.ok(data, McpResultMetadata.builder()
                    .rowCount(data != null ? data.size() : 0)
                    .toolName("list_job_groups")
                    .build(), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to list job groups: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "list_jobs",
            description = "List XXL-JOB job definitions, optionally filtered by group, trigger status, or description",
            riskLevel = McpToolRiskLevel.LOW,
            readonly = true
    )
    public McpToolResponse listJobs(String jobGroup, String triggerStatus, String jobDesc) {
        try {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("start", "0");
            params.put("length", "1000");
            if (jobGroup != null && !jobGroup.isEmpty()) {
                params.put("jobGroup", jobGroup);
            }
            if (triggerStatus != null && !triggerStatus.isEmpty()) {
                params.put("triggerStatus", triggerStatus);
            }
            if (jobDesc != null && !jobDesc.isEmpty()) {
                params.put("jobDesc", jobDesc);
            }

            String body = adminClient.get("/api/jobinfo/pageList", params);

            Map<String, Object> result = parseResponse(body);
            List<?> data = extractDataList(result);

            return McpToolResponse.ok(data, McpResultMetadata.builder()
                    .rowCount(data != null ? data.size() : 0)
                    .toolName("list_jobs")
                    .build(), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to list jobs: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_job_log",
            description = "Get execution log summary for a specific job",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse getJobLog(String jobId, String status, Integer pageSize) {
        if (jobId == null || jobId.isEmpty()) {
            throw new McpValidationException("jobId is required");
        }

        try {
            Map<String, String> params = new LinkedHashMap<>();
            params.put("jobId", jobId);
            params.put("start", "0");
            params.put("length", String.valueOf(pageSize != null && pageSize > 0 ? Math.min(pageSize, 100) : 20));
            if (status != null && !status.isEmpty()) {
                params.put("logStatus", status);
            }

            String body = adminClient.get("/api/joblog/pageList", params);

            Map<String, Object> result = parseResponse(body);
            List<?> data = extractDataList(result);

            return McpToolResponse.ok(data, McpResultMetadata.builder()
                    .rowCount(data != null ? data.size() : 0)
                    .toolName("get_job_log")
                    .build(), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get job log: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_running_jobs",
            description = "Get list of currently running job instances across all executors",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse getRunningJobs() {
        try {
            String body = adminClient.get("/api/joblog/getJobsByGroup", null);

            Map<String, Object> result = parseResponse(body);
            List<?> data = extractDataList(result);

            return McpToolResponse.ok(data, McpResultMetadata.builder()
                    .rowCount(data != null ? data.size() : 0)
                    .toolName("get_running_jobs")
                    .build(), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get running jobs: " + e.getMessage(), e);
        }
    }

    @McpReadOnly
    @McpToolOperation(
            name = "get_log_detail",
            description = "Get detailed execution log for a specific log entry. Sensitive data is masked.",
            riskLevel = McpToolRiskLevel.MEDIUM,
            readonly = true
    )
    public McpToolResponse getLogDetail(String logId) {
        if (logId == null || logId.isEmpty()) {
            throw new McpValidationException("logId is required");
        }

        try {
            String body = adminClient.get("/api/joblog/detail",
                    Map.of("id", logId));

            Map<String, Object> result = parseResponse(body);
            Object content = result.get("content");

            // Mask sensitive data in the log detail
            if (content != null) {
                content = dataMasker.mask(content);
            }

            return McpToolResponse.ok(content, McpResultMetadata.builder()
                    .toolName("get_log_detail")
                    .build(), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to get log detail: " + e.getMessage(), e);
        }
    }

    // ==================== Write tools (disabled by default) ====================

    @McpDangerousOperation
    @McpToolOperation(
            name = "trigger_job",
            description = "Trigger immediate execution of an XXL-JOB job",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = false,
            enabledByDefault = false
    )
    public McpToolResponse triggerJob(String jobId) {
        requireWriteToolsEnabled("trigger_job");
        if (jobId == null || jobId.isEmpty()) {
            throw new McpValidationException("jobId is required");
        }

        try {
            String body = adminClient.post("/api/jobinfo/trigger",
                    Map.of("id", jobId, "executorParam", ""));

            Map<String, Object> result = parseResponse(body);
            int code = extractCode(result);

            if (code != 200) {
                return McpToolResponse.error(McpErrorCode.EXTERNAL_SYSTEM_ERROR,
                        "XXL-JOB Admin returned code " + code + ": " + result.get("msg"));
            }

            return McpToolResponse.ok(Map.of(
                    "jobId", jobId,
                    "action", "triggered",
                    "message", "Job triggered successfully"
            ), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to trigger job: " + e.getMessage(), e);
        }
    }

    @McpDangerousOperation
    @McpToolOperation(
            name = "start_job",
            description = "Start scheduling for an XXL-JOB job (enable cron trigger)",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = false,
            enabledByDefault = false
    )
    public McpToolResponse startJob(String jobId) {
        requireWriteToolsEnabled("start_job");
        if (jobId == null || jobId.isEmpty()) {
            throw new McpValidationException("jobId is required");
        }

        try {
            String body = adminClient.post("/api/jobinfo/start",
                    Map.of("id", jobId));

            Map<String, Object> result = parseResponse(body);
            int code = extractCode(result);

            if (code != 200) {
                return McpToolResponse.error(McpErrorCode.EXTERNAL_SYSTEM_ERROR,
                        "XXL-JOB Admin returned code " + code + ": " + result.get("msg"));
            }

            return McpToolResponse.ok(Map.of(
                    "jobId", jobId,
                    "action", "started",
                    "message", "Job scheduling started successfully"
            ), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to start job: " + e.getMessage(), e);
        }
    }

    @McpDangerousOperation
    @McpToolOperation(
            name = "stop_job",
            description = "Stop scheduling for an XXL-JOB job (disable cron trigger)",
            riskLevel = McpToolRiskLevel.HIGH,
            readonly = false,
            enabledByDefault = false
    )
    public McpToolResponse stopJob(String jobId) {
        requireWriteToolsEnabled("stop_job");
        if (jobId == null || jobId.isEmpty()) {
            throw new McpValidationException("jobId is required");
        }

        try {
            String body = adminClient.post("/api/jobinfo/stop",
                    Map.of("id", jobId));

            Map<String, Object> result = parseResponse(body);
            int code = extractCode(result);

            if (code != 200) {
                return McpToolResponse.error(McpErrorCode.EXTERNAL_SYSTEM_ERROR,
                        "XXL-JOB Admin returned code " + code + ": " + result.get("msg"));
            }

            return McpToolResponse.ok(Map.of(
                    "jobId", jobId,
                    "action", "stopped",
                    "message", "Job scheduling stopped successfully"
            ), 0);

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to stop job: " + e.getMessage(), e);
        }
    }

    // ==================== Private helpers ====================

    /**
     * Check if write tools are enabled; throw if not.
     */
    private void requireWriteToolsEnabled(String toolName) {
        if (!mcpProperties.isWriteToolsEnabled()) {
            throw new McpValidationException(
                    "Write tool '" + toolName + "' is disabled. Set mcp.xxl-job.write-tools-enabled=true to enable.");
        }
    }

    /**
     * Parse a JSON response string into a Map.
     */
    private Map<String, Object> parseResponse(String body) {
        try {
            return objectMapper.readValue(body, new TypeReference<>() {});
        } catch (Exception e) {
            throw new McpExternalSystemException("Failed to parse XXL-JOB Admin response: " + e.getMessage(), e);
        }
    }

    /**
     * Extract the 'data' list from an XXL-JOB API response.
     * XXL-JOB returns: {"code":200,"msg":null,"content":[...]}
     */
    @SuppressWarnings("unchecked")
    private List<?> extractDataList(Map<String, Object> result) {
        Object content = result.get("content");
        if (content instanceof List) {
            return (List<?>) content;
        }
        // Some endpoints wrap data in a page object with a "data" field
        if (content instanceof Map) {
            Object data = ((Map<String, Object>) content).get("data");
            if (data instanceof List) {
                return (List<?>) data;
            }
        }
        return Collections.emptyList();
    }

    /**
     * Extract the 'code' field from an XXL-JOB API response.
     */
    private int extractCode(Map<String, Object> result) {
        Object code = result.get("code");
        if (code instanceof Number) {
            return ((Number) code).intValue();
        }
        return -1;
    }
}
