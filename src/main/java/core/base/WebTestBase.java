package core.base;

import pages.alts.web.LoginPage;
import core.web.WebDriverFactory;
import core.web.WebWaitUtils;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;
import pages.alts.web.portal.CreditLimitRequestPage;
import utils.wait.WaitFactory;

/**
 * Base class for web UI tests with streamlined driver lifecycle management
 */
public class WebTestBase extends CoreTestBase {
    private static final ThreadLocal<WebWaitUtils> webWaitUtilsThreadLocal = ThreadLocal.withInitial(WebWaitUtils::new);
    private static final ThreadLocal<LoginPage> loginPageThreadLocal = ThreadLocal.withInitial(LoginPage::new);
    private static final ThreadLocal<CreditLimitRequestPage> CreditLimitRequestPageThreadLocal = ThreadLocal.withInitial(CreditLimitRequestPage::new);


    public static WebDriver getWebDriver() {
        return WebDriverFactory.getDriver();
    }

    public static WebWaitUtils getWebWaitUtils() {
        return webWaitUtilsThreadLocal.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setupDriverAndLogin() {
        logger.info("Initializing WebDriver and logging in for test method");
        initializeDriver();
        setSoftAssert(new SoftAssert());
        if (getCurrentProject() == null) {
            setProject(utils.common.ProjectManager.ProjectType.MARKETPLACE);
        }
    }
    public LoginPage loginPage(){return loginPageThreadLocal.get();
    }
    public CreditLimitRequestPage CreditLimitRequestPage(){return CreditLimitRequestPageThreadLocal.get();
    }


    @AfterMethod(alwaysRun = true)
    public void tearDownDriver() {
        cleanSoftAssert();
        cleanThreads();
        logger.info("Quitting WebDriver after test method");
        quitDriver();
    }

    private void cleanThreads() {
        webWaitUtilsThreadLocal.remove();
        projectManager.remove();
        loginPageThreadLocal.remove();
    }

    private void initializeDriver() {
        getWebDriver();
        getWebWaitUtils().getWebWait();
    }

    private void quitDriver() {
        try {
            WaitFactory.quitWebWait();
            WebDriverFactory.quitWebDriver();
        } catch (Exception e) {
            logger.error("Error while quitting WebDriver", e);
        }
    }

    /**
     * Navigate to a relative path using the current project's base URL
     * Automatically detects which project is active and uses the correct base URL
     *
     * @param relativePath The relative path to navigate to (e.g., "/settlements", "/items")
     */
    protected void navigateTo(String relativePath) {
        String baseUrl = getProjectBaseUrl(); // Gets current project's base URL
        String fullUrl = baseUrl + relativePath;
        logger.info("Navigating to: {} (Project: {})", fullUrl, getCurrentProject());
        getWebDriver().get(fullUrl);
    }
} 