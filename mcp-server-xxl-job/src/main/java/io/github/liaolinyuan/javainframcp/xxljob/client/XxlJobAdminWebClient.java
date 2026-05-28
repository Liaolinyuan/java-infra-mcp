package io.github.liaolinyuan.javainframcp.xxljob.client;

import io.github.liaolinyuan.javainframcp.common.exception.McpExternalSystemException;
import io.github.liaolinyuan.javainframcp.xxljob.config.XxlJobProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTTP client implementation for calling XXL-JOB Admin API using Spring WebClient.
 * <p>
 * Handles login, cookie-based session management, and automatic re-login
 * when the server responds with 302 (redirect to login) or 401.
 * Password is never logged.
 * </p>
 */
@Slf4j
@Component
public class XxlJobAdminWebClient implements XxlJobAdminClient {

    private static final String LOGIN_PATH = "/api/login";
    private static final Pattern COOKIE_PATTERN = Pattern.compile("XXL_JOB_LOGIN_IDENTITY=([^;]+)");

    private final XxlJobProperties properties;
    private final WebClient webClient;
    private final AtomicReference<String> loginCookie = new AtomicReference<>();
    private final Duration requestTimeout;

    public XxlJobAdminWebClient(XxlJobProperties properties) {
        this.properties = properties;
        this.requestTimeout = Duration.ofMillis(properties.getLoginTimeout());

        HttpClient httpClient = HttpClient.create()
                .responseTimeout(this.requestTimeout);

        this.webClient = WebClient.builder()
                .baseUrl(properties.getUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024))
                .build();
    }

    @Override
    public String get(String path, Map<String, String> params) {
        ensureLoggedIn();
        return executeWithRelogin(() -> webClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path(path);
                    if (params != null) {
                        params.forEach(uriBuilder::queryParam);
                    }
                    return uriBuilder.build();
                })
                .cookie("XXL_JOB_LOGIN_IDENTITY", loginCookie.get())
                .retrieve()
                .bodyToMono(String.class)
                .timeout(requestTimeout)
                .block(), path);
    }

    @Override
    public String post(String path, Map<String, String> formData) {
        ensureLoggedIn();
        return executeWithRelogin(() -> {
            MultiValueMap<String, String> formBody = new LinkedMultiValueMap<>();
            if (formData != null) {
                formData.forEach(formBody::add);
            }

            return webClient.post()
                    .uri(path)
                    .cookie("XXL_JOB_LOGIN_IDENTITY", loginCookie.get())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formBody))
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(requestTimeout)
                    .block();
        }, path);
    }

    /**
     * Ensure we have a valid login cookie. Logs in if not present.
     */
    private void ensureLoggedIn() {
        if (loginCookie.get() == null) {
            doLogin();
        }
    }

    /**
     * Execute a request and automatically re-login on 302 or 401.
     */
    private String executeWithRelogin(RequestExecutor executor, String path) {
        try {
            return executor.execute();
        } catch (WebClientResponseException e) {
            HttpStatusCode sc = e.getStatusCode();
            if (sc.value() == 302 || sc.value() == 401) {
                log.warn("Session expired (HTTP {}), re-login for path: {}", sc.value(), path);
                loginCookie.set(null);
                doLogin();
                try {
                    return executor.execute();
                } catch (Exception retryEx) {
                    throw new McpExternalSystemException(
                            "Request to XXL-JOB Admin failed after re-login: " + retryEx.getMessage(), retryEx);
                }
            }
            throw new McpExternalSystemException(
                    "XXL-JOB Admin returned HTTP " + sc.value() + ": " + e.getMessage(), e);
        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException(
                    "Failed to call XXL-JOB Admin API at " + path + ": " + e.getMessage(), e);
        }
    }

    /**
     * Login to XXL-JOB Admin and store the session cookie.
     * Password is never logged.
     */
    private synchronized void doLogin() {
        if (loginCookie.get() != null) {
            return; // Another thread already logged in
        }

        log.info("Logging in to XXL-JOB Admin at: {}", properties.getUrl());

        try {
            MultiValueMap<String, String> formBody = new LinkedMultiValueMap<>();
            formBody.add("userName", properties.getUsername());
            formBody.add("password", properties.getPassword());

            ClientResponse response = webClient.post()
                    .uri(LOGIN_PATH)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(formBody))
                    .exchangeToMono(Mono::just)
                    .timeout(requestTimeout)
                    .block();

            if (response == null) {
                throw new McpExternalSystemException("No response from XXL-JOB Admin login endpoint");
            }

            HttpStatusCode status = response.statusCode();
            if (!status.is2xxSuccessful()) {
                throw new McpExternalSystemException(
                        "XXL-JOB Admin login failed with HTTP " + status.value());
            }

            String setCookie = response.headers().header("Set-Cookie").stream()
                    .filter(c -> c.contains("XXL_JOB_LOGIN_IDENTITY"))
                    .findFirst()
                    .orElse(null);

            if (setCookie != null) {
                Matcher matcher = COOKIE_PATTERN.matcher(setCookie);
                if (matcher.find()) {
                    loginCookie.set(matcher.group(1));
                    log.info("Successfully logged in to XXL-JOB Admin as user: {}", properties.getUsername());
                    return;
                }
            }

            throw new McpExternalSystemException(
                    "XXL_JOB_LOGIN_IDENTITY cookie not found in login response");

        } catch (McpExternalSystemException e) {
            throw e;
        } catch (Exception e) {
            throw new McpExternalSystemException(
                    "Failed to login to XXL-JOB Admin: " + e.getMessage(), e);
        }
    }

    /**
     * Functional interface for request execution.
     */
    @FunctionalInterface
    private interface RequestExecutor {
        String execute();
    }
}
