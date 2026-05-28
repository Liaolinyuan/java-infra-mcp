package io.github.liaolinyuan.javainframcp.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as an MCP tool operation.
 * All tool methods must be annotated with this.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface McpToolOperation {

    /**
     * Tool name as exposed to MCP clients.
     */
    String name();

    /**
     * Human-readable description.
     */
    String description() default "";

    /**
     * Risk level of this tool.
     */
    McpToolRiskLevel riskLevel() default McpToolRiskLevel.LOW;

    /**
     * Whether this tool only reads data.
     */
    boolean readonly() default true;

    /**
     * Whether this tool is enabled by default.
     */
    boolean enabledByDefault() default true;

    /**
     * Whether this tool requires approval before execution.
     */
    boolean requireApproval() default false;

    /**
     * Maximum number of results to return.
     */
    int maxResultSize() default 0;

    /**
     * Timeout in seconds for this tool execution.
     */
    int timeoutSeconds() default 30;
}
