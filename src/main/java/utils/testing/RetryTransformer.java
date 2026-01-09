package utils.testing;

import org.slf4j.Logger;
import org.testng.IAnnotationTransformer;
import org.testng.annotations.ITestAnnotation;
import utils.common.LoggerUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Automatically applies retry analyzer to all test methods.
 * This transformer ensures that flaky tests are retried automatically
 * without needing to manually add retryAnalyzer to each @Test annotation.
 */
public class RetryTransformer implements IAnnotationTransformer {
    private static final Logger LOGGER = LoggerUtils.getLogger(RetryTransformer.class);
    private static final String RETRY_ENABLED_PROPERTY = "test.retry.enabled";
    private static final boolean DEFAULT_RETRY_ENABLED = true;
    
    static {
        LOGGER.info("🔄 RetryTransformer initialized - Auto-retry enabled for all tests");
    }
    
    @Override
    public void transform(ITestAnnotation annotation, Class testClass,
                         Constructor testConstructor, Method testMethod) {
        
        // Handle null values safely  
        String className = testClass != null ? testClass.getSimpleName() : "UnknownClass";
        String methodName = testMethod != null ? testMethod.getName() : "UnknownMethod";
        
        // Skip constructors
        if (testMethod == null) {
            return;
        }
        
        // Check if retry is enabled (can be disabled via system property)
        if (!isRetryEnabled()) {
            LOGGER.debug("🚫 Retry disabled via system property for: {}.{}", className, methodName);
            return;
        }
        
        // Check existing retry analyzer
        Class<?> existingRetryAnalyzer = annotation.getRetryAnalyzerClass();
        String existingAnalyzerName = existingRetryAnalyzer != null ? existingRetryAnalyzer.getSimpleName() : "null";
        
        // Apply retry analyzer if none exists OR if it's the disabled one
        boolean shouldApplyRetry = (existingRetryAnalyzer == null) || 
                                  (existingAnalyzerName.contains("Disabled")) ||
                                  (existingAnalyzerName.contains("Default"));
        
        if (shouldApplyRetry) {
            annotation.setRetryAnalyzer(RetryUtils.class);
            LOGGER.debug("✅ Applied auto-retry to: {}.{}", className, methodName);
        } else {
            LOGGER.debug("⏭️ Skipping {}.{} - has custom analyzer: {}", className, methodName, existingAnalyzerName);
        }
    }
    
    /**
     * Check if retry is enabled via system property
     * 
     * @return true if retry is enabled, false otherwise
     */
    private boolean isRetryEnabled() {
        String retryEnabledProperty = System.getProperty(RETRY_ENABLED_PROPERTY);
        if (retryEnabledProperty != null) {
            return Boolean.parseBoolean(retryEnabledProperty);
        }
        return DEFAULT_RETRY_ENABLED;
    }
}
