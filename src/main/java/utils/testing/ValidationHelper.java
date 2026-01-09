package utils.testing;

import io.restassured.response.Response;
import org.json.JSONObject;
import org.slf4j.Logger;
import utils.common.JsonUtils;
import utils.common.LoggerUtils;

import java.util.Map;
import java.util.function.Function;

import static core.base.CoreTestBase.getSoftAssert;

/**
 * Simple validation helper for API testing
 */
public class ValidationHelper {
    private static final Logger logger = LoggerUtils.getLogger(ValidationHelper.class);

    /**
     * Run validation tests using test data
     *
     * @param testDataFile Path to test data file
     * @param category     Test category (positive/negative)
     * @param apiCall      Function that makes the API call
     */
    public static void runValidationTests(String testDataFile, String category, Function<Object, Response> apiCall) {
        logger.info("Running {} validation tests from {}", category, testDataFile);
        String fullPath = "src/test/resources/" + testDataFile;
        JSONObject json = JsonUtils.readJsonFile(fullPath);
        Map<String, Object> testData = JsonUtils.getMapFromPath(json, category);
        for (Map.Entry<String, Object> entry : testData.entrySet()) {
            String testCase = entry.getKey();
            Object payload = entry.getValue();
            logger.info("Testing case: {}", testCase);
            try {
                Response response = apiCall.apply(payload);
                if ("positive".equals(category)) {
                    getSoftAssert().assertEquals(response.getStatusCode(), 200,
                            "Positive test should return 200 - " + response.asPrettyString());
                } else {
                    getSoftAssert().assertTrue(response.getStatusCode() >= 400,
                            "Negative test should return error status (>=400) - " + response.asPrettyString());
                }
            } catch (Exception e) {
                if ("negative".equals(category)) {
                    logger.info("Expected exception for negative test case {}: {}", testCase, e.getMessage());
                } else {
                    getSoftAssert().fail("Positive test case " + testCase + " failed: " + e.getMessage());
                }
            }
        }
    }
} 