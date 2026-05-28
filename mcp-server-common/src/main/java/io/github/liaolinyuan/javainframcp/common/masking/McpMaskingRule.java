package io.github.liaolinyuan.javainframcp.common.masking;

import lombok.Builder;
import lombok.Data;

import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Defines a masking rule for a specific field pattern.
 */
@Data
@Builder
public class McpMaskingRule {

    private String fieldName;
    private Pattern valuePattern;
    private Function<String, String> maskFunction;
}
