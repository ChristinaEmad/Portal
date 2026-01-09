package utils.reporting;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import utils.common.ConfigManager;
import utils.common.LoggerUtils;

/**
 * Utility for sending test result notifications to Slack.
 */
public class SlackNotifier {
    private static final Logger LOGGER = LoggerUtils.getLogger(SlackNotifier.class);
    private static final String WEBHOOK_URL_KEY = "slack.webhook.url";
    
    // Prevent instantiation
    private SlackNotifier() {
        throw new IllegalStateException("Utility class");
    }
    
    /**
     * Sends a test result notification to Slack.
     * 
     * @param message The notification message
     * @return true if the notification was sent successfully, false otherwise
     */
    public static boolean sendNotification(String message) {
        String webhookUrl = ConfigManager.getInstance().getProperty(WEBHOOK_URL_KEY);
        if (webhookUrl == null || webhookUrl.isEmpty()) {
            LOGGER.warn("Slack webhook URL not configured");
            return false;
        }
        
        try {
            URL url = new URL(webhookUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            
            String jsonPayload = buildJsonPayload(message);
            
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                LOGGER.info("Slack notification sent successfully");
                return true;
            } else {
                LOGGER.error("Failed to send Slack notification, response code: {}", responseCode);
                return false;
            }
        } catch (IOException e) {
            LOGGER.error("Error sending Slack notification: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Builds a JSON payload for the Slack webhook.
     * 
     * @param message The message to include in the payload
     * @return JSON payload as a string
     */
    private static String buildJsonPayload(String message) {
        return String.format("{\"text\":\"%s\"}", message.replace("\"", "\\\""));
    }
} 