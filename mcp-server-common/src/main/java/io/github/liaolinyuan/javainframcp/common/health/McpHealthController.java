package io.github.liaolinyuan.javainframcp.common.health;

import io.github.liaolinyuan.javainframcp.common.config.McpServerProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Health and info endpoints for web profile.
 * Not available in stdio mode.
 */
@RestController
@RequestMapping("/mcp")
@ConditionalOnWebApplication
@RequiredArgsConstructor
public class McpHealthController {

    private final McpServerProperties serverProperties;

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "UP");
        result.put("server", serverProperties.getName());
        result.put("version", serverProperties.getVersion());
        result.put("environment", serverProperties.getEnv().name());
        result.put("readonlyMode", serverProperties.isReadonlyMode());
        result.put("timestamp", Instant.now().toString());
        return result;
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("name", serverProperties.getName());
        result.put("version", serverProperties.getVersion());
        result.put("environment", serverProperties.getEnv().name());
        result.put("readonlyMode", serverProperties.isReadonlyMode());
        result.put("maxResultSize", serverProperties.getMaxResultSize());
        result.put("javaVersion", System.getProperty("java.version"));
        result.put("timestamp", Instant.now().toString());
        return result;
    }
}
