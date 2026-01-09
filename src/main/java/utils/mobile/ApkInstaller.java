package utils.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for installing and managing APK files on Android devices
 */
public class ApkInstaller {
    private static final Logger logger = LoggerUtils.getLogger(ApkInstaller.class);
    private static final String ANDROID_HOME = System.getenv("ANDROID_HOME") != null ? 
            System.getenv("ANDROID_HOME") : 
            "/Users/" + System.getProperty("user.name") + "/Library/Android/sdk";
    private static final String ADB = ANDROID_HOME + "/platform-tools/adb";
    private static final long TIMEOUT_SECONDS = 60;

    /**
     * Uninstalls Android app if installed using Appium driver
     */
    public static void uninstallAndroidAppIfInstalled(String deviceId, URL appiumServerUrl) {
        String appPackage = ConfigManager.getInstance().getProperty("android.package.name");
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName("Android Device")
                .setUdid(deviceId)
                .setAutomationName("UiAutomator2")
                .setNewCommandTimeout(Duration.ofSeconds(60));

        AndroidDriver driver = null;
        try {
            driver = new AndroidDriver(appiumServerUrl, options);
            if (driver.isAppInstalled(appPackage)) {
                logger.info("Uninstalling Android app: {}", appPackage);
                driver.removeApp(appPackage);
            } else {
                logger.info("App is not installed: {}", appPackage);
            }
        } catch (Exception e) {
            logger.error("Error during Android app uninstall: {}", e.getMessage());
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    /**
     * Uninstalls iOS app if installed using Appium driver
     */
    public static void uninstallIOSAppIfInstalled(String deviceId, URL appiumServerUrl) {
        String bundleId = ConfigManager.getInstance().getProperty("ios.bundle.id");
        XCUITestOptions options = new XCUITestOptions()
                .setDeviceName("iPhone Device")
                .setUdid(deviceId)
                .setAutomationName("XCUITest")
                .setNewCommandTimeout(Duration.ofSeconds(60));

        IOSDriver driver = null;
        try {
            driver = new IOSDriver(appiumServerUrl, options);
            if (driver.isAppInstalled(bundleId)) {
                logger.info("Uninstalling iOS app: {}", bundleId);
                driver.removeApp(bundleId);
            } else {
                logger.info("App is not installed: {}", bundleId);
            }
        } catch (Exception e) {
            logger.error("Error during iOS app uninstall: {}", e.getMessage());
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    /**
     * Installs an APK file on a connected device or emulator
     *
     * @param apkPath The path to the APK file
     * @return true if installation was successful, false otherwise
     */
    public static boolean installApk(String apkPath) {
        logger.info("Attempting to install APK from: {}", apkPath);
        
        // Command: adb install -r <apkPath>
        // The -r flag allows reinstalling/updating an existing app
        // The -t flag allows installation of test APKs
        // The -g flag grants all runtime permissions automatically
        String command = ADB + " install -r -t -g \"" + apkPath + "\"";
        return executeCommand(command, "APK Installation");
    }

    /**
     * Uninstalls an app using its package name
     *
     * @param packageName The package name of the app to uninstall
     * @return true if uninstallation was successful, false otherwise
     */
    public static boolean uninstallApk(String packageName) {
        logger.info("Attempting to uninstall APK with package name: {}", packageName);
        
        // Command: adb uninstall <packageName>
        String command = ADB + " uninstall " + packageName;
        return executeCommand(command, "APK Uninstallation");
    }

    /**
     * Checks if an app is installed
     *
     * @param packageName The package name of the app to check
     * @return true if the app is installed, false otherwise
     */
    public static boolean isPackageInstalled(String packageName) {
        logger.info("Checking if package is installed: {}", packageName);
        
        // Command: adb shell pm list packages | grep <packageName>
        String command = ADB + " shell pm list packages | grep " + packageName;
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("/bin/bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();

            boolean exited = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!exited) {
                logger.error("Package check command timed out.");
                process.destroyForcibly();
                return false;
            }

            int exitCode = process.exitValue();
            // grep returns 0 if found, 1 if not found. Check for the line content as well.
            boolean installed = exitCode == 0 && line != null && line.contains(packageName);
            logger.info("Package {} installed status: {}", packageName, installed);
            return installed;
        } catch (IOException | InterruptedException e) {
            logger.error("Error checking package installation status: {}", e.getMessage());
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Launches an app
     *
     * @param packageName The package name of the app to launch
     * @param activityName The full name of the activity to launch (can be null to use the default launcher activity)
     * @return true if the app was launched successfully, false otherwise
     */
    public static boolean launchApp(String packageName, String activityName) {
        logger.info("Launching app: {}", packageName);
        
        String command;
        if (activityName != null && !activityName.isEmpty()) {
            // Launch specific activity
            command = ADB + " shell am start -n " + packageName + "/" + activityName;
        } else {
            // Launch app using default activity
            command = ADB + " shell monkey -p " + packageName + " -c android.intent.category.LAUNCHER 1";
        }
        
        return executeCommand(command, "App Launch");
    }

    /**
     * Executes a command and waits for it to complete
     *
     * @param command The command to execute
     * @param description A description of the command (for logging)
     * @return true if the command executed successfully, false otherwise
     */
    private static boolean executeCommand(String command, String description) {
        try {
            logger.info("Executing command for {}: {}", description, command);
            ProcessBuilder processBuilder = new ProcessBuilder("/bin/bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            // Capture output
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                logger.debug("[{}] {}", description, line);
                output.append(line).append("\n");
            }

            boolean exited = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!exited) {
                logger.error("{} command timed out after {} seconds.", description, TIMEOUT_SECONDS);
                process.destroyForcibly();
                return false;
            }

            int exitCode = process.exitValue();
            logger.info("{} command finished with exit code: {}", description, exitCode);

            // Check for common failure indicators in ADB output
            String outputStr = output.toString();
            if (outputStr.contains("Failure") || outputStr.contains("ERROR") || outputStr.contains("failed")) {
                logger.error("Command reported failure: {}", outputStr);
                return false;
            }

            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            logger.error("Error executing command for {}: {}", description, e.getMessage());
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Gets the detailed error message from a failed ADB command
     * 
     * @param process The process that ran the ADB command
     * @return A string containing the error output
     */
    public static String getErrorOutput(Process process) {
        try {
            BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            String errorLine;
            StringBuilder errorMessage = new StringBuilder();
            while ((errorLine = errorReader.readLine()) != null) {
                errorMessage.append(errorLine).append("\n");
            }
            return errorMessage.toString();
        } catch (IOException e) {
            return "Failed to read error output: " + e.getMessage();
        }
    }
} 