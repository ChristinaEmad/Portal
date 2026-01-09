package utils.testing;

import io.restassured.response.Response;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static core.base.CoreTestBase.getSoftAssert;

;

/**
 * Comprehensive Contract Validation Helper for API Testing
 * Provides reusable methods for detailed contract validations including:
 * - Performance contracts (response times)
 * - Header contracts (Content-Type, security headers, etc.)
 * - Status code contracts
 * - Data format contracts
 * - Security contracts
 */
public class ContractValidationHelper {

    private static final Logger logger = LoggerUtils.getLogger(ContractValidationHelper.class);

    // Performance thresholds (configurable)
    private static final long DEFAULT_RESPONSE_TIME_THRESHOLD = 5000; // 5 seconds
    private static final long FAST_RESPONSE_TIME_THRESHOLD = 2000;    // 2 seconds
    private static final long SLOW_RESPONSE_TIME_THRESHOLD = 10000;   // 10 seconds

    // Default constructor for ThreadLocal instantiation
    public ContractValidationHelper() {
        // Empty constructor - all methods are static
    }

    /**
     * Validate essential HTTP header contracts
     */
    public static void validateHeaderContract(Response response, String apiName) {
        logger.info("🔍 Validating header contract for: {}", apiName);

        // Essential headers
        getSoftAssert().assertTrue(response.getHeaders().hasHeaderWithName("Content-Type"),
                String.format("%s response should have Content-Type header", apiName));

        getSoftAssert().assertTrue(response.getHeaders().hasHeaderWithName("Date"),
                String.format("%s response should have Date header", apiName));

        // Content-Type validation
        String contentType = response.getContentType();
        if (contentType != null) {
            getSoftAssert().assertTrue(contentType.contains("application/json"),
                    String.format("%s response Content-Type should be application/json, got: %s", apiName, contentType));
        }

        // Server information (if present)
        if (response.getHeaders().hasHeaderWithName("Server")) {
            String server = response.getHeader("Server");
            logger.info("📡 {} API Server: {}", apiName, server);
        }

        logger.info("✅ Header contract validation completed for: {}", apiName);
    }

    /**
     * Validate that response doesn't expose sensitive information
     */
    public static void validateSensitiveDataExposure(Response response, String apiName) {
        logger.info("🔐 Validating sensitive data exposure for: {}", apiName);

        String responseBody = response.getBody().asString();

        // Check for common sensitive data patterns
        getSoftAssert().assertFalse(responseBody.toLowerCase().contains("password"),
                String.format("%s response should not contain password information", apiName));

        getSoftAssert().assertFalse(responseBody.toLowerCase().contains("secret"),
                String.format("%s response should not contain secret information", apiName));

        getSoftAssert().assertFalse(responseBody.toLowerCase().contains("key") && !responseBody.toLowerCase().contains("api"),
                String.format("%s response should not contain key information (except API keys in controlled contexts)", apiName));

        // Check for financial sensitive data
        getSoftAssert().assertFalse(responseBody.toLowerCase().contains("card") && responseBody.toLowerCase().contains("number"),
                String.format("%s response should not contain full card information", apiName));

        getSoftAssert().assertFalse(responseBody.toLowerCase().contains("cvv") || responseBody.toLowerCase().contains("cvc"),
                String.format("%s response should not contain CVV/CVC information", apiName));

        getSoftAssert().assertFalse(responseBody.toLowerCase().contains("pin"),
                String.format("%s response should not contain PIN information", apiName));

        logger.info("✅ Sensitive data exposure validation completed for: {}", apiName);
    }

    /**
     * Validate response structure contracts for successful responses
     * This method validates that successful responses contain meaningful data structure
     * without being overly restrictive about specific field names
     */
    public static void validateResponseStructure(Response response, String apiName) {
        logger.info("📋 Validating response structure for: {}", apiName);

        String responseBody = response.getBody().asString();
        int statusCode = response.getStatusCode();

        // For successful responses, validate expected structure
        if (statusCode >= 200 && statusCode < 300) {
            validateSuccessfulResponseStructure(responseBody, apiName);
        }

        // For error responses, validate error structure
        if (statusCode >= 400) {
            validateErrorResponseStructure(responseBody, apiName);
        }

        logger.info("✅ Response structure validation completed for: {}", apiName);
    }

