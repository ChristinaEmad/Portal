package core.base;


import core.mobile.MobileFactory;
import core.mobile.MobileWaitUtils;
import io.appium.java_client.AppiumDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.asserts.SoftAssert;
import androidPos.mobile.LoginScreen;
import utils.common.ConfigManager;
import utils.common.TestLanguage;
import utils.email.TempEmailOTPReader;
import utils.mobile.AppiumServerManager;
import utils.wait.WaitFactory;

/**
 * Base class for mobile UI tests with support for parallel execution
 */
public class MobileTestBase extends CoreTestBase {
    private static final ThreadLocal<MobileWaitUtils> mobileWaitUtilsThreadLocal = ThreadLocal.withInitial(MobileWaitUtils::new);
    private static final TempEmailOTPReader emailReader = new TempEmailOTPReader();
    private static final ThreadLocal<LoginScreen> loginScreenThreadLocal = ThreadLocal.withInitial(LoginScreen::new);




    public static AppiumDriver getMobileDriver() {
        return MobileFactory.getDriver();
    }

    public static MobileWaitUtils getMobileWaitUtils() {
        return mobileWaitUtilsThreadLocal.get();
    }


    public TempEmailOTPReader EmailHandler() {
        return emailReader;
    }

    public String getTestUserPhone() {
        return ConfigManager.getInstance().getProperty("test.user.phone");
    }

    @BeforeMethod
    public void setUp() {
        initializeDriver();
        setSoftAssert(new SoftAssert());
    }

    private void initializeDriver() {
        getMobileDriver();
        getMobileWaitUtils().getMobileWait();
    }

    public LoginScreen LoginScreen() {
        return loginScreenThreadLocal.get();
    }


    @AfterMethod
    public void tearDown() {
        TestLanguage.setDefaultLanguage();
        cleanSoftAssert();
        cleanThreads();
        quitDriver();
    }

    private void cleanThreads() {
        mobileWaitUtilsThreadLocal.remove();
        loginScreenThreadLocal.remove();
    }

    private void quitDriver() {
        try {
            WaitFactory.quitMobileWait();
            MobileFactory.quitMobileDriver();
        } catch (Exception e) {
            logger.error("Error while cleaning up mobile setup", e);
        }
    }

    @BeforeSuite
    protected void initializeEnvironment() {
        logger.info("Initializing mobile test environment");
        AppiumServerManager.startAppiumServer();
    }

    @AfterSuite
    protected void cleanupEnvironment() {
        logger.info("Cleaning up mobile test environment");
        quitDriver();
        MobileFactory.tearDownEmulator();
    }
}