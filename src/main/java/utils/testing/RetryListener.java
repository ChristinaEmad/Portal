package utils.testing;

import org.slf4j.Logger;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.common.LoggerUtils;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Listener to track and report retry statistics.
 * Provides insights into test stability and flaky test patterns.
 */
public class RetryListener implements ITestListener {
    private static final Logger LOGGER = LoggerUtils.getLogger(RetryListener.class);
    
    private static final AtomicInteger totalTests = new AtomicInteger(0);
    private static final AtomicInteger retriedTests = new AtomicInteger(0);
    private static final AtomicInteger finallyPassedAfterRetry = new AtomicInteger(0);
    private static final AtomicInteger finallyFailedAfterRetry = new AtomicInteger(0);
    
    @Override
    public void onTestStart(ITestResult result) {
        totalTests.incrementAndGet();
    }
    
    @Override
    public void onTestSuccess(ITestResult result) {
        // Check if this test was retried and finally passed
        String testKey = getTestKey(result);
        if (RetryUtils.getRetryStatistics().containsKey(testKey)) {
            finallyPassedAfterRetry.incrementAndGet();
            int retryCount = RetryUtils.getRetryStatistics().get(testKey);
            LOGGER.info("✅ Test PASSED after {} retries: {}", retryCount, result.getName());
        }
    }
    
    @Override
    public void onTestFailure(ITestResult result) {
        String testKey = getTestKey(result);
        
        // Check if this is a retry attempt
        if (RetryUtils.getRetryStatistics().containsKey(testKey)) {
            retriedTests.incrementAndGet();
            
            // Check if this is the final failure after all retries
            if (!result.getMethod().getRetryAnalyzer(result).retry(result)) {
                finallyFailedAfterRetry.incrementAndGet();
                int retryCount = RetryUtils.getRetryStatistics().get(testKey);
                LOGGER.error("❌ Test FAILED permanently after {} retries: {}", retryCount, result.getName());
            }
        }
    }
    
    @Override
    public void onTestSkipped(ITestResult result) {
        String testKey = getTestKey(result);
        
        // Check if this skip is due to a retry (failed test being retried)
        if (RetryUtils.getRetryStatistics().containsKey(testKey)) {
            LOGGER.info("⏭️ Test SKIPPED (retry): {} - Failed test scheduled for retry", result.getName());
        } else {
            // Genuine skip (dependency, condition, etc.)
            LOGGER.info("⏭️ Test SKIPPED (genuine): {} - Skipped due to dependency/condition", result.getName());
        }
    }
    
    /**
     * Generate test summary with retry statistics
     */
    public static void logRetryStatistics() {
        int total = totalTests.get();
        int retried = retriedTests.get();
        int passedAfterRetry = finallyPassedAfterRetry.get();
        int failedAfterRetry = finallyFailedAfterRetry.get();
        
        if (total == 0) {
            LOGGER.info("📊 No test retry statistics available");
            return;
        }
        
        LOGGER.info("📊 Test Retry Statistics Summary:");
        LOGGER.info("   Total Tests: {}", total);
        LOGGER.info("   Tests Retried: {} ({:.1f}%)", retried, (retried * 100.0 / total));
        LOGGER.info("   Passed After Retry: {} ({:.1f}%)", passedAfterRetry, (passedAfterRetry * 100.0 / total));
        LOGGER.info("   Failed After Retry: {} ({:.1f}%)", failedAfterRetry, (failedAfterRetry * 100.0 / total));
        LOGGER.info("");
        LOGGER.info("📋 SKIP INTERPRETATION GUIDE:");
        LOGGER.info("   • SKIP (retry) = Failed test that was retried");
        LOGGER.info("   • SKIP (genuine) = Test skipped due to dependency/condition");
        LOGGER.info("   • Actual test count = SUCCESS + FAILURE + SKIP (genuine)");
        
        // Calculate test stability percentage
        int stableTests = total - retried;
        double stabilityPercentage = (stableTests * 100.0 / total);
        LOGGER.info("   Test Stability: {:.1f}% ({} stable tests)", stabilityPercentage, stableTests);
        
        // Recommendations based on retry statistics
        if (retried > (total * 0.1)) { // More than 10% retried
            LOGGER.warn("⚠️  High retry rate detected! Consider investigating flaky tests");
        } else if (retried > 0) {
            LOGGER.info("✅ Retry mechanism working - flaky tests handled gracefully");
        } else {
            LOGGER.info("🎯 Perfect! No test retries needed - all tests stable");
        }
    }
    
    /**
     * Reset all statistics (useful for new test runs)
     */
    public static void resetStatistics() {
        totalTests.set(0);
        retriedTests.set(0);
        finallyPassedAfterRetry.set(0);
        finallyFailedAfterRetry.set(0);
        RetryUtils.clearAllRetryCounts();
        LOGGER.debug("Reset all retry statistics");
    }
    
    private String getTestKey(ITestResult result) {
        return result.getTestClass().getName() + "." + result.getMethod().getMethodName();
    }
}
