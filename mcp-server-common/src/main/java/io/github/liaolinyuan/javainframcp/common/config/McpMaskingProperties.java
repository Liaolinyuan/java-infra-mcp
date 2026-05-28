package io.github.liaolinyuan.javainframcp.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Arrays;
import java.util.List;

/**
 * Data masking configuration.
 */
@Data
@ConfigurationProperties(prefix = "mcp.masking")
public class McpMaskingProperties {

    private boolean enabled = true;
    private List<String> sensitiveFields = Arrays.asList(
            "phone", "mobile", "email", "password", "secret",
            "token", "id_card", "credit_card", "private_key",
            "access_key", "access_token", "refresh_token"
    );
}
