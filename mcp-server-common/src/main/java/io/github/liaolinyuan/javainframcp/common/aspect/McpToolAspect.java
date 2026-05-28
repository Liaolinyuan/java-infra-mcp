package io.github.liaolinyuan.javainframcp.common.aspect;

import io.github.liaolinyuan.javainframcp.common.annotation.McpEnvironment;
import io.github.liaolinyuan.javainframcp.common.annotation.McpToolOperation;
import io.github.liaolinyuan.javainframcp.common.audit.McpAuditContext;
import io.github.liaolinyuan.javainframcp.common.audit.McpAuditEvent;
import io.github.liaolinyuan.javainframcp.common.audit.McpAuditLogger;
import io.github.liaolinyuan.javainframcp.common.audit.McpAuditResult;
import io.github.liaolinyuan.javainframcp.common.config.McpServerProperties;
import io.github.liaolinyuan.javainframcp.common.exception.McpErrorHandler;
import io.github.liaolinyuan.javainframcp.common.masking.McpDataMasker;
import io.github.liaolinyuan.javainframcp.common.policy.McpAccessDeniedException;
import io.github.liaolinyuan.javainframcp.common.policy.McpToolAccessDecision;
import io.github.liaolinyuan.javainframcp.common.policy.McpToolPolicyEvaluator;
import io.github.liaolinyuan.javainframcp.common.rate.McpRateLimiter;
import io.github.liaolinyuan.javainframcp.common.rate.McpRateLimitException;
import io.github.liaolinyuan.javainframcp.common.response.McpToolResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * AOP aspect that intercepts @McpToolOperation annotated methods.
 * Handles: policy check, rate limiting, audit logging, result masking.
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class McpToolAspect {

    private final McpToolPolicyEvaluator policyEvaluator;
    private final McpRateLimiter rateLimiter;
    private final McpAuditLogger auditLogger;
    private final McpDataMasker dataMasker;
    private final McpErrorHandler errorHandler;
    private final McpServerProperties serverProperties;

    @Around("@annotation(toolOperation)")
    public Object interceptTool(ProceedingJoinPoint joinPoint, McpToolOperation toolOperation) throws Throwable {
        String traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String toolName = toolOperation.name();
        long startTime = System.currentTimeMillis();

        // 1. Policy check
        try {
            McpToolAccessDecision decision = policyEvaluator.evaluate(toolName, toolOperation);
            if (!decision.isAllowed()) {
                auditDenied(toolName, toolOperation, traceId, decision.getReason(), startTime);
                return McpToolResponse.error("ACCESS_DENIED", decision.getReason());
            }
        } catch (Exception e) {
            log.error("Policy evaluation failed for tool '{}'", toolName, e);
        }

        // 2. Rate limit check
        try {
            rateLimiter.checkRateLimit(toolName);
        } catch (McpRateLimitException e) {
            auditRateLimited(toolName, toolOperation, traceId, startTime);
            return McpToolResponse.error("RATE_LIMITED", e.getMessage());
        }

        // 3. Execute target method
        try {
            Object result = joinPoint.proceed();

            // 4. Mask result
            Object maskedResult = maskResult(result);

            // 5. Count rows if applicable
            Integer rowCount = countRows(maskedResult);

            // 6. Audit success
            long durationMs = System.currentTimeMillis() - startTime;
            auditSuccess(toolName, toolOperation, traceId, durationMs, rowCount);

            // 7. Wrap in response if not already
            if (maskedResult instanceof McpToolResponse) {
                McpToolResponse response = (McpToolResponse) maskedResult;
                response.setDurationMs(durationMs);
                return response;
            }

            return McpToolResponse.ok(maskedResult, durationMs);

        } catch (Throwable throwable) {
            long durationMs = System.currentTimeMillis() - startTime;
            auditError(toolName, toolOperation, traceId, durationMs, throwable);
            return errorHandler.handleError(throwable, traceId);
        }
    }

    private Object maskResult(Object result) {
        if (result == null) {
            return null;
        }
        if (result instanceof McpToolResponse) {
            McpToolResponse response = (McpToolResponse) result;
            if (response.getData() != null) {
                response.setData(dataMasker.mask(response.getData()));
            }
            return response;
        }
        return dataMasker.mask(result);
    }

    private Integer countRows(Object result) {
        if (result instanceof McpToolResponse) {
            McpToolResponse response = (McpToolResponse) result;
            if (response.getMetadata() != null && response.getMetadata().getRowCount() != null) {
                return response.getMetadata().getRowCount();
            }
        }
        return null;
    }

    private void auditSuccess(String toolName, McpToolOperation annotation, String traceId,
                               long durationMs, Integer rowCount) {
        McpAuditEvent event = McpAuditEvent.builder()
                .timestamp(Instant.now())
                .traceId(traceId)
                .serverName(serverProperties.getName())
                .environment(serverProperties.getEnv().name())
                .toolName(toolName)
                .riskLevel(annotation.riskLevel())
                .readonly(annotation.readonly())
                .result(McpAuditResult.SUCCESS)
                .durationMs(durationMs)
                .rowsReturned(rowCount)
                .build();
        auditLogger.log(event);
    }

    private void auditDenied(String toolName, McpToolOperation annotation, String traceId,
                              String reason, long startTime) {
        McpAuditEvent event = McpAuditEvent.builder()
                .timestamp(Instant.now())
                .traceId(traceId)
                .serverName(serverProperties.getName())
                .environment(serverProperties.getEnv().name())
                .toolName(toolName)
                .riskLevel(annotation.riskLevel())
                .readonly(annotation.readonly())
                .result(McpAuditResult.DENIED)
                .durationMs(System.currentTimeMillis() - startTime)
                .errorCode("ACCESS_DENIED")
                .errorMessage(reason)
                .build();
        auditLogger.log(event);
    }

    private void auditRateLimited(String toolName, McpToolOperation annotation, String traceId,
                                   long startTime) {
        McpAuditEvent event = McpAuditEvent.builder()
                .timestamp(Instant.now())
                .traceId(traceId)
                .serverName(serverProperties.getName())
                .environment(serverProperties.getEnv().name())
                .toolName(toolName)
                .riskLevel(annotation.riskLevel())
                .readonly(annotation.readonly())
                .result(McpAuditResult.RATE_LIMITED)
                .durationMs(System.currentTimeMillis() - startTime)
                .errorCode("RATE_LIMITED")
                .errorMessage("Rate limit exceeded")
                .build();
        auditLogger.log(event);
    }

    private void auditError(String toolName, McpToolOperation annotation, String traceId,
                             long durationMs, Throwable throwable) {
        String errorCode = "INTERNAL_ERROR";
        String errorMessage = "An internal error occurred";
        if (throwable instanceof McpAccessDeniedException) {
            errorCode = "ACCESS_DENIED";
            errorMessage = throwable.getMessage();
        } else if (throwable instanceof McpRateLimitException) {
            errorCode = "RATE_LIMITED";
            errorMessage = throwable.getMessage();
        }

        McpAuditEvent event = McpAuditEvent.builder()
                .timestamp(Instant.now())
                .traceId(traceId)
                .serverName(serverProperties.getName())
                .environment(serverProperties.getEnv().name())
                .toolName(toolName)
                .riskLevel(annotation.riskLevel())
                .readonly(annotation.readonly())
                .result(McpAuditResult.ERROR)
                .durationMs(durationMs)
                .errorCode(errorCode)
                .errorMessage(errorMessage)
                .build();
        auditLogger.log(event);
    }
}
