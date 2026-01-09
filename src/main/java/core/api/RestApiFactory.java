package core.api;

import utils.common.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.util.Map;

/**
 * Factory class for common REST API operations
 */
public class RestApiFactory {
    protected static final ConfigManager config = ConfigManager.getInstance();
    private static final Logger log = LoggerUtils.getLogger(RestApiFactory.class);
    private static final ThreadLocal<RequestSpecification> requestSpec = new ThreadLocal<>();
    private static final ThreadLocal<ResponseSpecification> responseSpec = new ThreadLocal<>();


    /**
     * Initialize the API client with base configurations
     */
    public static synchronized void initializeClient() {
        if (requestSpec.get() != null) {
            return;
        }
        String baseUri = config.getProperty("api.base.url");
        if (baseUri == null || baseUri.isEmpty()) {
            log.error("API base URL is null or empty. Using default fallback URL.");
            baseUri = ""; //TODO Default fallback URL
        }
        String basePath = config.getProperty("api.base.path", "");
        int port = config.getIntProperty("api.port", 443);
        boolean useSsl = config.getBooleanProperty("api.use.ssl", true);

        RequestSpecBuilder requestBuilder = new RequestSpecBuilder()
                .setBaseUri(baseUri)
                .setBasePath(basePath)
                .setPort(port)
                .setRelaxedHTTPSValidation()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON);

        // Only log request details on failure
        requestBuilder.addFilter((requestSpec, responseSpec, ctx) -> {
            Response response = ctx.next(requestSpec, responseSpec);
            if (response.getStatusCode() >= 400) {
                log.error("Request failed - Method: {}, URL: {}, Body: {}", 
                    requestSpec.getMethod(), 
                    requestSpec.getURI(),
                    requestSpec.getBody());
                log.error("Response - Status: {}, Body: {}", 
                    response.getStatusCode(),
                    response.getBody().asString());
            }
            return response;
        });

        if (!useSsl) {
            RestAssured.useRelaxedHTTPSValidation();
        }

        // Add common headers if configured
        Map<String, String> defaultHeaders = getDefaultHeaders();
        if (!defaultHeaders.isEmpty()) {
            requestBuilder.addHeaders(defaultHeaders);
        }

        // Authentication if needed
        setupAuthentication(requestBuilder);

        requestSpec.set(requestBuilder.build());

        // Set up response expectations if needed
        ResponseSpecBuilder responseBuilder = new ResponseSpecBuilder();
        responseSpec.set(responseBuilder.build());

        log.info("Initialized REST API client for base URI: {}", baseUri);
    }

    /**
     * Get or create request specification for current thread
     *
     * @return RequestSpecification instance
     */
    public static RequestSpecification getRequestSpec() {
        if (requestSpec.get() == null) {
            initializeClient();
        }
        return requestSpec.get();
    }

    /**
     * Get common default headers
     *
     * @return Map of default headers
     */
    private static Map<String, String> getDefaultHeaders() {
        return Map.of(
                "Accept-Language", config.getProperty("api.header.language", "en-US"),
                "User-Agent", config.getProperty("api.header.user-agent", "Test-Automation")
        );
    }

    /**
     * Configure authentication based on configuration
     *
     * @param requestBuilder RequestSpecBuilder to configure
     */
    private static void setupAuthentication(RequestSpecBuilder requestBuilder) {
        String authType = config.getProperty("api.auth.type", "none").toLowerCase();

        switch (authType) {
            case "basic":
                String username = config.getProperty("api.auth.username");
                String password = config.getProperty("api.auth.password");
                if (username != null && password != null) {
                    requestBuilder.setAuth(RestAssured.basic(username, password));
                    log.info("Configured Basic Authentication");
                }
                break;

            case "oauth2":
                String token = config.getProperty("api.auth.token");
                if (token != null && !token.isEmpty()) {
                    requestBuilder.addHeader("Authorization", "Bearer " + token);
                    log.info("Configured OAuth2 Authentication");
                }
                break;

            case "apikey":
                String apiKey = config.getProperty("api.auth.apikey");
                String apiKeyHeader = config.getProperty("api.auth.apikey.header", "X-API-Key");
                if (apiKey != null && !apiKey.isEmpty()) {
                    requestBuilder.addHeader(apiKeyHeader, apiKey);
                    log.info("Configured API Key Authentication");
                }
                break;

            case "none":
            default:
                log.info("No authentication configured");
                break;
        }
    }

    /**
     * Clean up resources
     */
    public static void cleanup() {
        RestAssured.reset();
        requestSpec.remove();
        responseSpec.remove();
    }
} 