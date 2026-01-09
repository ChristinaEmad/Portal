package utils.mobile;

import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * Simplified utility class for managing Android emulators (supports both AVD and Genymotion)
 */
public class EmulatorManager {
    private static final Logger logger = LoggerUtils.getLogger(EmulatorManager.class);
    private static final ConfigManager config = ConfigManager.getInstance();
    
    // Android paths
    private static final String ANDROID_HOME = System.getenv("ANDROID_HOME") != null ? 
        System.getenv("ANDROID_HOME") : "/Users/" + System.getProperty("user.name") + "/Library/Android/sdk";
    private static final String ADB = ANDROID_HOME + "/platform-tools/adb";
    private static final String EMULATOR = ANDROID_HOME + "/emulator/emulator";
    
    // Genymotion paths
    private static final String GENYMOTION_PLAYER = "/Applications/Genymotion.app/Contents/MacOS/player.app/Contents/MacOS/player";
    private static final String GENYMOTION_VMS_DIR = System.getProperty("user.home") + "/.Genymobile/Genymotion/deployed";
    
    // Timeout
    private static final long DEFAULT_TIMEOUT = 120;

    /**
     * Starts the appropriate device based on configuration
     */
    public static boolean startDevice() {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        
        if ("real".equals(deviceType)) {
            logger.info("Device type is 'real', skipping emulator startup");
            return true;
        }
        
        return startAndroidEmulator();
    }

    /**
     * Stops the appropriate device based on configuration
     */
    public static void stopDevice() {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        
        if ("real".equals(deviceType)) {
            logger.info("Device type is 'real', skipping emulator shutdown");
            return;
        }
        
        stopAndroidEmulator();
    }

    /**
     * Gets the device ID for the current configuration
     */
    public static String getDeviceId() {
        String deviceType = config.getProperty("mobile.device.type", "emulator");
        
        if ("real".equals(deviceType)) {
            return config.getProperty("android.real.device.id");
        } else {
            return getRunningAndroidEmulatorId();
        }
    }

    /**
     * Starts Android emulator (auto-detects and prefers Genymotion)
     */
    private static boolean startAndroidEmulator() {
        boolean autoStart = Boolean.parseBoolean(config.getProperty("android.emulator.auto.start", "true"));
        
        if (!autoStart) {
            logger.info("Android emulator auto-start is disabled");
            return true;
        }
        
        if (isAndroidEmulatorRunning()) {
            logger.info("Android emulator is already running");
            return true;
        }
        
        // Try Genymotion first if available
        if (isGenymotionAvailable()) {
            logger.info("Starting Genymotion emulator...");
            return startGenymotionEmulator();
        }
        
        logger.warn("Genymotion not available, would fallback to standard AVD (not implemented in simplified version)");
        return false;
    }

    /**
     * Checks if Genymotion is available
     */
    private static boolean isGenymotionAvailable() {
        File player = new File(GENYMOTION_PLAYER);
        File vmsDir = new File(GENYMOTION_VMS_DIR);
        
        boolean available = player.exists() && player.canExecute() && vmsDir.exists() && vmsDir.isDirectory();
        logger.debug("Genymotion available: {}", available);
        return available;
    }

