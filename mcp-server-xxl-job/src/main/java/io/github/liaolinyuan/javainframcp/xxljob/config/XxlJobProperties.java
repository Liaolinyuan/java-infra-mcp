package io.github.liaolinyuan.javainframcp.xxljob.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for XXL-JOB Admin connection.
 */
@Data
@ConfigurationProperties(prefix = "xxl-job.admin")
public class XxlJobProperties {

    /**
     * Base URL of the XXL-JOB Admin console.
     */
    private String url = "http://localhost:8080/xxl-job-admin";

    /**
     * Login username.
     */
    private String username = "admin";

    /**
     * Login password.
     */
    private String password = "123456";

    /**
     * Login request timeout in milliseconds.
     */
    private int loginTimeout = 5000;
}
