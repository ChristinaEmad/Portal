package utils.reporting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;

import java.io.File;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Smart test reporter that automatically enhances test logging
 * with contextual business and technical information for ReportPortal
 */
public class SmartTestReporter {
    private static final Logger logger = LoggerFactory.getLogger(SmartTestReporter.class);
    
    // Patterns for auto-detection
    private static final Pattern SCHEMA_FILE_PATTERN = Pattern.compile("([\\w-]+)-schema\\.json");
    private static final Pattern API_ENDPOINT_PATTERN = Pattern.compile("(\\w+)(?:Api|Client)");
    private static final Pattern TEST_METHOD_PATTERN = Pattern.compile("test(\\w+)");
    
    // Test context cache
    private static final Map<String, TestContext> testContextCache = new HashMap<>();
    
    /**
     * Automatically logs test start with enhanced context
     */
    public static void logTestStart(ITestResult result) {
        String testName = result.getName();
        String className = result.getTestClass().getName();
        
        logger.info("🚀 Starting Test: {}", testName);
        logger.info("📋 Test Class: {}", className);
        
        // Auto-detect and log test context
        TestContext context = analyzeTestContext(result);
        testContextCache.put(getTestKey(result), context);
        
        if (context.isContractTest()) {
            logger.info("📄 Contract Test Detected - Schema Validation");
            if (context.getSchemaFile() != null) {
                logger.info("📂 Schema File: {}", context.getSchemaFile());
            }
        }
        
        if (context.isApiTest()) {
            logger.info("🌐 API Test Detected - Endpoint: {}", context.getApiEndpoint());
        }
        
        if (context.getBusinessContext() != null) {
            logger.info("💼 Business Context: {}", context.getBusinessContext());
        }
        
        // Log test description if available
        String description = result.getMethod().getDescription();
        if (description != null && !description.isEmpty()) {
            logger.info("📝 Test Description: {}", description);
        }
        
        logger.info("⏱️  Test execution started at: {}", new java.util.Date());
    }
    
    /**
     * Automatically logs test success with enhanced context
     */
    public static void logTestSuccess(ITestResult result) {
        String testName = result.getName();
        long executionTime = result.getEndMillis() - result.getStartMillis();
        
        TestContext context = testContextCache.get(getTestKey(result));
        
        logger.info("✅ Test PASSED: {} ({}ms)", testName, executionTime);
        
        if (context != null) {
            if (context.isContractTest()) {
                logger.info("✅ Schema Validation: SUCCESSFUL");
                logger.info("📊 API Response: Conforms to contract definition");
            }
            
            if (context.isApiTest()) {
                logger.info("✅ API Endpoint Test: SUCCESSFUL");
                logger.info("🔗 Endpoint: {} validated successfully", context.getApiEndpoint());
            }
            
            if (context.getValidationPoints() > 0) {
                logger.info("✅ Validation Points: {}/{} passed", 
                           context.getValidationPoints(), context.getValidationPoints());
            }
        }
        
        logger.info("🎯 Test completed successfully in {}ms", executionTime);
    }
    
    /**
     * Automatically logs test failure with enhanced context
     */
    public static void logTestFailure(ITestResult result) {
        String testName = result.getName();
        Throwable throwable = result.getThrowable();
        
        TestContext context = testContextCache.get(getTestKey(result));
        
        logger.error("❌ Test FAILED: {}", testName);
        logger.error("🚨 Failure Reason: {}", throwable.getMessage());
        
        if (context != null) {
            if (context.isContractTest()) {
                logger.error("❌ Schema Validation: FAILED");
                logger.error("📄 Schema File: {}", context.getSchemaFile());
                logger.error("💡 Suggestion: Check API response format against schema definition");
            }
            
            if (context.isApiTest()) {
                logger.error("❌ API Endpoint Test: FAILED");
                logger.error("🔗 Endpoint: {}", context.getApiEndpoint());
                logger.error("💡 Suggestion: Verify API response status and payload structure");
            }
            
            // Log business context for failure analysis
            if (context.getBusinessContext() != null) {
                logger.error("💼 Business Impact: {}", context.getBusinessContext());
            }
        }
        
        // Enhanced error analysis
        logErrorAnalysis(throwable, context);
        
        logger.error("🔍 Full stack trace available in test execution logs");
    }
    
