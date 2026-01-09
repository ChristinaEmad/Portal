package utils.testing;

import org.json.JSONObject;
import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.JsonUtils;
import utils.common.LoggerUtils;

import java.util.Map;

public class TestExpectations {
    private static final Logger logger = LoggerUtils.getLogger(TestExpectations.class);
    private static final String BASE_EXPECTATIONS_PATH = "src/test/resources/expectations/";
    private final JSONObject expectationsJson;

    public TestExpectations(String category, TestCategory testCategory) {
        String environment = ConfigManager.getEnvironment();
        String primaryPath = BASE_EXPECTATIONS_PATH + testCategory.toString().toLowerCase() + "/" + category + "/" + environment + ".json";
        logger.info("Loading {} test expectations for environment: {}", category, environment);
        expectationsJson = JsonUtils.readJsonFile(primaryPath);
    }

    public String getString(String path) {
        return JsonUtils.getStringFromPath(expectationsJson, path);
    }

    public Integer getInteger(String path) {
        return JsonUtils.getIntFromPath(expectationsJson, path);
    }

    public Double getDouble(String path) {
        return JsonUtils.getDoubleFromPath(expectationsJson, path);
    }

    public Boolean getBoolean(String path) {
        return JsonUtils.getBooleanFromPath(expectationsJson, path);
    }

    public Map<String, Object> getMap(String path) {
        return JsonUtils.getMapFromPath(expectationsJson, path);
    }

    public String getEnvironment() {
        return ConfigManager.getEnvironment();
    }

    public enum TestCategory {
        WEB, CONTRACT, API
    }
} 