package core.web;

import org.json.JSONObject;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static core.base.CoreTestBase.getProjectBaseUrl;
import static core.base.WebTestBase.getWebDriver;
import static core.base.WebTestBase.getWebWaitUtils;
import static core.web.WebDriverFactory.getDriver;

/**
 * Utility class for browser-specific actions and interactions
 */
public class BrowserActions {
    private static final Logger logger = LoggerUtils.getLogger(BrowserActions.class);
    public String DEFAULT_BASE_URL = getProjectBaseUrl();

    protected BrowserActions() {
    }
    protected JSONObject jsonObject ;

    public void scrollToBottom() {
        executeJavaScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    protected void navigateToUrl( String url) {
        logger.info("Navigating to URL: {}", url);
        getWebDriver().get(url);
        getWebWaitUtils().waitForPageStability();
    }

    protected void navigateTo(String relativePath) {
        String url = DEFAULT_BASE_URL;
        if (!url.endsWith("/") && !relativePath.startsWith("/")) {
            url += "/";
        }
        url += relativePath;
        navigateToUrl(url);
    }

    protected void navigateToHome() {
        navigateToUrl(DEFAULT_BASE_URL);
    }

    /**
     * Refresh the current page and wait for it to load
     */
    public void refreshPage() {
        logger.info("Refreshing page");
        WebDriver driver = getWebDriver();
        driver.navigate().refresh();
        getWebWaitUtils().waitForPageStability();
    }

    /**
     * Go back to previous page and wait for it to load
     */
    public void goBack() {
        logger.info("Navigating back");
        WebDriver driver = getWebDriver();
        driver.navigate().back();
        getWebWaitUtils().waitForPageStability();
    }

    /**
     * Go forward to next page and wait for it to load
     */
    public void goForward() {
        logger.info("Navigating forward");
        WebDriver driver = getWebDriver();
        driver.navigate().forward();
        getWebWaitUtils().waitForPageStability();
    }

    /**
     * Click an element after ensuring it's clickable
     *
     * @param locator Element locator
     */
    public void click(By locator) {
        logger.info("Clicking on element: {}", locator);
        getWebWaitUtils().waitForElementInvisible(By.id("load"));
        scrollToElement(locator);
        WebElement element = getWebWaitUtils().waitForElementClickable(locator);
        try {
            element.click();
            getWebWaitUtils().waitForAjax();
        } catch (Exception e) {
            logger.warn("Element click intercepted, trying JavaScript click: {}", e.getMessage());
            clickUsingJS(element);
        }
        getWebWaitUtils().waitForPageStability();
    }
    /**
     * Double-click on a web element
     *
     * @param element WebElement to double-click
     */
    public static void doubleClick(WebElement element) {
        logger.info("Double-clicking on element: {}", element);
        Actions actions = new Actions(getWebDriver());
        actions.doubleClick(element).perform();
        getWebWaitUtils().waitForAjax();
    }

    /**
     * Sends specified keys to the given web element.
     *
     * @param locator By locator to send keys to.
     * @param keys    The sequence of keys to send.
     */
    public void sendKeys(By locator, CharSequence keys) {
        WebElement element = scrollToElement(locator);
        element.sendKeys(keys);
        getWebWaitUtils().waitForAjax();
    }

    /**
     * Click an element using JavaScript
     *
     * @param element Element to click
     */
    public void clickUsingJS(WebElement element) {
        logger.info("Clicking on element using JavaScript");
        WebDriver driver = getWebDriver();
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true); arguments[0].click();", element);
        getWebWaitUtils().waitForAjax();
    }

    /**
     * Type text into an input field after ensuring it's visible
     *
     * @param locator Element locator
     * @param text    Text to enter
     */
    public void type(By locator, String text, By... parentElement) {
        logger.info("Typing '{}' into element: {}", text, locator);
        getWebWaitUtils().waitForElementInvisible(By.id("load"));
        WebElement element = scrollToElement(locator, parentElement);
        try {
            element.clear();
        } catch (InvalidElementStateException ignored) {
        }
        element.sendKeys(text);
        getWebWaitUtils().waitForPageStability();
    }