    /**
     * Starts Genymotion emulator
     */
    private static boolean startGenymotionEmulator() {
        try {
            String vmName = getGenymotionVMName();
            if (vmName == null) {
                logger.error("No Genymotion VM found");
                return false;
            }
            
            logger.info("Starting Genymotion VM: {}", vmName);
            
            ProcessBuilder pb = new ProcessBuilder(GENYMOTION_PLAYER, "--vm-name", vmName);
            pb.start();
            
            return waitForEmulatorConnection();
            
        } catch (IOException e) {
            logger.error("Error starting Genymotion: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets the configured Genymotion VM name or first available
     */
    private static String getGenymotionVMName() {
        // First try configured name
        String configuredName = config.getProperty("android.emulator.name");
        if (configuredName != null && !configuredName.trim().isEmpty()) {
            File vmDir = new File(GENYMOTION_VMS_DIR, configuredName);
            if (vmDir.exists() && vmDir.isDirectory()) {
                return configuredName;
            }
        }
        
        // Fallback to first available VM
        File vmsDir = new File(GENYMOTION_VMS_DIR);
        File[] vmFolders = vmsDir.listFiles(File::isDirectory);
        if (vmFolders != null && vmFolders.length > 0) {
            return vmFolders[0].getName();
        }
        
        return null;
    }

    /**
     * Waits for emulator to connect to ADB
     */
    private static boolean waitForEmulatorConnection() {
        long timeout = Long.parseLong(config.getProperty("android.emulator.boot.timeout", String.valueOf(DEFAULT_TIMEOUT)));
        long startTime = System.currentTimeMillis();
        
        logger.info("Waiting for emulator connection...");
        
        while (System.currentTimeMillis() - startTime < TimeUnit.SECONDS.toMillis(timeout)) {
            if (isAndroidEmulatorRunning()) {
                logger.info("Emulator connected successfully");
                try {
                    Thread.sleep(3000); // Stability wait
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return true;
            }
            
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        
        logger.error("Emulator did not connect within {} seconds", timeout);
        return false;
    }

    /**
     * Stops Android emulator (auto-detects type)
     */
    private static boolean stopAndroidEmulator() {
        boolean autoStop = Boolean.parseBoolean(config.getProperty("android.emulator.auto.stop", "false"));
        
        if (!autoStop) {
            logger.info("Android emulator auto-stop is disabled");
            return true;
        }
        
        String deviceId = getRunningAndroidEmulatorId();
        if (deviceId == null) {
            logger.info("No emulator running to stop");
            return true;
        }
        
        logger.info("Stopping emulator: {}", deviceId);
        
        // Check if it's Genymotion (IP:port format)
        if (deviceId.matches("\\d+\\.\\d+\\.\\d+\\.\\d+:\\d+")) {
            return stopGenymotionEmulator(deviceId);
        } else {
            return stopStandardEmulator();
        }
    }

    /**
     * Stops Genymotion emulator
     */
    private static boolean stopGenymotionEmulator(String deviceId) {
        try {
            // Try graceful shutdown first
            logger.info("Attempting graceful shutdown of Genymotion emulator");
            executeCommand(ADB + " -s " + deviceId + " shell reboot -p");
            
            // Wait for shutdown
            Thread.sleep(5000);
            
            if (!isAndroidEmulatorRunning()) {
                logger.info("Genymotion emulator stopped gracefully");
                cleanupAdbServer();
                return true;
            }
            
            // Force stop if graceful failed
            logger.warn("Graceful shutdown failed, force stopping Genymotion");
            executeCommand("pkill -f 'Genymotion.*player'");
            
            Thread.sleep(3000);
            cleanupAdbServer();
            return !isAndroidEmulatorRunning();
            
        } catch (Exception e) {
            logger.error("Error stopping Genymotion emulator: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Stops standard AVD emulator
     */
    private static boolean stopStandardEmulator() {
        return executeCommand(ADB + " emu kill");
    }

    /**
     * Checks if any Android emulator is running
     */
    public static boolean isAndroidEmulatorRunning() {
        try {
            ProcessBuilder pb = new ProcessBuilder(ADB, "devices");
            Process p = pb.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            
            while ((line = reader.readLine()) != null) {
                if (line.contains("device") && !line.contains("List of devices")) {
                    String deviceId = line.split("\\s+")[0];
                    // Check for both standard emulator and Genymotion patterns
                    if (deviceId.contains("emulator-") || deviceId.matches("\\d+\\.\\d+\\.\\d+\\.\\d+:\\d+")) {
                        logger.debug("Found emulator: {}", deviceId);
                        return true;
                    }
                }
            }
            p.waitFor(5, TimeUnit.SECONDS);
            
        } catch (IOException | InterruptedException e) {
            logger.error("Error checking emulator status: {}", e.getMessage());
        }
        
        return false;
    }

    /**
     * Gets the ID of the running Android emulator
     */
    public static String getRunningAndroidEmulatorId() {
        try {
            ProcessBuilder pb = new ProcessBuilder(ADB, "devices");
            Process p = pb.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            String genymotionDevice = null;
            String standardDevice = null;
            
            while ((line = reader.readLine()) != null) {
                if (line.contains("device") && !line.contains("List of devices")) {
                    String deviceId = line.split("\\s+")[0];
                    
                    if (deviceId.matches("\\d+\\.\\d+\\.\\d+\\.\\d+:\\d+")) {
                        genymotionDevice = deviceId;
                    } else if (deviceId.contains("emulator-")) {
                        standardDevice = deviceId;
                    }
                }
            }
            p.waitFor(5, TimeUnit.SECONDS);
            
            // Prefer Genymotion if available
            return genymotionDevice != null ? genymotionDevice : standardDevice;
            
        } catch (IOException | InterruptedException e) {
            logger.error("Error getting emulator device ID: {}", e.getMessage());
        }
        
        return null;
    }

    /**
     * Executes a command and returns success status
     */
    private static boolean executeCommand(String command) {
        try {
            logger.debug("Executing command: {}", command);
            ProcessBuilder pb = new ProcessBuilder("/bin/bash", "-c", command);
            Process p = pb.start();
            int exitCode = p.waitFor(30, TimeUnit.SECONDS) ? p.exitValue() : -1;
            
            boolean success = exitCode == 0;
            logger.debug("Command result: {} (exit code: {})", success ? "SUCCESS" : "FAILED", exitCode);
            return success;
            
        } catch (IOException | InterruptedException e) {
            logger.error("Error executing command '{}': {}", command, e.getMessage());
            return false;
        }
    }

    /**
     * Cleans up ADB server to clear offline devices and ensure clean state
     */
    private static void cleanupAdbServer() {
        try {
            logger.debug("Cleaning up ADB server to clear offline devices");
            executeCommand(ADB + " kill-server");
            
            // Small delay to let the server fully stop
            Thread.sleep(1000);
            
            // Start the server again to ensure it's ready for next use
            executeCommand(ADB + " start-server");
            
            logger.debug("ADB server cleanup completed");
            
        } catch (InterruptedException e) {
            logger.warn("Interrupted during ADB server cleanup");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            logger.warn("Error during ADB server cleanup: {}", e.getMessage());
        }
    }
} 