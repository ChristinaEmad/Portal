package core.web;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static core.base.WebTestBase.getWebDriver;
import static utils.wait.WaitFactory.getFluentWait;
import static utils.wait.WaitFactory.getWait;

/**
 * Web-specific implementation of WaitUtils for web applications.
 */
public class WebWaitUtils {
    private static final Logger LOGGER = LoggerUtils.getLogger(WebWaitUtils.class);
    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(40);
    private static final Duration DEFAULT_POLLING_INTERVAL = Duration.ofMillis(250); // Reduced from 500ms

    public WebDriverWait getWebWait() {
        return getWait(getWebDriver(), DEFAULT_TIMEOUT);
    }

    public Wait<WebDriver> getWebFluentWait() {
        return getFluentWait(getWebDriver(), DEFAULT_TIMEOUT, DEFAULT_POLLING_INTERVAL);
    }

    /**
     * Wait for element to be visible with custom timeout
     */
    public WebElement waitForElementVisible(By locator, By... parentElement) {
        LOGGER.debug("Waiting for element to be visible: {}", locator);
        if (parentElement.length == 0 || parentElement[0] == null) {
            return getWebWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
        } else {
            WebElement parent = getWebWait().until(ExpectedConditions.visibilityOfElementLocated(parentElement[0]));
            return parent.findElement(locator);
        }
    }

