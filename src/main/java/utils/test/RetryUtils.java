package utils.test;

import org.slf4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import utils.common.LoggerUtils;

/**
 * Utility for retrying failed tests.
 */
public class RetryUtils implements IRetryAnalyzer {
    private static final Logger LOGGER = LoggerUtils.getLogger(RetryUtils.class);
    private static final int MAX_RETRY_COUNT = 3;
    private static final String RETRY_COUNT_PROPERTY = "test.retry.count";
    
    private int retryCount = 0;
    
    @Override
    public boolean retry(ITestResult result) {
        int maxRetryCount = getMaxRetryCount();
        if (retryCount < maxRetryCount) {
            retryCount++;
            LOGGER.info("Retrying test: {} - retry {} of {}", 
                      result.getName(), retryCount, maxRetryCount);
            return true;
        }
        return false;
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
     * Reset retry count to 0.
     */
    public void resetRetryCount() {
        retryCount = 0;
    }
} 