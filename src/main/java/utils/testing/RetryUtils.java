package utils.testing;

import org.slf4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import utils.common.LoggerUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

/**
 * Enhanced utility for retrying failed tests with proper per-test tracking.
 * Handles flaky tests by retrying them a configurable number of times.
 * 
 * IMPORTANT: When retry() returns true, TestNG automatically:
 * 1. Changes the failed test status to SKIP
 * 2. Schedules the test to run again
 * 3. The SKIP status indicates "retry in progress", not genuine skip
 */
public class RetryUtils implements IRetryAnalyzer {
    private static final Logger LOGGER = LoggerUtils.getLogger(RetryUtils.class);
    private static final int MAX_RETRY_COUNT = 3; // Default to 2 retries (3 total attempts)
    private static final String RETRY_COUNT_PROPERTY = "test.retry.count";
    
    // Track retry count per test method to avoid interference between parallel tests
    private static final Map<String, Integer> retryCountMap = new ConcurrentHashMap<>();
    
    @Override
    public boolean retry(ITestResult result) {
        String testKey = getTestKey(result);
        int maxRetryCount = getMaxRetryCount();
        int currentRetryCount = retryCountMap.getOrDefault(testKey, 0);
        
        if (currentRetryCount < maxRetryCount) {
            currentRetryCount++;
            retryCountMap.put(testKey, currentRetryCount);
            
            LOGGER.warn("🔄 RETRYING test: {} - attempt {} of {} (flaky test detected)", 
                       result.getName(), currentRetryCount + 1, maxRetryCount + 1);
            
            // Log failure reason for retry analysis
            if (result.getThrowable() != null) {
                LOGGER.warn("🚨 Retry reason: {}", result.getThrowable().getMessage());
            }
            
            LOGGER.info("📊 RETRY STATUS: Test '{}' marked as SKIP and scheduled for retry attempt {}", 
                       result.getName(), currentRetryCount + 1);
            
            return true;
        }
        
        // Clean up after final attempt
        retryCountMap.remove(testKey);
        LOGGER.error("❌ Test FAILED after {} attempts: {}", maxRetryCount + 1, result.getName());
        return false;
    }
    
    /**
     * Generate a unique key for each test method
     */
    private String getTestKey(ITestResult result) {
        return result.getTestClass().getName() + "." + result.getMethod().getMethodName();
    }
    
    /**
     * Get maximum retry count from system property or default.
     * 
     * @return Maximum retry count
     */
    private int getMaxRetryCount() {
        String retryCountProperty = System.getProperty(RETRY_COUNT_PROPERTY);
        if (retryCountProperty != null) {
            try {
                return Integer.parseInt(retryCountProperty);
            } catch (NumberFormatException e) {
                LOGGER.warn("Invalid retry count property value: {}", retryCountProperty);
            }
        }
        return MAX_RETRY_COUNT;
    }
    
    /**
     * Reset retry count for a specific test.
     */
    public static void resetRetryCount(String testKey) {
        retryCountMap.remove(testKey);
    }
    
    /**
     * Clear all retry counts (useful for test cleanup).
     */
    public static void clearAllRetryCounts() {
        retryCountMap.clear();
        LOGGER.debug("Cleared all retry counts");
    }
    
    /**
     * Get current retry statistics for monitoring.
     */
    public static Map<String, Integer> getRetryStatistics() {
        return new ConcurrentHashMap<>(retryCountMap);
    }
} 