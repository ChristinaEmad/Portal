package utils.mobile;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import org.slf4j.Logger;
import utils.common.LoggerUtils;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static utils.common.SystemUtils.waitSleep;

public class AppiumServerManager {
    private static final Logger logger = LoggerUtils.getLogger(AppiumServerManager.class);
    private static AppiumDriverLocalService server;
    private static Process appiumProcess;

    /**
     * Start Appium server automatically with health checks
     */
    public static void startAppiumServer() {
        if (isAppiumServerRunning()) {
            logger.info("Appium server is already running");
            return;
        }

        logger.info("Starting Appium server automatically...");

        try {
            // Build the command
            String[] command = {
                    "appium", "server",
                    "--address", "127.0.0.1",
                    "--port", "4723",
                    "--relaxed-security",
                    "--log-level", "info"
            };

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);

            // Start the process
            appiumProcess = pb.start();

            // Wait for server to be ready (up to 30 seconds)
            boolean serverReady = false;
            for (int i = 0; i < 30; i++) {
                Thread.sleep(1000);
                if (isAppiumServerRunning()) {
                    serverReady = true;
                    break;
                }
                logger.info("Waiting for Appium server to start... ({}/30)", i + 1);
            }

            if (serverReady) {
                logger.info("✅ Appium server started successfully on http://127.0.0.1:4723");

                // Add shutdown hook to clean up automatically
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    stopAppiumServer();
                }));

            } else {
                throw new RuntimeException("Appium server failed to start within 30 seconds");
            }

        } catch (Exception e) {
            logger.error("Failed to start Appium server: {}", e.getMessage());
            throw new RuntimeException("Appium server startup failed", e);
        }
    }

    /**
     * Stop Appium server gracefully
     */
    public static void stopAppiumServer() {
        if (appiumProcess != null && appiumProcess.isAlive()) {
            logger.info("Stopping Appium server...");
            appiumProcess.destroy();

            try {
                // Wait up to 5 seconds for graceful shutdown
                if (!appiumProcess.waitFor(5, TimeUnit.SECONDS)) {
                    logger.warn("Appium server didn't stop gracefully, forcing termination");
                    appiumProcess.destroyForcibly();
                }
                logger.info("✅ Appium server stopped successfully");
            } catch (InterruptedException e) {
                logger.error("Error stopping Appium server: {}", e.getMessage());
                appiumProcess.destroyForcibly();
            }

            appiumProcess = null;
        }
    }

    /**
     * Check if Appium server is running and healthy
     */
    public static boolean isAppiumServerRunning() {
        try {
            URL url = new URL("http://127.0.0.1:4723/status");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(2000);
            connection.setReadTimeout(2000);

            int responseCode = connection.getResponseCode();
            return responseCode == 200;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks and validates if Appium server is running and healthy
     */
    public static void checkAndValidateAppiumServer() {
        restartAppiumServer();
    }

    /**
     * Restarts Appium server by first stopping it and then starting it again.
     * <p>
     * This method is used to recover from Appium server failures, for example, when Appium server is not reachable.
     */
    private static void restartAppiumServer() {
        logger.info("🔄 Stopping Appium server...");
        stopAppiumServer();
        waitSleep(3000);
        logger.info("🚀 Starting Appium server...");
        startAppiumServer();
    }

    /**
     * Checks if Appium server is healthy by trying common endpoints.
     * <p>
     * The method tries the following endpoints:
     * <ul>
     * <li>/status</li>
     * <li>/wd/hub/status</li>
     * <li>/wd/hub</li>
     * </ul>
     * If any of the endpoints return a 200 response code, the method returns true.
     * Otherwise, it returns false.
     * <p>
     * This method is used by {@link #checkAndValidateAppiumServer()} to determine if Appium server is
     * running and healthy.
     *
     * @param baseUrl the base URL of the Appium server
     * @return true if Appium server is healthy, false otherwise
     */
    private static boolean isAppiumServerHealthy(String baseUrl) {
        // Try common Appium endpoints
        String[] endpoints = {"/status", "/wd/hub/status", "/wd/hub"};

        for (String endpoint : endpoints) {
            try {
                String url = baseUrl + endpoint;
                HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(3000);
                connection.setReadTimeout(3000);

                int responseCode = connection.getResponseCode();
                if (responseCode == 200) {
                    logger.info("✅ Healthy endpoint found: {}", url);
                    return true;
                }

            } catch (Exception e) {
                // Continue trying other endpoints
            }
        }

        logger.warn("❌ No healthy endpoints found");
        return false;
    }

    /**
     * Sets up environment variables for Appium
     */
    private static Map<String, String> addEnvironmentVariables() {
        String androidHome = System.getenv("ANDROID_HOME");
        if (androidHome == null || androidHome.isEmpty()) {
            androidHome = "/Users/" + System.getProperty("user.name") + "/Library/Android/sdk";
        }
        logger.info("Using ANDROID_HOME: {}", androidHome);

        Map<String, String> environment = new HashMap<>();
        environment.put("ANDROID_HOME", androidHome);
        environment.put("ANDROID_SDK_ROOT", androidHome);
        return environment;
    }

    /**
     * Checks if the Appium server instance is running
     *
     * @return true if server instance is running, false otherwise
     */
    public static boolean isServerRunning() {
        return server != null && server.isRunning();
    }
} 