package utils.reporting;

import core.api.RestApiClient;
import io.restassured.response.Response;
import org.testng.Assert;
import utils.common.ConfigManager;

import java.time.Instant;

import static utils.common.SystemUtils.waitSleep;

public class SlackBullet extends RestApiClient {

    public String getOTP() {
        try {
            return getOTPWithWait();
        } catch (Exception e) {
            Assert.fail("Failed to get OTP: " + e.getMessage());
            return null;
        }
    }

    /**
     * Waits for a valid OTP, considering OTP validity window.
     * Call this method AFTER clicking the login button.
     *
     * @return The valid OTP code
     */
    private String getOTPWithWait() {
        String baseurl = ConfigManager.getInstance().getProperty("push.bullet.otp.base.url");

        // Record the time BEFORE sleeping to account for OTPs that arrive during the initial wait
        Instant startTime = Instant.now();
        System.out.println("Starting OTP wait at: " + startTime);

        // Wait a bit for the OTP to be sent
        waitSleep(8000);

        for (int i = 0; i < 15; i++) {
            System.out.println("Checking for OTP, attempt " + (i + 1) + "/15");

            Response response = get(baseurl + "/api/otp/latest");
            System.out.println("API Response Status: " + response.statusCode());

            if (response.statusCode() == 200) {
                String otpCode = String.valueOf(response.jsonPath().getInt("code"));
                String timestampStr = response.jsonPath().getString("timestamp");

                System.out.println("Received OTP: " + otpCode);
                System.out.println("OTP Timestamp: " + timestampStr);
                if (timestampStr != null) {
                    try {
                        Instant otpTimestamp = Instant.parse(timestampStr);
                        System.out.println("Parsed OTP timestamp: " + otpTimestamp);
                        System.out.println("Start time: " + startTime);
                        
                        // Check if OTP is within valid time window (5 minutes)
                        Instant fiveMinutesAgo = startTime.minusSeconds(300);
                        boolean isWithinValidWindow = otpTimestamp.isAfter(fiveMinutesAgo);
                        
                        System.out.println("Is OTP within 5-minute window? " + isWithinValidWindow);
                        
                        if (isWithinValidWindow) {
                            System.out.println("✅ Valid OTP found: " + otpCode);
                            return otpCode;
                        } else {
                            System.out.println("⏰ OTP is too old (outside 5-minute window), continuing to wait...");
                        }
                    } catch (Exception e) {
                        System.out.println("⚠️ Could not parse timestamp: " + e.getMessage());
                        System.out.println("Returning OTP anyway: " + otpCode);
                        return otpCode;
                    }
                } else {
                    System.out.println("❌ OTP code or timestamp is null");
                }
            } else {
                System.out.println("❌ API call failed with status: " + response.statusCode());
            }
            waitSleep(4000);
        }

        throw new RuntimeException("❌ Timeout waiting for valid OTP after 68 seconds (15 attempts)");
    }
}