    /**
     * Validate successful response structure with flexible patterns
     */
    private static void validateSuccessfulResponseStructure(String responseBody, String apiName) {
        String lowerCaseBody = responseBody.toLowerCase();

        // Check for common success indicators
        boolean hasSuccessField = lowerCaseBody.contains("success");
        boolean hasMessageField = lowerCaseBody.contains("message");
        boolean hasDataField = lowerCaseBody.contains("data");
        boolean hasIdField = lowerCaseBody.contains("\"id\":");
        boolean hasResultField = lowerCaseBody.contains("result");
        boolean hasStatusField = lowerCaseBody.contains("status");

        // Additional meaningful structure indicators
        boolean hasTimestampField = lowerCaseBody.contains("createdat") ||
                lowerCaseBody.contains("updatedat") ||
                lowerCaseBody.contains("timestamp");

        // Check if response contains objects or arrays (meaningful structure)
        boolean hasObjectStructure = responseBody.contains("{") && responseBody.contains("}");
        boolean hasArrayStructure = responseBody.contains("[") && responseBody.contains("]");

        // At least one of these should be present for a meaningful response
        boolean hasValidStructure = hasSuccessField || hasMessageField || hasDataField ||
                hasIdField || hasResultField || hasStatusField ||
                hasTimestampField || hasArrayStructure;

        getSoftAssert().assertTrue(hasValidStructure,
                String.format("%s successful response should contain meaningful structure. " +
                        "Expected at least one of: success, message, data, id, result, status, timestamp, or array structure. " +
                        "Response body: %s", apiName, responseBody.length() > 200 ? responseBody.substring(0, 200) + "..." : responseBody));

        // Additional validation for object structure
        if (hasObjectStructure) {
            // Ensure it's not just empty braces
            String trimmedBody = responseBody.trim();
            getSoftAssert().assertFalse(trimmedBody.equals("{}") || trimmedBody.equals("[]"),
                    String.format("%s response should not be empty object/array", apiName));
        }
    }

    /**
     * Validate error response structure
     */
    private static void validateErrorResponseStructure(String responseBody, String apiName) {
        String lowerCaseBody = responseBody.toLowerCase();

        boolean hasErrorField = lowerCaseBody.contains("error");
        boolean hasMessageField = lowerCaseBody.contains("message");
        boolean hasDetailsField = lowerCaseBody.contains("details");
        boolean hasCodeField = lowerCaseBody.contains("code");

        getSoftAssert().assertTrue(hasErrorField || hasMessageField || hasDetailsField || hasCodeField,
                String.format("%s error response should contain error information. " +
                        "Expected at least one of: error, message, details, or code field. " +
                        "Response body: %s", apiName, responseBody.length() > 200 ? responseBody.substring(0, 200) + "..." : responseBody));
    }

    /**
     * Validate comprehensive API contract including performance, headers, and security
     */
    public void validateComprehensiveContract(Response response, String apiName) {
        logger.info("🔍 Validating comprehensive contract for: {}", apiName);

        validatePerformanceContract(response, apiName);
        validateHeaderContract(response, apiName);
        validateSecurityContract(response, apiName);
        validateDataFormatContract(response, apiName);
        validateResponseStructure(response, apiName);

        logger.info("✅ Comprehensive contract validation completed for: {}", apiName);
    }

    /**
     * Validate API performance contracts
     */
    public void validatePerformanceContract(Response response, String apiName) {
        long responseTime = response.getTimeIn(TimeUnit.MILLISECONDS);

        // Basic performance contract
        getSoftAssert().assertTrue(responseTime < DEFAULT_RESPONSE_TIME_THRESHOLD,
                String.format("%s API response time should be under %dms: actual %dms",
                        apiName, DEFAULT_RESPONSE_TIME_THRESHOLD, responseTime));

        // Performance categorization for monitoring
        if (responseTime < FAST_RESPONSE_TIME_THRESHOLD) {
            logger.info("⚡ {} API performance: FAST ({}ms)", apiName, responseTime);
        } else {
            logger.info("✅ {} API performance: ACCEPTABLE ({}ms)", apiName, responseTime);
        }

        // Validate response time is reasonable (not zero or negative)
        getSoftAssert().assertTrue(responseTime > 0,
                String.format("%s API response time should be positive: %dms", apiName, responseTime));
    }

