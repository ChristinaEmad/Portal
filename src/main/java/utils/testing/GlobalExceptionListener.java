package utils.testing;

import org.slf4j.Logger;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;
import utils.common.LoggerUtils;
import utils.reporting.SmartTestReporter;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe global exception handler using TestNG IInvokedMethodListener
 * 
 * Features:
 * - Automatic exception categorization and analysis
 * - Thread-safe parallel execution support
 * - Integration with existing SmartTestReporter
 * - Zero code changes required in test methods
 * - Comprehensive exception statistics and reporting
 * 
 * Thread Safety:
 * - Uses ThreadLocal for per-thread context isolation
 * - ConcurrentHashMap for thread-safe statistics collection
 * - AtomicLong for thread-safe counters
 * - No shared mutable state between threads
 */
public class GlobalExceptionListener implements IInvokedMethodListener {
    private static final Logger logger = LoggerUtils.getLogger(GlobalExceptionListener.class);
    
    // Thread-safe statistics collection
    private static final AtomicLong totalExceptions = new AtomicLong(0);
    private static final AtomicLong apiExceptions = new AtomicLong(0);
    private static final AtomicLong assertionExceptions = new AtomicLong(0);
    private static final AtomicLong timeoutExceptions = new AtomicLong(0);
    private static final AtomicLong driverExceptions = new AtomicLong(0);
    private static final AtomicLong unknownExceptions = new AtomicLong(0);
    
    // Thread-safe exception tracking per test
    private static final ConcurrentHashMap<String, ExceptionContext> exceptionContextMap = new ConcurrentHashMap<>();
    
    // Thread-local context for current test execution
    private static final ThreadLocal<String> currentTestKey = new ThreadLocal<>();
    
    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        // Set up thread-local context for this test execution
        String testKey = generateTestKey(method, testResult);
        currentTestKey.set(testKey);
        