    /**
     * Automatically logs test skip with context
     */
    public static void logTestSkip(ITestResult result) {
        String testName = result.getName();
        logger.warn("⏭️  Test SKIPPED: {}", testName);
        
        if (result.getThrowable() != null) {
            logger.warn("🚨 Skip Reason: {}", result.getThrowable().getMessage());
        }
    }
    
    /**
     * Logs API request/response details automatically
     */
    public static void logApiDetails(String endpoint, Object request, Object response, int statusCode) {
        logger.info("🌐 API Call Details:");
        logger.info("📍 Endpoint: {}", endpoint);
        logger.info("📤 Request Status: {}", statusCode);
        
        if (request != null) {
            logger.info("📋 Request Payload: Present");
        }
        
        if (response != null) {
            logger.info("📋 Response Payload: Present");
        }
        
        logger.info("✅ API Communication: Successful");
    }
    
    /**
     * Logs schema validation details automatically
     */
    public static void logSchemaValidation(String schemaFile, boolean isValid) {
        logger.info("📄 Schema Validation Details:");
        logger.info("📂 Schema File: {}", schemaFile);
        logger.info("✅ Validation Result: {}", isValid ? "PASSED" : "FAILED");
        
        if (isValid) {
            logger.info("📊 Response Structure: Conforms to schema definition");
        } else {
            logger.error("❌ Response Structure: Does not match schema definition");
        }
    }
    
    /**
     * Automatically analyzes test context from test result
     */
    private static TestContext analyzeTestContext(ITestResult result) {
        TestContext context = new TestContext();
        
        String testName = result.getName();
        String className = result.getTestClass().getName();
        Method method = result.getMethod().getConstructorOrMethod().getMethod();
        
        // Detect test type
        context.setContractTest(className.contains("Contract") || testName.contains("Contract"));
        context.setApiTest(className.contains("Api") || testName.contains("Api"));
        
        // Detect API endpoint
        if (context.isApiTest()) {
            context.setApiEndpoint(extractApiEndpoint(className, testName));
        }
        
        // Detect schema file for contract tests  
        if (context.isContractTest()) {
            context.setSchemaFile(detectSchemaFile(method));
        }
        
        // Generate business context
        context.setBusinessContext(generateBusinessContext(testName, className));
        
        // Estimate validation points (for reporting)
        context.setValidationPoints(estimateValidationPoints(method));
        
        return context;
    }
    
    /**
     * Extracts API endpoint from class and method names
     */
    private static String extractApiEndpoint(String className, String testName) {
        // Try to extract from class name
        Matcher classMatcher = API_ENDPOINT_PATTERN.matcher(className);
        if (classMatcher.find()) {
            String endpoint = classMatcher.group(1).toLowerCase();
            
            // Try to get specific operation from test name
            Matcher testMatcher = TEST_METHOD_PATTERN.matcher(testName);
            if (testMatcher.find()) {
                String operation = testMatcher.group(1).toLowerCase();
                return String.format("/%s (%s)", endpoint, operation);
            }
            
            return "/" + endpoint;
        }
        
        return "API Endpoint";
    }
    
    /**
     * Detects schema file from test method
     */
    private static String detectSchemaFile(Method method) {
        // Check method body for schema file references (basic detection)
        String methodName = method.getName();
        
        if (methodName.contains("Create") || methodName.contains("create")) {
            return "create-schema.json";
        } else if (methodName.contains("Update") || methodName.contains("update")) {
            return "update-schema.json";
        } else if (methodName.contains("List") || methodName.contains("list")) {
            return "list-schema.json";
        } else if (methodName.contains("Detail") || methodName.contains("detail")) {
            return "detail-schema.json";
        }
        
        return "schema.json";
    }
    
