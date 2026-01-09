package utils.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.testng.ITestContext;
import org.testng.ITestResult;

import java.time.Duration;
import java.util.UUID;

/**
 * Utility class for logging operations.
 */
public class LoggerUtils {
    
    private static final String TEST_ID = "testId";
    private static final String TEST_NAME = "testName";
    private static final String TEST_CLASS = "testClass";
    
    private LoggerUtils() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Gets a logger instance for the specified class.
     * 
     * @param clazz The class to get a logger for
     * @return Logger instance
     */
    public static Logger getLogger(Class<?> clazz) {
        return LoggerFactory.getLogger(clazz);
    }

    /**
     * Logs a message with performance metrics.
     *
     * @param logger The logger to use
     * @param message Message to log
     * @param startTime Start time in milliseconds
     */
    public static void logPerformance(Logger logger, String message, long startTime) {
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        logger.info("{} completed in {} ms", message, duration);
    }

    /**
     * Initializes the test context with a unique ID and test information from ITestContext.
     *
     * @param context The TestNG test context
     */
    public static void initTestContext(ITestContext context) {
        String testId = UUID.randomUUID().toString();
        String testClass = context.getCurrentXmlTest().getXmlClasses().get(0).getName();
        String testName = context.getName();

        MDC.put(TEST_ID, testId);
        MDC.put(TEST_NAME, testName);
        MDC.put(TEST_CLASS, testClass);

        Logger logger = getLogger(LoggerUtils.class);
        logger.info("Test context initialized - ID: {}, Class: {}, Test: {}",
                testId, testClass, testName);
    }

    /**
     * Initializes the test context with a unique ID and test information from ITestResult.
     *
     * @param result The TestNG test result
     */
    public static void initTestContext(ITestResult result) {
        String testId = UUID.randomUUID().toString();
        String testClass = result.getTestClass().getName();
        String testName = result.getName();

        MDC.put(TEST_ID, testId);
        MDC.put(TEST_NAME, testName);
        MDC.put(TEST_CLASS, testClass);

        Logger logger = getLogger(LoggerUtils.class);
        logger.info("Test context initialized - ID: {}, Class: {}, Test: {}",
                testId, testClass, testName);
    }
    /**
     * Clears the test context.
     */
    public static void clearContext() {
        MDC.remove(TEST_ID);
        MDC.remove(TEST_NAME);
        MDC.remove(TEST_CLASS);
        MDC.clear();
    }
    
    /**
     * Logs the start of a test.
     * 
     * @param logger The logger to use
     * @param testName The name of the test
     */
    public static void logTestStart(Logger logger, String testName) {
        logger.info("========== STARTING TEST: {} ==========", testName);
    }
    
    /**
     * Logs the end of a test with execution time.
     * 
     * @param logger The logger to use
     * @param testName The name of the test
     * @param duration The test duration
     */
    public static void logTestEnd(Logger logger, String testName, Duration duration) {
        logger.info("========== FINISHED TEST: {} (Duration: {} seconds) ==========", 
                   testName, duration.toSeconds());
    }
} 