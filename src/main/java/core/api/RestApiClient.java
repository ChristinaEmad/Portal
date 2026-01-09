package core.api;

import io.restassured.response.Response;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.util.Map;

import static core.api.RestApiFactory.getRequestSpec;
import static io.restassured.RestAssured.given;

/**
 * REST API client built on top of RestAssured for API testing
 * Handles request and response specifications with custom configuration
 */
public class RestApiClient {
    private static final Logger logger = LoggerUtils.getLogger(RestApiClient.class);

    /**
     * Perform a GET request
     *
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response get(String endpoint) {
        logger.info("Performing GET request to endpoint: {}", endpoint);
        return given(getRequestSpec()).when().get(endpoint);
    }

    /**
     * Perform a GET request with query parameters
     *
     * @param endpoint    API endpoint
     * @param queryParams Map of query parameters
     * @return Response object
     */
    public Response get(String endpoint, Map<String, Object> queryParams) {
        logger.info("Performing GET request to endpoint: {} with query params: {}", endpoint, queryParams);
        return given(getRequestSpec()).queryParams(queryParams).when().get(endpoint);
    }

    /**
     * Perform a POST request
     *
     * @param endpoint API endpoint
     * @param body     Request body
     * @return Response object
     */
    public Response post(String endpoint, Object body) {
        logger.info("Performing POST request to endpoint: {}", endpoint);
        return given(getRequestSpec()).body(body).when().post(endpoint);
    }

    /**
     * Perform a POST request with custom headers
     *
     * @param endpoint API endpoint
     * @param body     Request body
     * @param headers  Map of headers
     * @return Response object
     */
    public Response postWithHeaders(String endpoint, Object body, Map<String, String> headers) {
        logger.info("Performing POST request to endpoint: {} with custom headers", endpoint);
        return given(getRequestSpec()).headers(headers).body(body).when().post(endpoint);
    }

    /**
     * Perform a PUT request
     *
     * @param endpoint API endpoint
     * @param body     Request body
     * @return Response object
     */
    public Response put(String endpoint, Object body) {
        logger.info("Performing PUT request to endpoint: {}", endpoint);
        return given(getRequestSpec()).body(body).when().put(endpoint);
    }

    /**
     * Perform a PUT request with custom headers
     *
     * @param endpoint API endpoint
     * @param body     Request body
     * @param headers  Map of headers
     * @return Response object
     */
    public Response putWithHeaders(String endpoint, Object body, Map<String, String> headers) {
        logger.info("Performing PUT request to endpoint: {} with custom headers", endpoint);
        return given(getRequestSpec()).headers(headers).body(body).when().put(endpoint);
    }

    /**
     * Perform a DELETE request
     *
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response delete(String endpoint) {
        logger.info("Performing DELETE request to endpoint: {}", endpoint);
        return given(getRequestSpec()).when().delete(endpoint);
    }

    /**
     * Perform a PATCH request
     *
     * @param endpoint API endpoint
     * @param body     Request body
     * @return Response object
     */
    public Response patch(String endpoint, Object body) {
        logger.info("Performing PATCH request to endpoint: {}", endpoint);
        return given(getRequestSpec()).body(body).when().patch(endpoint);
    }

    /**
     * Perform a HEAD request
     *
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response head(String endpoint) {
        logger.info("Performing HEAD request to endpoint: {}", endpoint);
        return given(getRequestSpec()).when().head(endpoint);
    }

    /**
     * Perform a OPTIONS request
     *
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response options(String endpoint) {
        logger.info("Performing OPTIONS request to endpoint: {}", endpoint);
        return given(getRequestSpec()).when().options(endpoint);
    }

    /**
     * Perform a request with custom headers
     *
     * @param endpoint API endpoint
     * @param headers  Map of headers
     * @return Response object
     */
    public Response getWithHeaders(String endpoint, Map<String, String> headers) {
        logger.info("Performing GET request to endpoint: {} with custom headers", endpoint);
        return given(getRequestSpec()).headers(headers).when().get(endpoint);
    }

    /**
     * Perform a POST request with form parameters
     *
     * @param endpoint   API endpoint
     * @param formParams Map of form parameters
     * @return Response object
     */
    public Response postForm(String endpoint, Map<String, String> formParams) {
        logger.info("Performing POST form request to endpoint: {}", endpoint);
        return given(getRequestSpec()).formParams(formParams).when().post(endpoint);
    }

    /**
     * Perform a POST request with multipart form data
     *
     * @param endpoint    API endpoint
     * @param controlName Form control name
     * @param filePath    Path to the file
     * @return Response object
     */
    public Response postMultipart(String endpoint, String controlName, String filePath) {
        logger.info("Performing POST multipart request to endpoint: {} with file: {}", endpoint, filePath);
        return given(getRequestSpec()).multiPart(controlName, new java.io.File(filePath)).when().post(endpoint);
    }
} 