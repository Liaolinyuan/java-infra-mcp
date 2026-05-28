package io.github.liaolinyuan.javainframcp.xxljob;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.liaolinyuan.javainframcp.common.config.McpMaskingProperties;
import io.github.liaolinyuan.javainframcp.common.exception.McpValidationException;
import io.github.liaolinyuan.javainframcp.common.masking.McpDataMasker;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import io.github.liaolinyuan.javainframcp.xxljob.client.XxlJobAdminClient;
import io.github.liaolinyuan.javainframcp.xxljob.config.XxlJobMcpProperties;
import io.github.liaolinyuan.javainframcp.xxljob.tools.XxlJobTools;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link XxlJobTools} using a mocked {@link XxlJobAdminClient}.
 */
@ExtendWith(MockitoExtension.class)
class XxlJobToolsTest {

    @Mock
    private XxlJobAdminClient adminClient;

    private XxlJobTools xxlJobTools;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String JOB_GROUPS_RESPONSE = """
            {"code":200,"msg":null,"content":[{"id":1,"appname":"sample-executor","title":"Sample Executor","addressType":0,"addressList":null}]}
            """;

    private static final String JOBS_RESPONSE = """
            {"code":200,"msg":null,"content":[{"id":1,"jobGroup":1,"jobDesc":"Test Job","executorHandler":"demoJobHandler","triggerStatus":1,"jobCron":"0 0 0 * * ? *"}]}
            """;

    private static final String JOB_LOG_RESPONSE = """
            {"code":200,"msg":null,"content":[{"id":100,"jobId":1,"triggerTime":"2025-01-01 00:00:00","triggerCode":200,"handleCode":200}]}
            """;

    private static final String RUNNING_JOBS_RESPONSE = """
            {"code":200,"msg":null,"content":[{"jobId":1,"executorAddress":"http://127.0.0.1:9999","executorHandler":"demoJobHandler"}]}
            """;

    private static final String LOG_DETAIL_RESPONSE = """
            {"code":200,"msg":null,"content":{"id":100,"jobId":1,"triggerTime":"2025-01-01 00:00:00","triggerCode":200,"handleCode":200,"executorParam":"secret=abc123","handleMsg":"success"}}
            """;

    private static final String TRIGGER_SUCCESS_RESPONSE = """
            {"code":200,"msg":null,"content":null}
            """;

    @BeforeEach
    void setUp() {
        XxlJobMcpProperties mcpProperties = new XxlJobMcpProperties();
        mcpProperties.setWriteToolsEnabled(true);

        McpMaskingProperties maskingProperties = new McpMaskingProperties();
        maskingProperties.setEnabled(true);

        McpDataMasker dataMasker = new McpDataMasker(maskingProperties, objectMapper);

        xxlJobTools = new XxlJobTools(adminClient, mcpProperties, dataMasker, objectMapper);
    }

    @Test
    void shouldListJobGroups() {
        when(adminClient.get(eq("/api/jobgroup/pageList"), any())).thenReturn(JOB_GROUPS_RESPONSE);

        McpToolResponse response = xxlJobTools.listJobGroups();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
    }

    @Test
    void shouldListJobs() {
        when(adminClient.get(eq("/api/jobinfo/pageList"), any())).thenReturn(JOBS_RESPONSE);

        McpToolResponse response = xxlJobTools.listJobs(null, null, null);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
    }

    @Test
    void shouldListJobsWithFilters() {
        when(adminClient.get(eq("/api/jobinfo/pageList"), any())).thenReturn(JOBS_RESPONSE);

        McpToolResponse response = xxlJobTools.listJobs("1", "1", "Test");

        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldGetJobLog() {
        when(adminClient.get(eq("/api/joblog/pageList"), any())).thenReturn(JOB_LOG_RESPONSE);

        McpToolResponse response = xxlJobTools.getJobLog("1", null, 10);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
    }

    @Test
    void shouldGetRunningJobs() {
        when(adminClient.get(eq("/api/joblog/getJobsByGroup"), any())).thenReturn(RUNNING_JOBS_RESPONSE);

        McpToolResponse response = xxlJobTools.getRunningJobs();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
    }

    @Test
    void shouldGetLogDetailWithMasking() {
        when(adminClient.get(eq("/api/joblog/detail"), any())).thenReturn(LOG_DETAIL_RESPONSE);

        McpToolResponse response = xxlJobTools.getLogDetail("100");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
    }

    @Test
    void shouldTriggerJob() {
        when(adminClient.post(eq("/api/jobinfo/trigger"), any())).thenReturn(TRIGGER_SUCCESS_RESPONSE);

        McpToolResponse response = xxlJobTools.triggerJob("1");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getData()).isNotNull();
    }

    @Test
    void shouldStartJob() {
        when(adminClient.post(eq("/api/jobinfo/start"), any())).thenReturn(TRIGGER_SUCCESS_RESPONSE);

        McpToolResponse response = xxlJobTools.startJob("1");

        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldStopJob() {
        when(adminClient.post(eq("/api/jobinfo/stop"), any())).thenReturn(TRIGGER_SUCCESS_RESPONSE);

        McpToolResponse response = xxlJobTools.stopJob("1");

        assertThat(response.isSuccess()).isTrue();
    }

    @Test
    void shouldRejectTriggerWhenWriteToolsDisabled() {
        XxlJobTools disabledTools = createDisabledWriteTools();

        assertThatThrownBy(() -> disabledTools.triggerJob("1"))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Write tool 'trigger_job' is disabled");
    }

    @Test
    void shouldRejectStartWhenWriteToolsDisabled() {
        XxlJobTools disabledTools = createDisabledWriteTools();

        assertThatThrownBy(() -> disabledTools.startJob("1"))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Write tool 'start_job' is disabled");
    }

    @Test
    void shouldRejectStopWhenWriteToolsDisabled() {
        XxlJobTools disabledTools = createDisabledWriteTools();

        assertThatThrownBy(() -> disabledTools.stopJob("1"))
                .isInstanceOf(McpValidationException.class)
                .hasMessageContaining("Write tool 'stop_job' is disabled");
    }

    private XxlJobTools createDisabledWriteTools() {
        XxlJobMcpProperties disabledProps = new XxlJobMcpProperties();
        disabledProps.setWriteToolsEnabled(false);

        McpMaskingProperties maskingProperties = new McpMaskingProperties();
        maskingProperties.setEnabled(true);
        McpDataMasker dataMasker = new McpDataMasker(maskingProperties, objectMapper);

        return new XxlJobTools(adminClient, disabledProps, dataMasker, objectMapper);
    }
}