    /**
     * Wait for element to be clickable with custom timeout
     */
    public WebElement waitForElementClickable(By locator) {
        LOGGER.debug("Waiting for element to be clickable: {}", locator);
        return getWebWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Wait for element to be clickable with custom timeout
     */
    public WebElement waitForElementClickable(WebElement locator) {
        LOGGER.debug("Waiting for element to be clickable: {}", locator);
        return getWebWait().until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Wait for element to be present with custom timeout
     */
    public WebElement waitForElementPresent(By locator) {
        LOGGER.debug("Waiting for element to be present: {}", locator);
        return getWebWait().until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Wait for element to be invisible with custom timeout
     */
    public boolean waitForElementInvisible(By locator) {
        LOGGER.debug("Waiting for element to be invisible: {}", locator);
        return getWebWait().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Wait for page to be completely loaded (DOM, CSS, JS)
     */
    public void waitForPageLoad() {
        LOGGER.debug("Waiting for page to load completely");

        // Step 1: Wait for document ready state
        getWebWait().until(driver -> ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete"));

        // Step 2: Wait for no active AJAX requests (if jQuery is present)
        try {
            getWebWait().until(driver -> (Boolean) ((JavascriptExecutor) driver).executeScript("return (typeof jQuery !== 'undefined') ? jQuery.active === 0 : true"));
        } catch (TimeoutException | JavascriptException e) {
            LOGGER.debug("jQuery is not available or another JavaScript error occurred: {}", e.getMessage());
        }

        // Step 3: Wait for animation completion (angular, if present)
        try {
            getWebWait().until(driver -> (Boolean) ((JavascriptExecutor) driver).executeScript("return (typeof angular !== 'undefined') ? " + "angular.element(document).injector().get('$http').pendingRequests.length === 0 : true"));
        } catch (TimeoutException | JavascriptException e) {
            LOGGER.debug("Angular is not available or another JavaScript error occurred: {}", e.getMessage());
        }
    }

    /**
     * Wait for AJAX calls to complete
     */
    public boolean waitForAjax() {
        LOGGER.debug("Waiting for AJAX calls to complete");
        try {
            return getWebWait().until((ExpectedCondition<Boolean>) driver -> {
                JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
                // Check jQuery.active if jQuery is present
                try {
                    return (Boolean) jsExecutor.executeScript("return (typeof jQuery !== 'undefined') ? jQuery.active === 0 : true");
                } catch (JavascriptException e) {
                    LOGGER.debug("Error executing jQuery check: {}", e.getMessage());
                    return true;
                }
            });
        } catch (Exception e) {
            LOGGER.warn("Error waiting for AJAX: {}", e.getMessage());
            return true;
        }
    }

    /**
     * Wait for all JavaScript animations to complete
     */
    public void waitForAnimationsToComplete() {
        LOGGER.debug("Waiting for animations to complete");
        try {
            // Use a much shorter wait for animations with more frequent polling
            new WebDriverWait(getWebDriver(), Duration.ofSeconds(2), Duration.ofMillis(100)).until(driver -> {
                JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
                // Simplified animation check that's more permissive
                try {
                    boolean jQueryAnimationsDone = (Boolean) jsExecutor.executeScript("return (!window.jQuery || jQuery(':animated').length === 0);");
                    return jQueryAnimationsDone;
                } catch (Exception e) {
                    // If we can't execute the animation check, assume animations are done
                    LOGGER.debug("Error checking animations, assuming complete: {}", e.getMessage());
                    return true;
                }
            });
        } catch (TimeoutException e) {
            // Log at debug level instead of warn to reduce noise
            LOGGER.debug("Timed out waiting for animations, continuing anyway: {}", e.getMessage());
        }
    }

    /**
     * Wait for network requests to complete
     */
    public void waitForNetworkIdle() {
        LOGGER.debug("Waiting for network to be idle");
        try {
            getWebWait().until(driver -> {
                JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
                return (Boolean) jsExecutor.executeScript("return window.performance && window.performance.getEntriesByType && " + "window.performance.getEntriesByType('resource').filter(r => !r.responseEnd).length === 0;");
            });
        } catch (TimeoutException | JavascriptException e) {
            LOGGER.warn("Error waiting for network idle: {}", e.getMessage());
        }
    }

    /**
     * Comprehensive wait for page stability - combines all waits
     */
    public void waitForPageStability() {
        waitForPageLoad();
        waitForAjax();
        // Only wait for animations if they're likely to be present (use a quick check)
        try {
            JavascriptExecutor jsExecutor = (JavascriptExecutor) getWebDriver();
            Boolean hasAnimations = (Boolean) jsExecutor.executeScript("return (!!window.jQuery && !!jQuery(':animated').length) || " + "(!!document.querySelector(':animated, .animated, [class*=\"animate\"]'));");
            if (Boolean.TRUE.equals(hasAnimations)) {
                waitForAnimationsToComplete();
            }
        } catch (Exception e) {
            LOGGER.debug("Error checking for animations, skipping animation wait: {}", e.getMessage());
        }

        // Small additional wait to ensure stability - reduced to 50ms
        try {
            TimeUnit.MILLISECONDS.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Wait for and verify we are on the expected page by checking title and element
     *
     * @param expectedTitle   Expected page title (partial match)
     * @param expectedElement Expected element that should be present on the page (can be null)
     * @return true if page verification passes within timeout
     */
    public boolean waitForPage(String expectedTitle, By expectedElement) {
        LOGGER.debug("Waiting for page: {} with element: {}", expectedTitle, expectedElement);

        try {
            // Wait for element to be present (if provided)
            if (expectedElement != null) {
                waitForElementPresent(expectedElement);
            }

            // Check page title
            String currentTitle = getWebDriver().getTitle();
            boolean titleMatches = currentTitle.toLowerCase().contains(expectedTitle.toLowerCase());

            if (titleMatches) {
                LOGGER.debug("Page verification successful: {}", currentTitle);
                return true;
            } else {
                LOGGER.warn("Page title mismatch. Expected: '{}', Current: '{}'", expectedTitle, currentTitle);
                return false;
            }

        } catch (Exception e) {
            LOGGER.error("Error during page verification: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Wait for and verify we are on the expected page by checking element only
     *
     * @param expectedElement Expected element that should be present on the page
     * @return true if element is present within timeout
     */
    public boolean waitForPage(By expectedElement) {
        LOGGER.debug("Waiting for page with element: {}", expectedElement);

        try {
            waitForElementPresent(expectedElement);
            LOGGER.debug("Page element found successfully");
            return true;
        } catch (Exception e) {
            LOGGER.error("Error waiting for page element: {}", e.getMessage());
            return false;
        }
    }
} 