        logger.debug("🔍 Starting exception monitoring for: {} [Thread: {}]", 
                    testKey, Thread.currentThread().getName());
    }
    
    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        try {
            // Check if an exception occurred
            Throwable throwable = testResult.getThrowable();
            if (throwable != null) {
                handleGlobalException(throwable, method, testResult);
            }
        } finally {
            // Clean up thread-local context
            currentTestKey.remove();
        }
    }
    
    /**
     * Main exception handling logic - thread-safe and comprehensive
     */
    private void handleGlobalException(Throwable throwable, IInvokedMethod method, ITestResult testResult) {
        String testKey = generateTestKey(method, testResult);
        String threadName = Thread.currentThread().getName();
        
        // Increment total exception counter (thread-safe)
        totalExceptions.incrementAndGet();
        
        // Categorize and analyze the exception
        ExceptionCategory category = categorizeException(throwable);
        incrementCategoryCounter(category);
        
        // Create exception context (thread-safe)
        ExceptionContext context = new ExceptionContext(
            testKey,
            threadName,
            throwable,
            category,
            method.getTestMethod().getMethodName(),
            method.isTestMethod(),
            System.currentTimeMillis()
        );
        
        // Store context for analysis (thread-safe)
        exceptionContextMap.put(testKey + "_" + System.nanoTime(), context);
        
        // Enhanced logging with thread information
        logExceptionDetails(context);
        
        // Integration with existing SmartTestReporter
        if (method.isTestMethod()) {
            SmartTestReporter.logTestFailure(testResult);
        }
        
        // Provide intelligent suggestions based on exception type
        provideSuggestions(context);
        
        logger.info("🔍 Exception handled globally for test: {} [Thread: {}]", testKey, threadName);
    }
    
    /**
     * Thread-safe exception categorization
     */
    private ExceptionCategory categorizeException(Throwable throwable) {
        String exceptionType = throwable.getClass().getSimpleName();
        String message = throwable.getMessage() != null ? throwable.getMessage().toLowerCase() : "";
        
        // API-related exceptions
        if (message.contains("connection") || message.contains("timeout") || 
            message.contains("http") || exceptionType.contains("ConnectException")) {
            return ExceptionCategory.API_CONNECTION;
        }
        
        // Timeout exceptions
        if (message.contains("timeout") || exceptionType.contains("TimeoutException") ||
            message.contains("wait") || message.contains("timed out")) {
            return ExceptionCategory.TIMEOUT;
        }
        
        // Assertion failures
        if (exceptionType.contains("AssertionError") || exceptionType.contains("AssertionException") ||
            message.contains("expected") || message.contains("assertion")) {
            return ExceptionCategory.ASSERTION_FAILURE;
        }
        
        // WebDriver/Mobile driver exceptions
        if (exceptionType.contains("WebDriverException") || exceptionType.contains("NoSuchElementException") ||
            exceptionType.contains("StaleElementReferenceException") || message.contains("driver") ||
            message.contains("element") || message.contains("appium")) {
            return ExceptionCategory.DRIVER_ISSUE;
        }
        
        // Schema/Contract validation
        if (message.contains("schema") || message.contains("json") || 
            exceptionType.contains("JsonSchemaException")) {
            return ExceptionCategory.SCHEMA_VALIDATION;
        }
        
        return ExceptionCategory.UNKNOWN;
    }
    
    /**
     * Thread-safe counter increment
     */
    private void incrementCategoryCounter(ExceptionCategory category) {
        switch (category) {
            case API_CONNECTION:
                apiExceptions.incrementAndGet();
                break;
            case ASSERTION_FAILURE:
                assertionExceptions.incrementAndGet();
                break;
            case TIMEOUT:
                timeoutExceptions.incrementAndGet();
                break;
            case DRIVER_ISSUE:
                driverExceptions.incrementAndGet();
                break;
            default:
                unknownExceptions.incrementAndGet();
                break;
        }
    }
    
    /**
     * Enhanced exception logging with thread context
     */
    private void logExceptionDetails(ExceptionContext context) {
        logger.error("🚨 GLOBAL EXCEPTION CAUGHT:");
        logger.error("   🧪 Test: {}", context.getTestName());
        logger.error("   🧵 Thread: {}", context.getThreadName());
        logger.error("   📂 Category: {}", context.getCategory());
        logger.error("   ⚡ Type: {}", context.getThrowable().getClass().getSimpleName());
        logger.error("   💬 Message: {}", context.getThrowable().getMessage());
        logger.error("   🕒 Timestamp: {}", new java.util.Date(context.getTimestamp()));
        logger.error("   🔧 Method Type: {}", context.isTestMethod() ? "Test Method" : "Configuration Method");
    }
    
    /**
     * Provide intelligent suggestions based on exception category
     */
    private void provideSuggestions(ExceptionContext context) {
        switch (context.getCategory()) {
            case API_CONNECTION:
                logger.error("💡 SUGGESTION: Check API endpoint availability and network connectivity");
                logger.error("   - Verify service is running");
                logger.error("   - Check environment configuration");
                logger.error("   - Consider increasing timeout values");
                break;
                
            case TIMEOUT:
                logger.error("💡 SUGGESTION: Performance issue detected");
                logger.error("   - Increase wait timeouts");
                logger.error("   - Check system performance");
                logger.error("   - Review test data complexity");
                break;
                
            case ASSERTION_FAILURE:
                logger.error("💡 SUGGESTION: Data validation failure");
                logger.error("   - Verify test data accuracy");
                logger.error("   - Check API response format");
                logger.error("   - Review expected vs actual values");
                break;
                
            case DRIVER_ISSUE:
                logger.error("💡 SUGGESTION: UI automation issue");
                logger.error("   - Check element locators");
                logger.error("   - Verify page load completion");
                logger.error("   - Review driver configuration");
                break;
                
            case SCHEMA_VALIDATION:
                logger.error("💡 SUGGESTION: Contract validation failure");
                logger.error("   - Verify API response structure");
                logger.error("   - Check schema file accuracy");
                logger.error("   - Review API version compatibility");
                break;
                
            default:
                logger.error("💡 SUGGESTION: Review exception details and stack trace");
                break;
        }
    }
    
    /**
     * Generate unique test key for thread-safe tracking
     */
    private String generateTestKey(IInvokedMethod method, ITestResult testResult) {
        return testResult.getTestClass().getName() + "." + method.getTestMethod().getMethodName();
    }
    
    /**
     * Thread-safe statistics reporting
     */
    public static void logGlobalExceptionStatistics() {
        long total = totalExceptions.get();
        
        if (total == 0) {
            logger.info("📊 No exceptions captured during test execution");
            return;
        }
        
        logger.info("📊 GLOBAL EXCEPTION STATISTICS:");
        logger.info("   🔢 Total Exceptions: {}", total);
        logger.info("   🌐 API Exceptions: {} ({:.1f}%)", apiExceptions.get(), (apiExceptions.get() * 100.0 / total));
        logger.info("   ❌ Assertion Failures: {} ({:.1f}%)", assertionExceptions.get(), (assertionExceptions.get() * 100.0 / total));
        logger.info("   ⏰ Timeout Exceptions: {} ({:.1f}%)", timeoutExceptions.get(), (timeoutExceptions.get() * 100.0 / total));
        logger.info("   🚗 Driver Issues: {} ({:.1f}%)", driverExceptions.get(), (driverExceptions.get() * 100.0 / total));
        logger.info("   ❓ Unknown Exceptions: {} ({:.1f}%)", unknownExceptions.get(), (unknownExceptions.get() * 100.0 / total));
        logger.info("   📈 Exception Contexts Captured: {}", exceptionContextMap.size());
        
        // Provide recommendations
        if (apiExceptions.get() > (total * 0.3)) {
            logger.warn("⚠️  High API exception rate - check service stability");
        }
        if (timeoutExceptions.get() > (total * 0.2)) {
            logger.warn("⚠️  High timeout rate - consider performance optimization");
        }
    }
    
    /**
     * Reset all statistics (useful for new test runs)
     */
    public static void resetStatistics() {
        totalExceptions.set(0);
        apiExceptions.set(0);
        assertionExceptions.set(0);
        timeoutExceptions.set(0);
        driverExceptions.set(0);
        unknownExceptions.set(0);
        exceptionContextMap.clear();
        logger.debug("Reset all global exception statistics");
    }
    
    /**
     * Get current exception statistics (thread-safe)
     */
    public static ExceptionStatistics getStatistics() {
        return new ExceptionStatistics(
            totalExceptions.get(),
            apiExceptions.get(),
            assertionExceptions.get(),
            timeoutExceptions.get(),
            driverExceptions.get(),
            unknownExceptions.get()
        );
    }
    
    // ============ INNER CLASSES ============
    
    /**
     * Exception category enumeration
     */
    public enum ExceptionCategory {
        API_CONNECTION,
        ASSERTION_FAILURE,
        TIMEOUT,
        DRIVER_ISSUE,
        SCHEMA_VALIDATION,
        UNKNOWN
    }
    
    /**
     * Thread-safe exception context holder
     */
    private static class ExceptionContext {
        private final String testKey;
        private final String threadName;
        private final Throwable throwable;
        private final ExceptionCategory category;
        private final String testName;
        private final boolean isTestMethod;
        private final long timestamp;
        
        public ExceptionContext(String testKey, String threadName, Throwable throwable, 
                              ExceptionCategory category, String testName, boolean isTestMethod, long timestamp) {
            this.testKey = testKey;
            this.threadName = threadName;
            this.throwable = throwable;
            this.category = category;
            this.testName = testName;
            this.isTestMethod = isTestMethod;
            this.timestamp = timestamp;
        }
        
        // Getters
        public String getTestKey() { return testKey; }
        public String getThreadName() { return threadName; }
        public Throwable getThrowable() { return throwable; }
        public ExceptionCategory getCategory() { return category; }
        public String getTestName() { return testName; }
        public boolean isTestMethod() { return isTestMethod; }
        public long getTimestamp() { return timestamp; }
    }
    
    /**
     * Immutable statistics holder
     */
    public static class ExceptionStatistics {
        private final long total;
        private final long apiExceptions;
        private final long assertionExceptions;
        private final long timeoutExceptions;
        private final long driverExceptions;
        private final long unknownExceptions;
        
        public ExceptionStatistics(long total, long apiExceptions, long assertionExceptions, 
                                 long timeoutExceptions, long driverExceptions, long unknownExceptions) {
            this.total = total;
            this.apiExceptions = apiExceptions;
            this.assertionExceptions = assertionExceptions;
            this.timeoutExceptions = timeoutExceptions;
            this.driverExceptions = driverExceptions;
            this.unknownExceptions = unknownExceptions;
        }
        
        // Getters
        public long getTotal() { return total; }
        public long getApiExceptions() { return apiExceptions; }
        public long getAssertionExceptions() { return assertionExceptions; }
        public long getTimeoutExceptions() { return timeoutExceptions; }
        public long getDriverExceptions() { return driverExceptions; }
        public long getUnknownExceptions() { return unknownExceptions; }
    }
}