    /**
     * Validate security-related header contracts
     */
    public void validateSecurityContract(Response response, String apiName) {
        logger.info("🔒 Validating security contract for: {}", apiName);

        // Security headers (warn if missing, don't fail)
        List<String> securityHeaders = Arrays.asList(
                "X-Content-Type-Options",
                "X-Frame-Options",
                "X-XSS-Protection",
                "Strict-Transport-Security",
                "Content-Security-Policy"
        );

        int presentSecurityHeaders = 0;
        for (String header : securityHeaders) {
            if (response.getHeaders().hasHeaderWithName(header)) {
                presentSecurityHeaders++;
                logger.info("✅ Security header present: {} = {}", header, response.getHeader(header));
            } else {
                logger.warn("⚠️ Security header missing: {}", header);
            }
        }

        // At least some security headers should be present
        if (presentSecurityHeaders > 0) {
            logger.info("✅ {} API has {} security headers configured", apiName, presentSecurityHeaders);
        } else {
            logger.warn("⚠️ {} API has no security headers configured", apiName);
        }

        // CORS headers (for web APIs)
        if (response.getHeaders().hasHeaderWithName("Access-Control-Allow-Origin")) {
            String corsOrigin = response.getHeader("Access-Control-Allow-Origin");
            logger.info("🌐 {} API CORS Origin: {}", apiName, corsOrigin);
        }

        // Validate response doesn't expose sensitive information
        validateSensitiveDataExposure(response, apiName);
    }

    /**
     * Validate data format contracts
     */
    public void validateDataFormatContract(Response response, String apiName) {
        logger.info("📋 Validating data format contract for: {}", apiName);

        // Status code validation
        int statusCode = response.getStatusCode();
        getSoftAssert().assertTrue(statusCode >= 200 && statusCode < 300,
                String.format("%s API should return 2xx status code, got: %d with response body %s", apiName, statusCode, response.asPrettyString()));

        // Response body presence
        String responseBody = response.asPrettyString();
        getSoftAssert().assertTrue(responseBody != null && !responseBody.trim().isEmpty(),
                String.format("%s response body should not be empty", apiName));

        // JSON validity (basic check)
        try {
            response.jsonPath().get(); // This will throw if not valid JSON
            logger.info("✅ {} response is valid JSON", apiName);
        } catch (Exception e) {
            getSoftAssert().fail(String.format("%s response should be valid JSON: %s", apiName, e.getMessage()));
        }

        // Response size validation (reasonable limits)
        int responseSize = responseBody.length();
        getSoftAssert().assertTrue(responseSize < 10_000_000, // 10MB limit
                String.format("%s response size should be reasonable: %d bytes", apiName, responseSize));

        if (responseSize < 1000) {
            logger.info("📦 {} response size: SMALL ({} bytes)", apiName, responseSize);
        } else if (responseSize < 100_000) {
            logger.info("📦 {} response size: MEDIUM ({} bytes)", apiName, responseSize);
        } else {
            logger.warn("📦 {} response size: LARGE ({} bytes)", apiName, responseSize);
        }
    }

    /**
     * Validate API versioning contracts
     */
    public void validateVersioningContract(Response response, String apiName) {
        logger.info("🔢 Validating versioning contract for: {}", apiName);

        // Check for API version headers
        List<String> versionHeaders = Arrays.asList("API-Version", "X-API-Version", "Version");

        for (String header : versionHeaders) {
            if (response.getHeaders().hasHeaderWithName(header)) {
                String version = response.getHeader(header);
                logger.info("📊 {} API Version: {}", apiName, version);

                // Validate version format (e.g., v1, v2, 1.0, etc.)
                getSoftAssert().assertTrue(version.matches("^[vV]?\\d+(\\.\\d+)*$"),
                        String.format("%s API version should follow semantic versioning: %s", apiName, version));
                return;
            }
        }

        // Check if version is in URL path (safely)
        try {
            io.restassured.http.Cookie versionCookie = response.then().extract().response().getDetailedCookie("version");
            if (versionCookie != null && versionCookie.getValue() != null) {
                String version = versionCookie.getValue();
                logger.info("📊 {} API version from cookie: {}", apiName, version);
            } else {
                logger.warn("⚠️ {} API version not clearly specified", apiName);
            }
        } catch (Exception e) {
            logger.warn("⚠️ {} API version not clearly specified (could not extract version info)", apiName);
        }
    }

    /**
     * Validate caching contracts
     */
    public void validateCachingContract(Response response, String apiName) {
        logger.info("💾 Validating caching contract for: {}", apiName);

        // Cache control headers
        if (response.getHeaders().hasHeaderWithName("Cache-Control")) {
            String cacheControl = response.getHeader("Cache-Control");
            logger.info("💾 {} API Cache-Control: {}", apiName, cacheControl);
        }

        if (response.getHeaders().hasHeaderWithName("ETag")) {
            String etag = response.getHeader("ETag");
            logger.info("🏷️ {} API ETag: {}", apiName, etag);
        }

        if (response.getHeaders().hasHeaderWithName("Last-Modified")) {
            String lastModified = response.getHeader("Last-Modified");
            logger.info("📅 {} API Last-Modified: {}", apiName, lastModified);
        }
    }

