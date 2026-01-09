package utils.reporting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.common.ConfigManager;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Consolidated ReportPortal Integration
 * Combines configuration, listener, and reporting functionality in one place
 * 
 * Features:
 * - Automatic launch name generation with environment and suite detection
 * - Dynamic properties configuration
 * - Enhanced test reporting with contextual information
 * - Performance metrics and debugging support
 * - Single point of configuration for all ReportPortal needs
 */
public class ReportPortalIntegration implements ITestListener {
    private static final Logger logger = LoggerFactory.getLogger(ReportPortalIntegration.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final String DEFAULT_SUITE_NAME = "AUTO";
    private static boolean isConfigured = false;
    
    // Auto-configure on class loading
    static {
        try {
            configureReportPortal();
            logger.info("🚨 ReportPortal auto-configuration loaded successfully");
        } catch (Exception e) {
            logger.warn("Failed to load ReportPortal configuration: {}", e.getMessage());
        }
    }
    
    // ============ CONFIGURATION METHODS ============
    
    /**
     * Main configuration method - sets up ReportPortal with dynamic values
     */
    public static void configureReportPortal() {
        if (isConfigured) return;
        
        logger.info("🚀 Configuring ReportPortal Integration...");
        
        // Configure ReportPortal from environment variables (GitHub Actions support)
        configureFromEnvironment();
        
        // Generate dynamic values
        String launchName = generateLaunchName();
        String description = generateDescription();
        String attributes = generateAttributes();
        
        // Set system properties (highest priority)
        System.setProperty("rp.launch", launchName);
        System.setProperty("rp.description", description);
        System.setProperty("rp.attributes", attributes);
        
        // Update properties file as backup
        updatePropertiesFile(launchName, description, attributes);
        
        isConfigured = true;
        logger.info("✅ ReportPortal configured successfully");
        logger.info("🚀 Launch Name: {}", launchName);
        logger.info("📝 Description: {}", description);
        logger.info("🏷️  Attributes: {}", attributes);
    }
    
    /**
     * Configure ReportPortal from environment variables (GitHub Actions support)
     */
    private static void configureFromEnvironment() {
        // Configure API key from environment variable
        String apiKey = System.getenv("RP_API_KEY");
        if (apiKey != null && !apiKey.isEmpty()) {
            System.setProperty("rp.api.key", apiKey);
            logger.info("✅ Using ReportPortal API key from environment");
        }
        
        // Configure project from environment variable
        String project = System.getenv("RP_PROJECT");
        if (project != null && !project.isEmpty()) {
            System.setProperty("rp.project", project);
            logger.info("✅ Using ReportPortal project from environment: {}", project);
        }
        
        // Configure endpoint from environment variable
        String endpoint = System.getenv("RP_ENDPOINT");
        if (endpoint != null && !endpoint.isEmpty()) {
            System.setProperty("rp.endpoint", endpoint);
            logger.info("✅ Using ReportPortal endpoint from environment: {}", endpoint);
        }
    }
    
    /**
     * Generates intelligent launch name: {ENV}-{SUITE}-Tests-{TIMESTAMP}
     */
    private static String generateLaunchName() {
        String environment = detectEnvironment().toUpperCase();
        String suiteType = detectSuiteType();
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        
        String launchName = String.format("%s-%s-Tests-%s", environment, suiteType, timestamp);
        
        // Add CI build number if available
        String buildNumber = System.getenv("GITHUB_RUN_NUMBER");
        if (buildNumber != null) {
            launchName += "-CI-" + buildNumber;
        }
        
        logger.info("Auto-generated launch name: {}", launchName);
        return launchName;
    }
    
    /**
     * Generates contextual description
     */
    private static String generateDescription() {
        String environment = detectEnvironment();
        String suiteType = detectSuiteType();
        String systemInfo = getSystemInfo();
        String buildInfo = getBuildInfo();
        
        StringBuilder description = new StringBuilder();
        description.append(String.format("Automated %s execution on %s environment", 
                                        suiteType.toLowerCase(), environment.toUpperCase()));
        
        if (!buildInfo.isEmpty()) {
            description.append(" - ").append(buildInfo);
        }
        
        description.append(String.format(" | Executed on %s", systemInfo));
        
        String result = description.toString();
        logger.info("Auto-generated description: {}", result);
        return result;
    }
    
    /**
     * Generates intelligent attributes for filtering and analysis
     */
    private static String generateAttributes() {
        Map<String, String> attributes = new HashMap<>();
        
        // Core attributes
        attributes.put("automation", "testng");
        attributes.put("framework", "rest-assured");
        attributes.put("language", "java");
        
        // Environment and execution context
        attributes.put("env", detectEnvironment());
        attributes.put("suite", detectSuiteType().toLowerCase());
        attributes.put("os", System.getProperty("os.name").toLowerCase().replace(" ", "-"));
        attributes.put("java", "java-" + System.getProperty("java.version"));
        
        // CI/CD context
        String ciInfo = getCIInfo();
        if (!ciInfo.isEmpty()) {
            attributes.put("ci", ciInfo);
        }
        
        // Build information
        String buildNumber = System.getenv("GITHUB_RUN_NUMBER");
        if (buildNumber != null) {
            attributes.put("build", buildNumber);
        }
        
        String branch = System.getenv("GITHUB_REF_NAME");
        if (branch != null) {
            attributes.put("branch", branch);
        }
        
        String result = attributes.entrySet().stream()
                .map(entry -> entry.getKey() + ":" + entry.getValue())
                .reduce((a, b) -> a + ";" + b)
                .orElse("");
        
        logger.info("Auto-generated attributes: {}", result);
        return result;
    }
    
    // ============ DETECTION METHODS ============
    
    private static String detectEnvironment() {
        try {
            return ConfigManager.getEnvironment().toString();
        } catch (Exception e) {
            return System.getProperty("env", "stag");
        }
    }
    
    private static String detectSuiteType() {
        // Check suiteXmlFile system property first
        String suiteXmlFile = System.getProperty("suiteXmlFile");
        if (suiteXmlFile != null && !suiteXmlFile.isEmpty()) {
            return formatSuiteName(suiteXmlFile.replace(".xml", "").replace("Test", "").replace("test", ""));
        }
        
        // Check other sources
        String testSuite = System.getProperty("test.suite");
        if (testSuite != null && !testSuite.isEmpty()) {
            return formatSuiteName(testSuite);
        }
        
        return DEFAULT_SUITE_NAME;
    }
    
    private static String formatSuiteName(String suiteName) {
        if (suiteName == null || suiteName.isEmpty()) {
            return DEFAULT_SUITE_NAME;
        }
        
        String formatted = suiteName.toLowerCase()
                .replace("test", "")
                .replace("tests", "")
                .replace("-", "")
                .replace("_", "");
        
        if (!formatted.isEmpty()) {
            formatted = formatted.substring(0, 1).toUpperCase() + 
                       (formatted.length() > 1 ? formatted.substring(1) : "");
        }
        
        return formatted.isEmpty() ? DEFAULT_SUITE_NAME : formatted;
    }
    
    private static String getSystemInfo() {
        String os = System.getProperty("os.name");
        String javaVersion = System.getProperty("java.version");
        return String.format("%s (Java %s)", os, javaVersion);
    }
    
    private static String getBuildInfo() {
        String githubRunNumber = System.getenv("GITHUB_RUN_NUMBER");
        if (githubRunNumber != null) {
            return "Build #" + githubRunNumber;
        }
        return "";
    }
    
    private static String getCIInfo() {
        if (System.getenv("GITHUB_ACTIONS") != null) {
            return "github-actions";
        }
        if (System.getenv("CI") != null) {
            return "ci";
        }
        return "";
    }
    
    /**
     * Updates the reportportal.properties file with dynamic values
     */
    private static void updatePropertiesFile(String launchName, String description, String attributes) {
        try {
            String propertiesPath = "src/main/resources/reportportal.properties";
            File propertiesFile = new File(propertiesPath);
            
            if (!propertiesFile.exists()) {
                logger.warn("Properties file not found: {}", propertiesPath);
                return;
            }
            
            String content = new String(Files.readAllBytes(Paths.get(propertiesPath)));
            
            // Replace dynamic placeholders
            content = content.replace("DYNAMIC_LAUNCH_NAME", launchName);
            content = content.replace("DYNAMIC_DESCRIPTION", description);
            content = content.replace("DYNAMIC_ATTRIBUTES", attributes);
            
            Files.write(Paths.get(propertiesPath), content.getBytes());
            
            logger.info("📝 Properties file updated successfully");
            
        } catch (Exception e) {
            logger.warn("Failed to update properties file: {}", e.getMessage());
        }
    }
    
    // ============ TESTNG LISTENER METHODS ============
    
    @Override
    public void onStart(ITestContext context) {
        // Ensure configuration is done
        configureReportPortal();
        
        logger.info("🚀 Starting Test Suite: {}", context.getName());
        logger.info("🎯 Total Tests: {}", context.getAllTestMethods().length);
        logger.info("🌍 Environment: {}", detectEnvironment().toUpperCase());
        logger.info("🖥️  Platform: {}", System.getProperty("os.name"));
        logger.info("☕ Java Version: {}", System.getProperty("java.version"));
        logger.info("✅ ReportPortal Integration Active");
    }
    
    @Override
    public void onTestStart(ITestResult result) {
        logger.info("Starting test: {}", result.getName());
        
        // Log test metadata
        String[] groups = result.getMethod().getGroups();
        if (groups.length > 0) {
            logger.info("🏷️  Groups: {}", String.join(", ", groups));
        }
    }
    
    @Override
    public void onTestSuccess(ITestResult result) {
        long executionTime = result.getEndMillis() - result.getStartMillis();
        
        logger.info("📊 Performance Metrics:");
        logger.info("   ⏱️  Execution Time: {}ms", executionTime);
        
        if (executionTime < 1000) {
            logger.info("   🟢 Performance: FAST");
        } else if (executionTime < 5000) {
            logger.info("   🟡 Performance: MODERATE");
        } else {
            logger.info("   🔴 Performance: SLOW - Consider optimization");
        }
        
        logger.info("   ✅ Test Status: COMPLETED SUCCESSFULLY");
        logger.info("Test passed: {} ({}ms)", result.getName(), executionTime);
    }
    
    @Override
    public void onTestFailure(ITestResult result) {
        logger.error("Test failed: {}", result.getName());
        if (result.getThrowable() != null) {
            logger.error("Failure reason: {}", result.getThrowable().getMessage());
        }
    }
    
    @Override
    public void onTestSkipped(ITestResult result) {
        logger.warn("Test skipped: {}", result.getName());
    }
    
    @Override
    public void onFinish(ITestContext context) {
        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();
        int total = passed + failed + skipped;
        
        logger.info("📊 Test Execution Summary:");
        logger.info("   📋 Suite: {}", context.getName());
        logger.info("   🎯 Total Tests: {}", total);
        logger.info("   ✅ Passed: {} ({}%)", passed, total > 0 ? (passed * 100 / total) : 0);
        logger.info("   ❌ Failed: {} ({}%)", failed, total > 0 ? (failed * 100 / total) : 0);
        logger.info("   ⏭️  Skipped: {} ({}%)", skipped, total > 0 ? (skipped * 100 / total) : 0);
        
        if (failed == 0) {
            logger.info("   🎉 Assessment: ALL TESTS PASSED - Excellent!");
        } else if (failed == 1) {
            logger.info("   ⚠️ Assessment: One test failed - Check logs");
        } else {
            logger.info("   🔴 Assessment: Multiple failures - Requires investigation");
        }
        
        logger.info("   🌍 Environment: {}", detectEnvironment().toUpperCase());
        logger.info("   🖥️  Platform: {}", System.getProperty("os.name"));
        logger.info("   🔗 ReportPortal: Detailed results available in dashboard");
        
        logger.info("Test execution finished: Total={}, Passed={}, Failed={}, Skipped={}",
                total, passed, failed, skipped);
        
        logger.info("🏁 Test Execution Complete - Results available in ReportPortal");
        logger.info("📊 Enhanced test results available in ReportPortal dashboard");
    }
    
    // ============ UTILITY METHODS ============
    
    /**
     * Force reconfiguration (useful for dynamic changes)
     */
    public static void forceReconfigure() {
        isConfigured = false;
        configureReportPortal();
    }
    
    /**
     * Get current launch name
     */
    public static String getCurrentLaunchName() {
        return System.getProperty("rp.launch", generateLaunchName());
    }
} 