package io.github.liaolinyuan.javainframcp.xxljob.client;

import java.util.Map;

/**
 * Interface for the XXL-JOB Admin HTTP client.
 * <p>
 * Provides a clean abstraction that allows easy mocking in tests.
 * </p>
 */
public interface XxlJobAdminClient {

    /**
     * Perform a GET request to the XXL-JOB Admin API.
     *
     * @param path   the API path (e.g., "/jobinfo/pageList")
     * @param params query parameters, may be null
     * @return the response body as a String (typically JSON)
     */
    String get(String path, Map<String, String> params);

    /**
     * Perform a POST request with form data to the XXL-JOB Admin API.
     *
     * @param path     the API path (e.g., "/jobinfo/trigger")
     * @param formData form parameters, may be null
     * @return the response body as a String (typically JSON)
     */
    String post(String path, Map<String, String> formData);
}