    /**
     * Check if element is displayed
     *
     * @param locator Element locator
     * @return true if element is displayed
     */
    public boolean isElementDisplayed(By locator) {
        logger.info("Checking if element is displayed: {}", locator);
        try {
            return getWebWaitUtils().waitForElementVisible(locator) != null;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Click an element
     *
     * @param element Element to click
     */
    public void click(WebElement element) {
        try {
            logger.info("Clicking on element: {}", element);
            getWebWaitUtils().waitForElementClickable(element);
            element.click();
            getWebWaitUtils().waitForAjax();
        } catch (ElementClickInterceptedException e) {
            logger.warn("Element click intercepted, trying JavaScript click: {}", e.getMessage());
            clickUsingJS(element);
        }
    }
    public void press(By locator) {
        try {
            // 1. الانتظار حتى يكون الزر قابلاً للنقر (بيستخدم الـ 15 ثانية اللي في الـ WebWaitUtils)
            WebElement element = getWebWaitUtils().waitForElementClickable(locator);

            // 2. تنفيذ الضغطة
            logger.info("🖱️ Clicking on: {}", locator);
            element.click();

            // 3. إضافة سطر الاستقرار جوه الدالة (هيمنع الضغط مرتين ويهدي الموقع)
            getWebWaitUtils().waitForPageStability();

        } catch (Exception e) {
            logger.error("❌ فشل الضغط على العنصر: {}. السبب: {}", locator, e.getMessage());
            // محاولة أخيرة لو الموقع هنج (Renderer Timeout)
            getWebWaitUtils().waitForPageStability();
            getDriver().findElement(locator).click();
        }
    }

    public void selectFromDropdownAndSync(By locator, String valueOrText) {
        for (int i = 0; i < 3; i++) {
            try {

                WebElement dropdown = getWebWaitUtils().waitForElementClickable(locator);
                Select select = new Select(dropdown);

                try {
                    select.selectByValue(valueOrText);
                } catch (Exception e) {
                    select.selectByVisibleText(valueOrText);
                }
                getWebWaitUtils().waitForAjax();
                getWebWaitUtils().waitForPageStability();
                return;

            } catch (Exception e) {
                logger.warn("⚠️ Fail {} Try again.", (i + 1));
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
            }
        }
    }
    /**
     * Clear text from an input field
     *
     * @param element Element to clear
     */
    public void clear(WebElement element) {
        logger.info("Clearing element: {}", element);
        element.clear();
        // For stubborn fields, use additional clearing methods
        try {
            element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            element.sendKeys(Keys.DELETE);
        } catch (Exception e) {
            logger.debug("Additional clearing method failed: {}", e.getMessage());
        }
    }

    /**
     * Select option by visible text
     *
     * @param element Select element
     * @param text    Text to select
     */
    public void selectByText(WebElement element, String text) {
        logger.info("Selecting option with text '{}' from dropdown", text);
        new Select(element).selectByVisibleText(text);
        getWebWaitUtils().waitForAjax();
    }

    /**
     * Select option by value
     *
     * @param element Select element locator
     * @param value   Value to select
     */
    public void selectByValue(By element, String value) {
        logger.info("Selecting option with value '{}' from dropdown", value);
        WebElement webElement = scrollToElement(element);
        new Select(webElement).selectByValue(value);
        getWebWaitUtils().waitForAjax();
    }

    /**
     * Select option by index
     *
     * @param element Select element
     * @param index   Index to select
     */
    public void selectByIndex(WebElement element, int index) {
        logger.info("Selecting option with index {} from dropdown", index);
        new Select(element).selectByIndex(index);
        getWebWaitUtils().waitForAjax();
    }

    /**
     * Hover over an element
     *
     * @param element Element to hover over
     */
    public void hover(WebElement element) {
        logger.info("Hovering over element: {}", element);
        Actions actions = new Actions(getWebDriver());
        actions.moveToElement(element).perform();
        // Short wait for any hover effects to show
        getWebWaitUtils().waitForAnimationsToComplete();
    }

    /**
     * Get all window handles
     *
     * @return List of window handles
     */
    public List<String> getWindowHandles() {
        logger.info("Getting all window handles");
        WebDriver driver = getWebDriver();
        Set<String> handles = driver.getWindowHandles();
        return new ArrayList<>(handles);
    }

    /**
     * Switch to window by index
     *
     * @param index Window index
     */
    public void switchToWindow(int index) {
        logger.info("Switching to window at index: {}", index);
        List<String> handles = getWindowHandles();
        if (index < handles.size()) {
            WebDriver driver = getWebDriver();
            driver.switchTo().window(handles.get(index));
            getWebWaitUtils().waitForPageStability();
        } else {
            throw new IndexOutOfBoundsException("Window index " + index + " is out of bounds");
        }
    }

    /**
     * Accept alert if present
     */
    public void acceptAlert() {
        logger.info("Accepting alert");
        WebDriver driver = getWebDriver();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
        } catch (TimeoutException e) {
            logger.warn("No alert present to accept");
        }
    }

    /**
     * Dismiss alert if present
     */
    public void dismissAlert() {
        logger.info("Dismissing alert");
        WebDriver driver = getWebDriver();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().dismiss();
        } catch (TimeoutException e) {
            logger.warn("No alert present to dismiss");
        }
    }

