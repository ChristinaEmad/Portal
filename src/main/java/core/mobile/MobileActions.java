package core.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;
import utils.common.SystemUtils;
import utils.email.TempEmailOTPReader;

import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static core.base.MobileTestBase.getMobileDriver;
import static core.base.MobileTestBase.getMobileWaitUtils;

/**
 * Utility class for mobile-specific actions and interactions
 */
public class MobileActions {
    private static final Logger logger = LoggerUtils.getLogger(MobileActions.class);
    private static final Duration DEFAULT_SWIPE_DURATION = Duration.ofMillis(800);
    private static final Duration DEFAULT_DURATION = Duration.ofMillis(800);
    public final String DEFAULT_BASE_URL = ConfigManager.getInstance().getProperty("web.base.url", "");
    private final TempEmailOTPReader emailReader = new TempEmailOTPReader();

    public TempEmailOTPReader EmailHandler() {
        return emailReader;
    }

    /**
     * Checks if an element identified by the given locator is displayed
     */
    public boolean isElementDisplayed(By locator) {
        logger.info("Checking if element is displayed: {}", locator);
        try {
            return getMobileWaitUtils().waitForElementVisible(locator) != null;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Clicks on an element identified by the given locator
     */
    public void click(By locator) {
        logger.info("Tapping on element: {}", locator);
        WebElement element = getMobileWaitUtils().waitForElementClickable(locator);
        element.click();
    }

    public void clickBack() {
        logger.info("Clicking back button");
        getMobileDriver().navigate().back();
    }

    /**
     * Types text into an element identified by the given locator
     */
    public void type(By locator, String text) {
        logger.info("Entering text '{}' into element: {}", text, locator);
        WebElement element = getMobileWaitUtils().waitForElementVisible(locator);
        element.click();
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Types text character by character into an element identified by the given locator
     */
    public void typeCharByChar(By locator, String text) {
        logger.info("Entering text character by character '{}' into element: {}", text, locator);
        WebElement element = getMobileWaitUtils().waitForElementVisible(locator);
        element.click();
        element.clear();

        for (int i = 0; i < text.length(); i++) {
            char currentChar = text.charAt(i);
            element.sendKeys(String.valueOf(currentChar));
            logger.debug("Typed character: '{}'", currentChar);
            SystemUtils.waitSleep(100); // Small delay between each character
        }

        logger.info("Completed typing text character by character: '{}'", text);
    }

    /**
     * Gets the text of an element identified by the given locator
     */
    public String getText(By locator) {
        logger.info("Getting text from element: {}", locator);
        WebElement element = getMobileWaitUtils().waitForElementVisible(locator);
        return element.getText();
    }

    /**
     * Takes a screenshot and returns it as bytes
     */
    public byte[] takeScreenshot() {
        logger.info("Taking screenshot");
        return getMobileDriver().getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
    }

    /**
     * Swipes from one point to another
     */
    public void swipe(int startX, int startY, int endX, int endY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        // Move to the starting point
        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        // Finger comes down into contact with screen
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        // Pause for a short duration
        swipe.addAction(new Pause(finger, DEFAULT_SWIPE_DURATION));
        // Move to the end point
        swipe.addAction(finger.createPointerMove(DEFAULT_SWIPE_DURATION, PointerInput.Origin.viewport(), endX, endY));
        // Finger gets up off the screen
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        getMobileDriver().perform(Collections.singletonList(swipe));
    }

    /**
     * Swipes up (scrolls down)
     */
    public void swipeUp() {
        Dimension size = getMobileDriver().manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.8);
        int endY = (int) (size.height * 0.2);
        swipe(startX, startY, startX, endY);
        logger.info("Swiped up (scrolled down)");
    }

    /**
     * Swipes down (scrolls up)
     */
    public void swipeDown() {
        Dimension size = getMobileDriver().manage().window().getSize();
        int startX = size.width / 2;
        int startY = (int) (size.height * 0.2);
        int endY = (int) (size.height * 0.8);
        swipe(startX, startY, startX, endY);
        logger.info("Swiped down (scrolled up)");
    }

    /**
     * Swipes left
     */
    public void swipeLeft() {
        Dimension size = getMobileDriver().manage().window().getSize();
        int startY = size.height / 2;
        int startX = (int) (size.width * 0.8);
        int endX = (int) (size.width * 0.2);
        swipe(startX, startY, endX, startY);
        logger.info("Swiped left");
    }

    /**
     * Swipes right
     */
    public void swipeRight() {
        Dimension size = getMobileDriver().manage().window().getSize();
        int startY = size.height / 2;
        int startX = (int) (size.width * 0.2);
        int endX = (int) (size.width * 0.8);
        swipe(startX, startY, endX, startY);
        logger.info("Swiped right");
    }

    /**
     * Checks if an Android app is installed
     */
    public boolean isAppInstalled(String packageName) {
        logger.info("Checking if app is installed: {}", packageName);
        if (getMobileDriver() instanceof AndroidDriver) {
            return ((AndroidDriver) getMobileDriver()).isAppInstalled(packageName);
        } else if (getMobileDriver() instanceof IOSDriver) {
            return ((IOSDriver) getMobileDriver()).isAppInstalled(packageName);
        }
        return false;
    }

    /**
     * Launches an app
     */
    public void launchApp(String appId) {
        logger.info("Launching app: {}", appId);
        if (getMobileDriver() instanceof AndroidDriver) {
            ((AndroidDriver) getMobileDriver()).activateApp(appId);
        } else if (getMobileDriver() instanceof IOSDriver) {
            ((IOSDriver) getMobileDriver()).activateApp(appId);
        } else {
            logger.warn("launchApp is only supported on Android and iOS drivers");
        }
    }

    /**
     * Closes an app
     */
    public void closeApp(String appId) {
        logger.info("Closing app: {}", appId);
        if (getMobileDriver() instanceof AndroidDriver) {
            ((AndroidDriver) getMobileDriver()).terminateApp(appId);
        } else if (getMobileDriver() instanceof IOSDriver) {
            ((IOSDriver) getMobileDriver()).terminateApp(appId);
        } else {
            logger.warn("closeApp is only supported on Android and iOS drivers");
        }
    }

    /**
     * Performs iOS-specific tap with coordinates
     */
    public void iosTap(WebElement element, int x, int y) {
        if (getMobileDriver() instanceof IOSDriver) {
            Map<String, Object> params = new HashMap<>();
            params.put("element", ((RemoteWebElement) element).getId());
            params.put("x", x);
            params.put("y", y);
            getMobileDriver().executeScript("mobile: tap", params);
        } else {
            logger.warn("iosTap can only be used with an iOS driver");
        }
    }

    /**
     * Performs Android-specific tap with coordinates
     */
    public void androidTap(int x, int y) {
        if (getMobileDriver() instanceof AndroidDriver) {
            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(finger, 1);
            tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
            tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            tap.addAction(new Pause(finger, DEFAULT_DURATION));
            tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
            getMobileDriver().perform(Collections.singletonList(tap));
        } else {
            logger.warn("androidTap can only be used with an Android driver");
        }
    }

    /**
     * Gets the context handles for the current driver
     */
    public void switchToWebView() {
        logger.info("Switching to WebView context");
        if (getMobileDriver() instanceof AndroidDriver) {
            for (String contextHandle : ((AndroidDriver) getMobileDriver()).getContextHandles()) {
                if (contextHandle.contains("WEBVIEW")) {
                    ((AndroidDriver) getMobileDriver()).context(contextHandle);
                    logger.info("Switched to context: {}", contextHandle);
                    return;
                }
            }
        } else if (getMobileDriver() instanceof IOSDriver) {
            for (String contextHandle : ((IOSDriver) getMobileDriver()).getContextHandles()) {
                if (contextHandle.contains("WEBVIEW")) {
                    ((IOSDriver) getMobileDriver()).context(contextHandle);
                    logger.info("Switched to context: {}", contextHandle);
                    return;
                }
            }
        }
        logger.warn("No WebView context found");
    }

    /**
     * Switches to native context
     */
    public void switchToNativeApp() {
        logger.info("Switching to native context");
        if (getMobileDriver() instanceof AndroidDriver) {
            ((AndroidDriver) getMobileDriver()).context("NATIVE_APP");
        } else if (getMobileDriver() instanceof IOSDriver) {
            ((IOSDriver) getMobileDriver()).context("NATIVE_APP");
        } else {
            logger.warn("switchToNativeApp is only supported on Android and iOS drivers");
        }
    }

    public void enterOTP(String otp) {
        for (char digit : otp.toCharArray()) {
            AndroidKey key = AndroidKey.valueOf("DIGIT_" + digit);
            ((AndroidDriver) getMobileDriver()).pressKey(new KeyEvent(key));
        }
    }

    public void hideKeyboard() {
        if (getMobileDriver() instanceof AndroidDriver) {
            ((AndroidDriver) getMobileDriver()).hideKeyboard();
        }
    }
} 