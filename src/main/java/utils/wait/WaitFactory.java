package utils.wait;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.time.Duration;

import static utils.common.SystemUtils.waitSleep;

/**
 * Factory class to get the appropriate wait utility based on driver type.
 */
public class WaitFactory {

    private static final ThreadLocal<WebDriverWait> webWaitThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<WebDriverWait> mobileWaitThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<Wait<WebDriver>> fluentWaitThreadLocal = new ThreadLocal<>();
    private static final Logger LOGGER = LoggerUtils.getLogger(WaitFactory.class);

    private WaitFactory() {
        // Private constructor to prevent instantiation
    }


    public static WebDriverWait getWait(WebDriver driver, Duration timeout) {
        waitSleep(300);
        WebDriverWait wait = webWaitThreadLocal.get();
        if (wait == null) {
            wait = new WebDriverWait(driver, timeout);
            webWaitThreadLocal.set(wait);
        }
        return wait;
    }

    public static Wait<WebDriver> getFluentWait(WebDriver driver, Duration timeout, Duration pollingInterval) {
        Wait<WebDriver> wait = fluentWaitThreadLocal.get();
        if (wait == null) {
            wait = new FluentWait<>(driver)
                    .withTimeout(timeout)
                    .pollingEvery(pollingInterval)
                    .ignoring(NoSuchElementException.class)
                    .ignoring(StaleElementReferenceException.class);
            fluentWaitThreadLocal.set(wait);
        }
        return wait;
    }

    public static WebDriverWait getWait(AppiumDriver driver, Duration timeout) {
        WebDriverWait wait = mobileWaitThreadLocal.get();
        if (wait == null) {
            wait = new WebDriverWait(driver, timeout);
            mobileWaitThreadLocal.set(wait);
        }
        return wait;
    }

    public static void quitWebWait() {
        webWaitThreadLocal.remove();
        fluentWaitThreadLocal.remove();
        LOGGER.info("Quitting WebDriver wait resources");
    }

    public static void quitMobileWait() {
        mobileWaitThreadLocal.remove();
        LOGGER.info("Quitting Mobile wait resources");
    }

} 