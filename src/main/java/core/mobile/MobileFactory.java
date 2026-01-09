package core.mobile;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.Platform;
import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;
import utils.mobile.ApkInstaller;
import utils.mobile.EmulatorManager;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public class MobileFactory {
    private static final Logger logger = LoggerUtils.getLogger(MobileFactory.class);
    private static final ConfigManager config = ConfigManager.getInstance();
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();

    /**
     * Gets or creates an AppiumDriver instance for the specified platform
     */
    public static AppiumDriver getDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        String platform = config.getProperty("mobile.type", "android");
        if (driver == null) {
            driver = createDriver(Platform.valueOf(platform.toUpperCase()));
            driverThreadLocal.set(driver);
        }
        return driver;
    }

    /**
     * Creates a new AppiumDriver instance for the specified platform
     */
    private static AppiumDriver createDriver(Platform platformType) {
        String appiumServerUrl = config.getProperty("appium.server.url"); // Appium 2.x doesn't use /wd/hub
        try {
            // Start emulator/simulator if configured
            if (!startDeviceIfNeeded()) {
                logger.warn("Failed to start device, continuing with existing setup");
            }

            String appPath = getAppPath(platformType);
            String deviceId = getDeviceId(platformType);
            
            // iOS simulators require device ID, Android emulators can auto-detect
            if (deviceId == null && Platform.IOS.is(platformType)) {
                throw new RuntimeException("Unable to determine device ID for iOS platform");
            }
            
            URL url = new URL(appiumServerUrl);
            AppiumDriver driver;

            if (platformType.equals(Platform.ANDROID)) {
                driver = createAndroidDriver(url, appPath, deviceId);
            } else if (platformType.equals(Platform.IOS)) {
                driver = createIOSDriver(url, appPath, deviceId);
            } else {
                throw new IllegalArgumentException("Unsupported platform: " + platformType.name());
            }

            // Configure common timeouts
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            logger.info("Successfully created {} driver with device ID: {}", platformType, deviceId != null ? deviceId : "auto-detect");
            return driver;
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL", e);
        }
    }

    /**
     * Starts emulator/simulator if configured to do so
     */
    private static boolean startDeviceIfNeeded() {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        
        if ("real".equals(deviceType)) {
            logger.info("Using real device, skipping emulator/simulator startup");
            return true;
        }
        
        logger.info("Starting device management...");
        return EmulatorManager.startDevice();
    }

    /**
     * Creates an AndroidDriver instance
     */
    private static AndroidDriver createAndroidDriver(URL appiumServerUrl, String appPath, String deviceId) {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        
        // Only uninstall for real devices or if explicitly configured
        if ("real".equals(deviceType)) {
            ApkInstaller.uninstallAndroidAppIfInstalled(deviceId, appiumServerUrl);
        }
        
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName("Android Device")
                .setAutomationName("UiAutomator2")
                .setApp(appPath)
                .setNewCommandTimeout(Duration.ofSeconds(1000))
                .setAdbExecTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120))
                .setNoReset(false)
                .setAutoGrantPermissions(true)
                .setClearSystemFiles(true)
                .setSkipDeviceInitialization(false)
                .setSkipServerInstallation(false);

        // Set UDID only for real devices
        if ("real".equals(deviceType)) {
            options.setUdid(deviceId);
        } else {
            // For emulators, use device name or let Appium auto-detect
            if (deviceId != null) {
                options.setUdid(deviceId);
            }
        }

        logger.info("Creating Android driver with options: deviceName={}, udid={}, app={}", 
                   options.getDeviceName(), options.getUdid().orElse("auto-detect"), appPath);
        
        return new AndroidDriver(appiumServerUrl, options);
    }

    /**
     * Creates an IOSDriver instance
     */
    private static IOSDriver createIOSDriver(URL appiumServerUrl, String appPath, String deviceId) {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        if ("real".equals(deviceType)) {
            ApkInstaller.uninstallIOSAppIfInstalled(deviceId, appiumServerUrl);
        }
        XCUITestOptions options = new XCUITestOptions()
                .setDeviceName("iOS Device")
                .setAutomationName("XCUITest")
                .setApp(appPath)
                .setNewCommandTimeout(Duration.ofSeconds(1000))
                .setWdaLaunchTimeout(Duration.ofSeconds(120))
                .setWdaConnectionTimeout(Duration.ofSeconds(120))
                .setWdaStartupRetries(3)
                .setWdaStartupRetryInterval(Duration.ofSeconds(10))
                .setNoReset(false)
                .setAutoAcceptAlerts(true)
                .setAutoDismissAlerts(false)
                .setSkipLogCapture(false)
                .setReduceMotion(true);

        // Set UDID for both real devices and simulators
        if (deviceId != null) {
            options.setUdid(deviceId);
        }

        logger.info("Creating iOS driver with options: deviceName={}, udid={}, app={}", 
                   options.getDeviceName(), options.getUdid().orElse("auto-detect"), appPath);
        
        return new IOSDriver(appiumServerUrl, options);
    }

    /**
     * Quits the AppiumDriver instance for the current thread
     */
    public static void quitMobileDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        if (driver != null) {
            logger.info("Quitting MobileDriver");
            try {
                driver.quit();
            } catch (Exception e) {
                logger.error("Error while quitting MobileDriver: {}", e.getMessage());
            } finally {
                driverThreadLocal.remove();
            }
        }
        stopDeviceIfNeeded();
    }

    /**
     * Stops emulator/simulator if configured to do so
     */
    private static void stopDeviceIfNeeded() {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        
        if ("real".equals(deviceType)) {
            logger.info("Using real device, skipping emulator/simulator shutdown");
            return;
        }
        
        logger.info("Stopping device management...");
        EmulatorManager.stopDevice();
    }

    /**
     * Gets the app path for the specified platform using relative paths
     */
    private static String getAppPath(Platform platform) {
        String resourcesPath = "src/test/resources/";

        if (Platform.ANDROID.is(platform)) {
            return findAppFile(resourcesPath, ".apk");
        } else if (Platform.IOS.is(platform)) {
            return findAppFile(resourcesPath, ".app");
        } else {
            throw new IllegalArgumentException("Unsupported platform: " + platform);
        }
    }

    /**
     * Finds the first app file with the specified extension in the resources directory
     */
    private static String findAppFile(String resourcesPath, String extension) {
        File resourcesDir = new File(resourcesPath);

        if (!resourcesDir.exists() || !resourcesDir.isDirectory()) {
            throw new RuntimeException("Resources directory not found: " + resourcesPath);
        }

        File[] files = resourcesDir.listFiles((dir, name) -> name.toLowerCase().endsWith(extension));

        if (files == null || files.length == 0) {
            throw new RuntimeException("No " + extension + " file found in: " + resourcesPath);
        }

        // Prefer specific file names if they exist
        String[] preferredNames = {
                "app-debug" + extension,
                "app" + extension,
                "main" + extension
        };

        for (String preferredName : preferredNames) {
            for (File file : files) {
                if (file.getName().equalsIgnoreCase(preferredName)) {
                    logger.info("Found preferred app file: {}", file.getAbsolutePath());
                    return file.getAbsolutePath();
                }
            }
        }

        // Return the first matching file if no preferred name found
        String appPath = files[0].getAbsolutePath();
        logger.info("Found app file: {}", appPath);
        return appPath;
    }

    /**
     * Gets the device ID for the specified platform based on configuration
     */
    private static String getDeviceId(Platform platform) {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        
        if ("real".equals(deviceType)) {
            return getRealDeviceId(platform);
        } else {
            return getEmulatorDeviceId(platform);
        }
    }

    /**
     * Gets the real device ID for the specified platform
     */
    private static String getRealDeviceId(Platform platform) {
        if (Platform.ANDROID.is(platform)) {
            String deviceId = config.getProperty("android.real.device.id");
            if (deviceId == null || deviceId.trim().isEmpty()) {
                throw new RuntimeException("Android real device ID not configured. Please set 'android.real.device.id' property.");
            }
            logger.info("Using Android real device: {}", deviceId);
            return deviceId;
        } else if (Platform.IOS.is(platform)) {
            String deviceId = config.getProperty("ios.real.device.id");
            if (deviceId == null || deviceId.trim().isEmpty()) {
                throw new RuntimeException("iOS real device ID not configured. Please set 'ios.real.device.id' property.");
            }
            logger.info("Using iOS real device: {}", deviceId);
            return deviceId;
        } else {
            throw new IllegalArgumentException("Unsupported platform: " + platform);
        }
    }

    /**
     * Gets the emulator/simulator device ID for the specified platform
     */
    private static String getEmulatorDeviceId(Platform platform) {
        String deviceId = EmulatorManager.getDeviceId();
        
        if (deviceId == null) {
            if (Platform.ANDROID.is(platform)) {
                logger.warn("No running Android emulator found, will let Appium auto-detect");
                return null; // Let Appium auto-detect
            } else if (Platform.IOS.is(platform)) {
                throw new RuntimeException("No running iOS simulator found. Please ensure simulator is started.");
            }
        }
        
        logger.info("Using {} device: {}", Platform.ANDROID.is(platform) ? "Android emulator" : "iOS simulator", deviceId);
        return deviceId;
    }

    public static void tearDownEmulator() {
        logger.info("Cleaning up mobile test suite...");
        // Stop emulator after entire suite completes (respects auto.stop setting)
        try {
            String deviceType = ConfigManager.getInstance().getProperty("mobile.device.type", "emulator");
            boolean autoStop = Boolean.parseBoolean(ConfigManager.getInstance().getProperty("android.emulator.auto.stop", "false"));

            if (!"real".equals(deviceType) && autoStop) {
                logger.info("Auto-stop enabled, stopping emulator after suite completion");
                utils.mobile.EmulatorManager.stopDevice();
            } else {
                logger.info("Auto-stop disabled or using real device, keeping emulator running");
            }
        } catch (Exception e) {
            logger.warn("Error during suite cleanup: {}", e.getMessage());
        }
    }
}