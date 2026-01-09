package utils.common;

import core.web.BrowserActions;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

public class SystemUtils {
    private static final Logger logger = LoggerUtils.getLogger(SystemUtils.class);

    public static void killExistingServers() {
        try {
            // Graceful shutdown first
            executeCommandSilently("Stopping Appium",
                    "sh", "-c", "killall -INT appium || true");

            // Forceful if needed
            executeCommandSilently("Killing Appium",
                    "sh", "-c", "killall -9 appium || true");

            // Clean up port
            executeCommandSilently("Clearing port 4723",
                    "sh", "-c", "lsof -ti:4723 | xargs -r kill -9");
        } catch (Exception e) {
            logger.warn("Non-fatal cleanup issue", e);
        }
    }

    private static void executeCommandSilently(String loggerMessage, String... command) {
        logger.info("▶️ {}", loggerMessage);
        try {
            Process process = new ProcessBuilder(command).start();
            process.waitFor(10, TimeUnit.SECONDS);

            // Read output to prevent process hanging
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {
                while (reader.readLine() != null) {
                    // Discard output
                }
            }
        } catch (Exception e) {
            logger.debug("Command completed silently: {}", String.join(" ", command));
        }
    }

    public static void waitSleep(int milliSeconds) {
        try {
            Thread.sleep(milliSeconds);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