    /**
     * Validate rate limiting contracts
     */
    public void validateRateLimitingContract(Response response, String apiName) {
        logger.info("🚦 Validating rate limiting contract for: {}", apiName);

        // Rate limiting headers
        List<String> rateLimitHeaders = Arrays.asList(
                "X-RateLimit-Limit",
                "X-RateLimit-Remaining",
                "X-RateLimit-Reset",
                "Retry-After"
        );

        for (String header : rateLimitHeaders) {
            if (response.getHeaders().hasHeaderWithName(header)) {
                String value = response.getHeader(header);
                logger.info("🚦 {} rate limit header: {} = {}", apiName, header, value);
            }
        }
    }

    /**
     * Quick contract validation for basic checks
     */
    public void validateBasicContract(Response response, String apiName) {
        validatePerformanceContract(response, apiName);
        validateHeaderContract(response, apiName);
        validateDataFormatContract(response, apiName);
        validateSensitiveDataExposure(response, apiName);
    }

    /**
     * Extended contract validation for comprehensive testing
     */
    public void validateExtendedContract(Response response, String apiName) {
        validateComprehensiveContract(response, apiName);
        validateVersioningContract(response, apiName);
        validateCachingContract(response, apiName);
        validateRateLimitingContract(response, apiName);
    }

    // ==================== CONVENIENCE METHODS FOR SIMPLIFIED TESTING ====================

    /**
     * Complete API contract validation including status, schema, and extended contracts
     * This is the all-in-one method for most contract tests
     */
    public void validateCompleteApiContract(Response response, String apiName, String schemaPath) {
        logger.info("🎯 Performing complete contract validation for: {}", apiName);
        
        // 1. Basic status validation
        getSoftAssert().assertTrue(response.getStatusCode() >= 200 && response.getStatusCode() < 300, 
                String.format("%s should return successful status code, but got: %d", apiName, response.getStatusCode()));
        
        // 2. JSON Schema validation (if schema provided)
        if (schemaPath != null && !schemaPath.trim().isEmpty()) {
            try {
                response.then().assertThat().body(io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema(
                        new java.io.File("src/test/resources/schemas/" + schemaPath)));
                logger.info("✅ {} response validated against schema: {}", apiName, schemaPath);
            } catch (Exception e) {
                logger.warn("⚠️ Schema validation failed for {}: {}", apiName, e.getMessage());
                getSoftAssert().fail(String.format("Schema validation failed for %s: %s", apiName, e.getMessage()));
            }
        }
        
        // 3. Extended contract validation
        validateExtendedContract(response, apiName);
        
        logger.info("🎉 Complete contract validation finished for: {}", apiName);
    }

    /**
     * Complete API contract validation without schema (for APIs without schemas)
     */
    public void validateCompleteApiContract(Response response, String apiName) {
        validateCompleteApiContract(response, apiName, null);
    }

    /**
     * Smoke test contract validation - lighter validation for quick smoke tests
     */
    public void validateSmokeContract(Response response, String apiName, String schemaPath) {
        logger.info("💨 Performing smoke contract validation for: {}", apiName);
        
        // Basic status validation
        getSoftAssert().assertTrue(response.getStatusCode() >= 200 && response.getStatusCode() < 300, 
                String.format("%s should return successful status code for smoke test, but got: %d", apiName, response.getStatusCode()));
        
        // Schema validation (if provided)
        if (schemaPath != null && !schemaPath.trim().isEmpty()) {
            try {
                response.then().assertThat().body(io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchema(
                        new java.io.File("src/test/resources/schemas/" + schemaPath)));
                logger.info("✅ {} smoke test schema validation passed", apiName);
            } catch (Exception e) {
                logger.warn("⚠️ Smoke test schema validation failed for {}: {}", apiName, e.getMessage());
            }
        }
        
        // Basic contract validation only
        validateBasicContract(response, apiName);
        
        logger.info("✅ Smoke contract validation completed for: {}", apiName);
    }

    /**
     * Smoke test contract validation without schema
     */
    public void validateSmokeContract(Response response, String apiName) {
        validateSmokeContract(response, apiName, null);
    }

    /**
     * Performance-focused contract validation
     */
    public void validatePerformanceTestContract(Response response, String apiName, long maxResponseTime) {
        logger.info("⚡ Performing performance-focused contract validation for: {}", apiName);
        
        // Status validation
        getSoftAssert().assertTrue(response.getStatusCode() >= 200 && response.getStatusCode() < 300, 
                String.format("%s should return successful status code, but got: %d", apiName, response.getStatusCode()));
        
        // Custom performance validation with specific threshold
        long responseTime = response.getTimeIn(TimeUnit.MILLISECONDS);
        getSoftAssert().assertTrue(responseTime <= maxResponseTime, 
                String.format("%s response time should be <= %dms, but was: %dms", apiName, maxResponseTime, responseTime));
        
        // Standard performance validation
        validatePerformanceContract(response, apiName);
        
        // Basic validations
        validateHeaderContract(response, apiName);
        validateDataFormatContract(response, apiName);
        
        logger.info("✅ Performance contract validation completed for: {} ({}ms)", apiName, responseTime);
    }

