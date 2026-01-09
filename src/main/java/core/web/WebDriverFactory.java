package core.web;

import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Factory class for creating and managing WebDriver instances
 */
public class WebDriverFactory {
    private static final Logger logger = LoggerUtils.getLogger(WebDriverFactory.class);
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private WebDriverFactory() {
        // Utility class, no instantiation
    }

    /**
     * Get the WebDriver instance for the current thread
     *
     * @return WebDriver instance
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            String browser = ConfigManager.getInstance().getProperty("browser.type", "chrome");
            driver = createDriver(browser);
            driverThreadLocal.set(driver);
        }
        return driver;
    }


    /**
     * Create a new WebDriver instance
     *
     * @param browserType Browser type (chrome, firefox, edge, safari)
     * @return WebDriver instance
     */
    public static WebDriver createDriver(String browserType) {
        logger.info("Creating WebDriver for browser: {}", browserType);
        WebDriver driver;

        switch (browserType.toLowerCase()) {
            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                configureFirefoxOptions(firefoxOptions);
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "safari":
                SafariOptions safariOptions = new SafariOptions();
                driver = new SafariDriver(safariOptions);
                break;
                
            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                configureEdgeOptions(edgeOptions);
                driver = new EdgeDriver(edgeOptions);
                break;

            case "chrome-headless":
                ChromeOptions headlessChromeOptions = new ChromeOptions();
                configureChromeOptions(headlessChromeOptions);
                headlessChromeOptions.addArguments("--headless=new");
                driver = new ChromeDriver(headlessChromeOptions);
                break;

            case "chrome":
            default:
                ChromeOptions chromeOptions = new ChromeOptions();
                configureChromeOptions(chromeOptions);
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        configureDriver(driver);
        return driver;
    }

    private static void configureChromeOptions(ChromeOptions options) {
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-infobars");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--remote-allow-origins=*");
        
        // Performance optimizations
        options.addArguments("--disable-animations");
        options.addArguments("--disable-smooth-scrolling");
        options.addArguments("--disable-translate");
        
        // Essential for faster page loads
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
        
        // Configure download directory if needed
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.prompt_for_download", false);
        prefs.put("profile.default_content_setting_values.notifications", 2);
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        
        // Disable images for faster loading (comment out if test needs to verify images)
        // prefs.put("profile.default_content_settings.images", 2);
        
        options.setExperimentalOption("prefs", prefs);
        
        // Exclude logging for performance
        options.setExperimentalOption("excludeSwitches", Collections.singletonList("enable-logging"));
    }

    private static void configureFirefoxOptions(FirefoxOptions options) {
        // Configure Firefox preferences
        options.addPreference("browser.download.folderList", 2);
        options.addPreference("browser.download.manager.showWhenStarting", false);
        options.addPreference("browser.download.forbid_open_with", true);
        options.addPreference("browser.helperApps.neverAsk.saveToDisk", 
                "application/pdf,application/x-pdf,application/octet-stream");
    }
    
    private static void configureEdgeOptions(EdgeOptions options) {
        // Configure Edge options
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-notifications");
    }

    private static void configureDriver(WebDriver driver) {
        // Configure common timeouts and window size
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2)); // Reduced from 5
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(50)); // Reduced from 30
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(15)); // Reduced from 30
        driver.manage().window().maximize();
    }

    /**
     * Quit the WebDriver instance for the current thread
     */
    public static void quitWebDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            logger.info("Quitting WebDriver");
            try {
                driver.quit();
            } catch (Exception e) {
                logger.error("Error while quitting WebDriver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
    }
} 