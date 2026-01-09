package core.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.time.Duration;
import java.util.Objects;

import static core.base.MobileTestBase.getMobileDriver;
import static utils.common.SystemUtils.waitSleep;
import static utils.wait.WaitFactory.getWait;

/**
 * Mobile-specific implementation of WaitUtils for mobile/Flutter applications.
 */
public class MobileWaitUtils {
    private static final Logger LOGGER = LoggerUtils.getLogger(MobileWaitUtils.class);
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    public WebDriverWait getMobileWait() {
        return getWait(getMobileDriver(), DEFAULT_TIMEOUT);
    }

    public WebElement waitForElementVisible(By locator) {
        LOGGER.debug("Waiting for element to be visible on mobile: {}", locator);
        return getMobileWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForElementClickable(By locator) {
        LOGGER.debug("Waiting for element to be clickable on mobile: {}", locator);
        return getMobileWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForElementPresent(By locator) {
        LOGGER.debug("Waiting for element to be present on mobile: {}", locator);
        return getMobileWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public boolean waitForElementInvisible(By locator) {
        LOGGER.debug("Waiting for element to be invisible on mobile: {}", locator);
        return getMobileWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits for mobile app to be ready by checking activity/view state.
     * Works for both Android and iOS applications.
     *
     * @return true if the mobile app is ready
     */
    public boolean waitForPageLoad() {
        LOGGER.debug("Waiting for mobile app to be ready");
        try {
            // Check if current activity/view is stable for Android
            if (getMobileDriver() instanceof AndroidDriver) {
                String currentActivity = ((AndroidDriver) getMobileDriver()).getCurrentPackage();
                if (currentActivity != null && !currentActivity.isEmpty()) {
                    waitSleep(1000); // Brief wait for UI to settle
                    return true;
                }
            }
            // For iOS, check if we can get any app state
            else if (getMobileDriver() instanceof IOSDriver) {
                // iOS doesn't have getCurrentPackage, so we check if driver is responsive
                getMobileDriver().getPageSource(); // This will throw if app isn't ready
                waitSleep(1000); // Brief wait for UI to settle
                return true;
            }
        } catch (Exception e) {
            LOGGER.debug("Activity check failed, using fallback wait: {}", e.getMessage());
        }
        
        // Fallback to simple wait
        waitSleep(2000);
        return true;
    }

    /**
     * Waits for Flutter first frame to be rendered.
     * This is useful when launching a Flutter app.
     *
     * @return true if the first frame is rendered
     */
    public boolean waitForFlutterFirstFrame() {
        LOGGER.debug("Waiting for Flutter first frame");
        try {
            return getMobileWait().until(d -> {
                try {
                    Object result = getMobileDriver().executeScript("flutter.firstFrameRendered");
                    return result instanceof Boolean && (Boolean) result;
                } catch (Exception e) {
                    LOGGER.warn("Failed to check Flutter first frame: {}", e.getMessage());
                    return false;
                }
            });
        } catch (Exception e) {
            LOGGER.warn("Flutter first frame check not available: {}", e.getMessage());
            return true; // Assume frame rendered if the check is not available
        }
    }

    public boolean waitForAjax() {
        // For Flutter apps, AJAX calls are handled differently
        // This is more relevant for WebView content
        LOGGER.debug("Checking AJAX calls for mobile (if applicable)");
        try {
            return getMobileWait()
                    .until((ExpectedCondition<Boolean>) driver1 ->
                            (Boolean) ((JavascriptExecutor) Objects.requireNonNull(driver1))
                                    .executeScript("return jQuery.active == 0"));
        } catch (Exception e) {
            LOGGER.debug("jQuery not available or not in WebView context: {}", e.getMessage());
            return true; // Assume no pending AJAX calls
        }
    }

} 