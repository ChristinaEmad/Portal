package utils.test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

/**
 * Utility for capturing and saving screenshots.
 */
public class ScreenshotUtils {
    private static final Logger LOGGER = LoggerUtils.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOT_DIR = "test-output/screenshots";
    
    // Prevent instantiation
    private ScreenshotUtils() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Takes a screenshot and saves it to the default directory.
     * 
     * @param driver WebDriver instance
     * @param testName Name of the test
     * @return Path to the saved screenshot file or null if failed
     */
    public static String takeScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            LOGGER.error("Cannot take screenshot - WebDriver is null");
            return null;
        }
        
        if (!(driver instanceof TakesScreenshot)) {
            LOGGER.error("WebDriver doesn't support taking screenshots");
            return null;
        }
        
        try {
            createScreenshotDirectory();
            
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = generateFileName(testName);
            Path destinationPath = Paths.get(SCREENSHOT_DIR, fileName);
            
            Files.copy(screenshot.toPath(), destinationPath);
            LOGGER.info("Screenshot saved to: {}", destinationPath);
            
            return destinationPath.toString();
        } catch (IOException e) {
            LOGGER.error("Failed to save screenshot: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Creates the screenshots directory if it doesn't exist.
     * 
     * @throws IOException if directory creation fails
     */
    private static void createScreenshotDirectory() throws IOException {
        Path screenshotDir = Paths.get(SCREENSHOT_DIR);
        if (!Files.exists(screenshotDir)) {
            Files.createDirectories(screenshotDir);
        }
    }
    
    /**
     * Generates a unique filename for a screenshot.
     * 
     * @param testName Name of the test
     * @return Filename for the screenshot
     */
    private static String generateFileName(String testName) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        return String.format("%s_%s.png", testName, timestamp);
    }
} 