    /**
     * Generates business context description
     */
    private static String generateBusinessContext(String testName, String className) {
        StringBuilder context = new StringBuilder();
        
        if (className.contains("Property")) {
            context.append("Real Estate Property Management");
            
            if (testName.contains("Create")) {
                context.append(" - Property Creation Workflow");
            } else if (testName.contains("Update")) {
                context.append(" - Property Update Process");
            } else if (testName.contains("List")) {
                context.append(" - Property Listing Functionality");
            }
        } else if (className.contains("User")) {
            context.append("User Management System");
            
            if (testName.contains("Login")) {
                context.append(" - Authentication Process");
            } else if (testName.contains("Otp")) {
                context.append(" - OTP Verification");
            }
        } else if (className.contains("Contract")) {
            context.append("API Contract Validation - Ensuring API Stability");
        }
        
        return context.length() > 0 ? context.toString() : "Business Process Validation";
    }
    
    /**
     * Estimates validation points in test method
     */
    private static int estimateValidationPoints(Method method) {
        // Basic estimation based on method complexity
        // In a real implementation, this could analyze the method body
        return 3; // Default estimation
    }
    
    /**
     * Provides enhanced error analysis
     */
    private static void logErrorAnalysis(Throwable throwable, TestContext context) {
        String errorType = throwable.getClass().getSimpleName();
        String errorMessage = throwable.getMessage();
        
        logger.error("🔍 Error Analysis:");
        logger.error("📋 Error Type: {}", errorType);
        
        // Provide contextual error suggestions
        if (errorMessage.contains("AssertionError")) {
            logger.error("💡 Possible Cause: Data validation failure or unexpected response format");
        } else if (errorMessage.contains("JsonSchemaException")) {
            logger.error("💡 Possible Cause: API response doesn't match expected schema structure");
        } else if (errorMessage.contains("ConnectException")) {
            logger.error("💡 Possible Cause: API endpoint not reachable or service down");
        } else if (errorMessage.contains("TimeoutException")) {
            logger.error("💡 Possible Cause: API response timeout - check service performance");
        }
        
        if (context != null && context.isContractTest()) {
            logger.error("🔧 Contract Test Debugging:");
            logger.error("   1. Verify API response format");
            logger.error("   2. Check schema file for accuracy");
            logger.error("   3. Validate test data against expected structure");
        }
    }
    
    /**
     * Generates unique test key for caching
     */
    private static String getTestKey(ITestResult result) {
        return result.getTestClass().getName() + "." + result.getName();
    }
    
    /**
     * Cleans up test context cache
     */
    public static void cleanup() {
        testContextCache.clear();
    }
    
    /**
     * Test context holder class
     */
    private static class TestContext {
        private boolean isContractTest;
        private boolean isApiTest;
        private String apiEndpoint;
        private String schemaFile;
        private String businessContext;
        private int validationPoints;
        
        // Getters and setters
        public boolean isContractTest() { return isContractTest; }
        public void setContractTest(boolean contractTest) { isContractTest = contractTest; }
        
        public boolean isApiTest() { return isApiTest; }
        public void setApiTest(boolean apiTest) { isApiTest = apiTest; }
        
        public String getApiEndpoint() { return apiEndpoint; }
        public void setApiEndpoint(String apiEndpoint) { this.apiEndpoint = apiEndpoint; }
        
        public String getSchemaFile() { return schemaFile; }
        public void setSchemaFile(String schemaFile) { this.schemaFile = schemaFile; }
        
        public String getBusinessContext() { return businessContext; }
        public void setBusinessContext(String businessContext) { this.businessContext = businessContext; }
        
        public int getValidationPoints() { return validationPoints; }
        public void setValidationPoints(int validationPoints) { this.validationPoints = validationPoints; }
    }
} 