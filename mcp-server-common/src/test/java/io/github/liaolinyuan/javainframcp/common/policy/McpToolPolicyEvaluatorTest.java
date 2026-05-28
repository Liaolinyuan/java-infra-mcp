package io.github.liaolinyuan.javainframcp.common.policy;

import io.github.liaolinyuan.javainframcp.common.annotation.McpEnvironment;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolRiskLevel;
import io.github.liaolinyuan.javainframcp.common.config.McpSecurityProperties;
import io.github.liaolinyuan.javainframcp.common.config.McpServerProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class McpToolPolicyEvaluatorTest {

    private McpToolPolicyEvaluator evaluator;
    private McpServerProperties serverProperties;
    private McpSecurityProperties securityProperties;

    @BeforeEach
    void setUp() {
        serverProperties = new McpServerProperties();
        serverProperties.setReadonlyMode(true);
        serverProperties.setEnv(McpEnvironment.DEV);

        securityProperties = new McpSecurityProperties();
        securityProperties.setEnabled(true);
        securityProperties.setBlockDangerousOperationsInProd(true);
        securityProperties.setAllowedTools(Collections.emptyList());
        securityProperties.setBlockedTools(Collections.emptyList());

        evaluator = new McpToolPolicyEvaluator(serverProperties, securityProperties);
    }

    @Test
    void shouldAllowReadonlyToolInReadonlyMode() {
        McpToolOperation annotation = createAnnotation("list_tables", true, McpToolRiskLevel.LOW);
        McpToolAccessDecision decision = evaluator.evaluate("list_tables", annotation);
        assertThat(decision.isAllowed()).isTrue();
    }

    @Test
    void shouldDenyWriteToolInReadonlyMode() {
        McpToolOperation annotation = createAnnotation("set_value", false, McpToolRiskLevel.HIGH);
        McpToolAccessDecision decision = evaluator.evaluate("set_value", annotation);
        assertThat(decision.isAllowed()).isFalse();
        assertThat(decision.getReason()).contains("readonly-mode");
    }

    @Test
    void shouldDenyBlockedTool() {
        securityProperties.setBlockedTools(Arrays.asList("flush_db"));
        McpToolOperation annotation = createAnnotation("flush_db", false, McpToolRiskLevel.CRITICAL);
        McpToolAccessDecision decision = evaluator.evaluate("flush_db", annotation);
        assertThat(decision.isAllowed()).isFalse();
        assertThat(decision.getReason()).contains("blocked");
    }

    @Test
    void shouldAllowToolInAllowlist() {
        securityProperties.setAllowedTools(Arrays.asList("list_tables", "get_value"));
        McpToolOperation annotation = createAnnotation("list_tables", true, McpToolRiskLevel.LOW);
        McpToolAccessDecision decision = evaluator.evaluate("list_tables", annotation);
        assertThat(decision.isAllowed()).isTrue();
    }

    @Test
    void shouldDenyToolNotInAllowlist() {
        securityProperties.setAllowedTools(Arrays.asList("list_tables"));
        McpToolOperation annotation = createAnnotation("get_value", true, McpToolRiskLevel.MEDIUM);
        McpToolAccessDecision decision = evaluator.evaluate("get_value", annotation);
        assertThat(decision.isAllowed()).isFalse();
    }

    @Test
    void shouldAllowReadonlyHighRiskInProd() {
        serverProperties.setEnv(McpEnvironment.PROD);
        serverProperties.setReadonlyMode(false);
        McpToolOperation annotation = createAnnotation("execute_readonly_query", true, McpToolRiskLevel.HIGH);
        McpToolAccessDecision decision = evaluator.evaluate("execute_readonly_query", annotation);
        assertThat(decision.isAllowed()).isTrue();
    }

    @Test
    void shouldBlockHighRiskWriteOperationInProd() {
        serverProperties.setEnv(McpEnvironment.PROD);
        serverProperties.setReadonlyMode(false);
        McpToolOperation annotation = createAnnotation("flush_db", false, McpToolRiskLevel.CRITICAL);
        McpToolAccessDecision decision = evaluator.evaluate("flush_db", annotation);
        assertThat(decision.isAllowed()).isFalse();
    }

    @Test
    void shouldAllowWhenSecurityDisabled() {
        securityProperties.setEnabled(false);
        McpToolOperation annotation = createAnnotation("set_value", false, McpToolRiskLevel.HIGH);
        McpToolAccessDecision decision = evaluator.evaluate("set_value", annotation);
        assertThat(decision.isAllowed()).isTrue();
    }

    private McpToolOperation createAnnotation(String name, boolean readonly, McpToolRiskLevel riskLevel) {
        return new McpToolOperation() {
            @Override
            public Class<? extends java.lang.annotation.Annotation> annotationType() {
                return McpToolOperation.class;
            }

            @Override
            public String name() { return name; }

            @Override
            public String description() { return ""; }

            @Override
            public McpToolRiskLevel riskLevel() { return riskLevel; }

            @Override
            public boolean readonly() { return readonly; }

            @Override
            public boolean enabledByDefault() { return true; }

            @Override
            public boolean requireApproval() { return false; }

            @Override
            public int maxResultSize() { return 0; }

            @Override
            public int timeoutSeconds() { return 30; }
        };
    }
}
