package core.base;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.asserts.SoftAssert;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;
import utils.email.PermanentEmailHandler;
import utils.email.TempEmailOTPReader;
import utils.testing.TestExpectations;
import utils.testing.TestExpectations.TestCategory;

import static core.api.RestApiFactory.cleanup;
import static core.api.RestApiFactory.getRequestSpec;

/**
 * Base class for API tests with RestAssured configuration
 */
public abstract class ApiTestBase extends CoreTestBase {
    protected static final Logger logger = LoggerUtils.getLogger(ApiTestBase.class);
    private static final ThreadLocal<TestExpectations> expectations = new ThreadLocal<>();
    private final TempEmailOTPReader emailReader = new TempEmailOTPReader();
    private final PermanentEmailHandler permanentEmailHandler = new PermanentEmailHandler();
    public String SCHEMA_DIR = "src/test/resources/schemas/";

    public static TestExpectations getTestExpectations(String expectationsFolderName, TestCategory category) {
        if (expectations.get() == null) {
            synchronized (ApiTestBase.class) {
                if (expectations.get() == null) {
                    expectations.set(new TestExpectations(expectationsFolderName, category));
                }
            }
        }
        return expectations.get();
    }


    public PermanentEmailHandler PermanentEmailHandler() {
        return permanentEmailHandler;
    }

    public TempEmailOTPReader TempEmailHandler() {
        return emailReader;
    }

    public String getTestUserPhone() {
        return ConfigManager.getInstance().getProperty("test.user.phone");
    }

    public String getTestUserEmail() {
        return ConfigManager.getInstance().getProperty("test.user.email");
    }

    @BeforeClass(alwaysRun = true)
    public void setupApiTestClass() {
        logger.info("Setting up API test class: {}", this.getClass().getSimpleName());
        getRequestSpec();
    }

    @BeforeMethod(alwaysRun = true)
    public void setupRestAssured() {
        logger.info("Initializing RestAssured for test method");
        getRequestSpec();
        setSoftAssert(new SoftAssert());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDownRestAssured() {
        logger.info("Cleaning up RestAssured after test method");
        cleanSoftAssert();
        cleanThreads();
        cleanup();
    }

    private void cleanThreads() {
        expectations.remove();
    }

    /**
     * Verify HTTP status code with detailed error message including response body
     *
     * @param response   The REST response to verify
     * @param statusCode Expected status code
     */
    public void verifyStatusCode(Response response, int statusCode) {
        Assert.assertEquals(response.getStatusCode(), statusCode,
                "Status code should be " + statusCode + " - " + response.asPrettyString());
    }

}