    /**
     * Get alert text if present
     *
     * @return Alert text or null if no alert
     */
    public String getAlertText() {
        logger.info("Getting alert text");
        WebDriver driver = getWebDriver();
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.alertIsPresent());
            return driver.switchTo().alert().getText();
        } catch (TimeoutException e) {
            logger.warn("No alert present to get text from");
            return null;
        }
    }

    /**
     * Switch to frame by index
     *
     * @param index Frame index
     */
    public void switchToFrame(int index) {
        logger.info("Switching to frame at index: {}", index);
        WebDriver driver = getWebDriver();
        driver.switchTo().frame(index);
        getWebWaitUtils().waitForPageLoad();
    }

    /**
     * Switch to frame by name or ID
     *
     * @param nameOrId Frame name or ID
     */
    public void switchToFrame(String nameOrId) {
        logger.info("Switching to frame with name or ID: {}", nameOrId);
        WebDriver driver = getWebDriver();
        driver.switchTo().frame(nameOrId);
        getWebWaitUtils().waitForPageLoad();
    }

    /**
     * Switch to frame by WebElement
     *
     * @param frameElement Frame element
     */
    public void switchToFrame(WebElement frameElement) {
        logger.info("Switching to frame element: {}", frameElement);
        WebDriver driver = getWebDriver();
        driver.switchTo().frame(frameElement);
        getWebWaitUtils().waitForPageLoad();
    }

    /**
     * Switch to default content
     */
    public void switchToDefaultContent() {
        logger.info("Switching to default content");
        WebDriver driver = getWebDriver();
        driver.switchTo().defaultContent();
        getWebWaitUtils().waitForPageLoad();
    }

    /**
     * Execute JavaScript
     *
     * @param script JavaScript to execute
     * @param args   Script arguments
     * @return Result of script execution
     */
    public Object executeJavaScript(String script, Object... args) {
        logger.info("Executing JavaScript: {}", script);
        WebDriver driver = getWebDriver();
        return ((JavascriptExecutor) driver).executeScript(script, args);
    }

    /**
     * Scroll to element
     *
     * @param locator Element locator
     * @return WebElement that was scrolled to
     */
    public WebElement scrollToElement(By locator, By... parentElement) {
        logger.info("Scrolling to element: {}", locator);
        if (parentElement.length > 0) {
            WebElement parent = getWebWaitUtils().waitForElementPresent(parentElement[0]);
            executeJavaScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", parent);
            return parent;
        }
        WebElement element = getWebWaitUtils().waitForElementPresent(locator);
        executeJavaScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
        return element;
    }

    /**
     * Take screenshot as byte array
     *
     * @return Screenshot as byte array
     */
    public byte[] takeScreenshot() {
        logger.info("Taking screenshot");
        WebDriver driver = getWebDriver();
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    /**
     * Get text from element
     *
     * @param locator Element locator
     * @return Element text
     */
    public String getText(By locator) {
        logger.info("Getting text from element: {}", locator);
        return getWebWaitUtils().waitForElementVisible(locator).getText();
    }

    /**
     * Wait for the page to be stable (fully loaded with all JS execution completed)
     */
    public void waitForPageToBeStable() {
        getWebWaitUtils().waitForPageStability();
    }

    public void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    /**
     * To accept any date (such as a random date)
     */
    public void setSmartDate(By calendarInput, LocalDate targetDate) {
        WebElement input = scrollToElement(calendarInput);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = targetDate.format(formatter);

        boolean dateSet = false;


        try {
            executeJavaScript("arguments[0].removeAttribute('readonly')", input);
            executeJavaScript("arguments[0].value = arguments[1];", input, formattedDate);
            executeJavaScript("arguments[0].dispatchEvent(new Event('change'));", input);
        } catch (Exception e) {
            logger.debug("JavaScript execution failed for date input: {}", e.getMessage());
        }

        try {
            click(input);
            input.sendKeys(Keys.TAB);
            getWebWaitUtils().waitForAjax();
            String value = Optional.ofNullable(input.getAttribute("value")).orElse("");
            if (!value.isEmpty()) {
                logger.info("✅ Date '{}' set successfully.", formattedDate);
                dateSet = true;
            }
        } catch (Exception e) {
            logger.warn("⚠️ Keyboard confirmation failed for date '{}': {}", formattedDate, e.getMessage());
        }

        if (!dateSet) {
            try {
                click(calendarInput);
                By todaySelector = By.cssSelector(".flatpickr-day.today:not(.flatpickr-disabled)");
                WebElement todayElement = getWebWaitUtils().waitForElementClickable(todaySelector);
                click(todayElement);
                logger.info("📅 Date selected via click from calendar.");
                dateSet = true;
            } catch (Exception e) {
                logger.error("❌ Failed to select date from calendar: {}", e.getMessage());
            }
        }

        if (!dateSet) {
            throw new RuntimeException("❌ Unable to set date for locator: " + calendarInput.toString());
        }
    }

}