    /**
     * Performance-focused contract validation with default threshold
     */
    public void validatePerformanceTestContract(Response response, String apiName) {
        validatePerformanceTestContract(response, apiName, FAST_RESPONSE_TIME_THRESHOLD);
    }

    /**
     * Security-focused contract validation
     */
    public void validateSecurityTestContract(Response response, String apiName) {
        logger.info("🔒 Performing security-focused contract validation for: {}", apiName);
        
        // Status validation
        getSoftAssert().assertTrue(response.getStatusCode() >= 200 && response.getStatusCode() < 300, 
                String.format("%s should return successful status code, but got: %d", apiName, response.getStatusCode()));
        
        // Comprehensive security validation
        validateSecurityContract(response, apiName);
        
        // Header validation
        validateHeaderContract(response, apiName);
        
        // Additional security checks
        validateSensitiveDataExposure(response, apiName);
        
        // Performance validation (security tests should also be fast)
        validatePerformanceContract(response, apiName);
        
        logger.info("✅ Security contract validation completed for: {}", apiName);
    }

    /**
     * Validate multi-step flow contracts
     */
    public void validateFlowContract(java.util.List<Response> responses, java.util.List<String> stepNames, String flowName) {
        logger.info("🔄 Performing flow contract validation for: {}", flowName);
        
        getSoftAssert().assertEquals(responses.size(), stepNames.size(), 
                "Number of responses should match number of step names");
        
        for (int i = 0; i < responses.size(); i++) {
            Response response = responses.get(i);
            String stepName = stepNames.get(i);
            String fullStepName = String.format("%s - Step %d: %s", flowName, i + 1, stepName);
            
            logger.info("🔍 Validating flow step: {}", fullStepName);
            
            // Basic validation for each step
            validateBasicContract(response, fullStepName);
        }
        
        logger.info("✅ Flow contract validation completed for: {} ({} steps)", flowName, responses.size());
    }

    /**
     * CRUD operations contract validation helper
     */
    public void validateCrudContract(Response createResponse, Response readResponse, 
                                   Response deleteResponse, String apiName) {
        logger.info("🔧 Performing CRUD contract validation for: {}", apiName);
        
        // CREATE validation
        if (createResponse != null) {
            getSoftAssert().assertTrue(createResponse.getStatusCode() == 200 || createResponse.getStatusCode() == 201, 
                    String.format("%s CREATE should return 200/201, but got: %d", apiName, createResponse.getStatusCode()));
            validateBasicContract(createResponse, apiName + " - CREATE");
        }
        
        // READ validation
        if (readResponse != null) {
            getSoftAssert().assertEquals(readResponse.getStatusCode(), 200, 
                    String.format("%s READ should return 200, but got: %d", apiName, readResponse.getStatusCode()));
            validateBasicContract(readResponse, apiName + " - READ");
        }
        
        // DELETE validation
        if (deleteResponse != null) {
            getSoftAssert().assertTrue(deleteResponse.getStatusCode() == 200 || deleteResponse.getStatusCode() == 204, 
                    String.format("%s DELETE should return 200/204, but got: %d", apiName, deleteResponse.getStatusCode()));
            validateBasicContract(deleteResponse, apiName + " - DELETE");
        }
        
        logger.info("✅ CRUD contract validation completed for: {}", apiName);
    }

    /**
     * Error response contract validation
     */
    public void validateErrorContract(Response response, String apiName, int expectedErrorCode) {
        logger.info("❌ Performing error contract validation for: {}", apiName);
        
        // Status validation
        getSoftAssert().assertEquals(response.getStatusCode(), expectedErrorCode, 
                String.format("%s should return error code %d, but got: %d", apiName, expectedErrorCode, response.getStatusCode()));
        
        // Error response structure validation
        validateErrorResponseStructure(response.getBody().asString(), apiName);
        
        // Basic headers should still be present
        validateHeaderContract(response, apiName);
        
        // Performance should still be good for error responses
        validatePerformanceContract(response, apiName);
        
        logger.info("✅ Error contract validation completed for: {} (error code: {})", apiName, expectedErrorCode);
    }
} 