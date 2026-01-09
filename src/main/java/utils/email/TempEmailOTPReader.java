package utils.email;

import core.api.RestApiClient;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import utils.common.JsonUtils;
import utils.common.LoggerUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TempEmailOTPReader - Utility class to generate temporary emails and read OTP codes
 * Uses Guerrilla Mail API for temporary email generation and OTP extraction
 * Extends RestApiClient for consistent API handling
 */
public class TempEmailOTPReader extends RestApiClient {
    private static final Logger logger = LoggerUtils.getLogger(TempEmailOTPReader.class);

    private static final String BASE_URL = "https://api.guerrillamail.com/ajax.php";
    private static final int DEFAULT_TIMEOUT = 60000; // 60 seconds
    private static final int POLL_INTERVAL = 3000; // 3 seconds
    private static final int MAX_RETRIES = 3;

    private static String tempEmail;
    private static String sessionId;

    /**
     * Generates a new temporary email address
     * @return temporary email address
     */
    public String generateTempEmail() {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                logger.info("Attempting to generate temp email (attempt {}/{})", attempt, MAX_RETRIES);

                Map<String, Object> params = new HashMap<>();
                params.put("f", "get_email_address");
                params.put("lang", "en");

                Response response = get(BASE_URL, params);

                if (response.getStatusCode() == 200) {
                    String responseBody = response.getBody().asString();
                    logger.debug("Generate email response: {}", responseBody);

                    JSONObject jsonResponse = new JSONObject(responseBody);
                    tempEmail = JsonUtils.getString(jsonResponse, "email_addr");
                    sessionId = JsonUtils.getString(jsonResponse, "sid_token");

                    if (tempEmail != null && !tempEmail.isEmpty()) {
                        logger.info("Generated temporary email: {}", tempEmail);
                        return tempEmail;
                    } else {
                        logger.warn("Empty email address received from API");
                    }

                } else {
                    logger.warn("Failed to generate temp email. Status: {} - {}",
                              response.getStatusCode(), response.getBody().asString());

                    if (attempt < MAX_RETRIES) {
                        Thread.sleep(2000 * attempt); // Exponential backoff
                    }
                }

            } catch (Exception e) {
                logger.error("Attempt {} failed: {}", attempt, e.getMessage());
                if (attempt < MAX_RETRIES) {
                    try {
                        Thread.sleep(2000 * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        throw new RuntimeException("Failed to generate temporary email after " + MAX_RETRIES + " attempts");
    }

    /**
     * Gets the current temporary email address
     * @return current temporary email, or null if not generated
     */
    public String getCurrentEmail() {
        return tempEmail;
    }

    /**
     * Waits for and retrieves OTP code from the latest email
     * @return OTP code as string
     */
    public String getOTPCode() {
        return getOTPCode(DEFAULT_TIMEOUT);
    }

    /**
     * Waits for and retrieves OTP code from the latest email with custom timeout
     * @param timeoutMs timeout in milliseconds
     * @return OTP code as string
     */
    public String getOTPCode(int timeoutMs) {
        logger.info("Waiting for OTP email");
        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                JSONArray emails = getEmails();

                if (!emails.isEmpty()) {
                    // Get the latest email
                    JSONObject latestEmail = emails.getJSONObject(0);
                    String emailId = JsonUtils.getString(latestEmail, "mail_id");
                    String subject = JsonUtils.getString(latestEmail, "mail_subject");

                    logger.info("Email received - Subject: {}", subject);
                    
                    // Get full email content instead of just excerpt
                    String fullEmailContent = getFullEmailContent(emailId);
                    String otpCode = extractOTPFromContent(fullEmailContent);

                    if (otpCode != null) {
                        logger.info("OTP code found: {}", otpCode);
                        return otpCode;
                    }
                }

                Thread.sleep(POLL_INTERVAL);

            } catch (Exception e) {
                logger.warn("Error while checking for emails: {}", e.getMessage());
                try {
                    Thread.sleep(POLL_INTERVAL);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        throw new RuntimeException("OTP code not received within timeout period");
    }

    /**
     * Gets the full content of a specific email by ID
     * @param emailId email ID
     * @return full email content
     */
    private String getFullEmailContent(String emailId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("f", "fetch_email");
            params.put("email_id", emailId);
            params.put("sid_token", sessionId);

            Response response = get(BASE_URL, params);

            if (response.getStatusCode() == 200) {
                String responseBody = response.getBody().asString();
                logger.debug("Full email response: {}", responseBody.substring(0, Math.min(500, responseBody.length())));

                JSONObject jsonResponse = new JSONObject(responseBody);
                String mailBody = JsonUtils.getString(jsonResponse, "mail_body");
                
                if (mailBody != null && !mailBody.isEmpty()) {
                    logger.debug("Full email content retrieved, length: {}", mailBody.length());
                    return mailBody;
                } else {
                    // Fallback to excerpt if full content not available
                    logger.warn("Full email content not available, using excerpt");
                    return JsonUtils.getString(jsonResponse, "mail_excerpt");
                }
            } else {
                logger.warn("Failed to get full email content. Status: {}", response.getStatusCode());
                return null;
            }

        } catch (Exception e) {
            logger.error("Failed to get full email content: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Enhanced OTP extraction from email content with better HTML handling
     * @param content email content (HTML or plain text)
     * @return OTP code or null if not found
     */
    private String extractOTPFromContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            logger.warn("Email content is null or empty");
            return null;
        }

        logger.debug("Extracting OTP from content (length: {})", content.length());
        
        // Strategy 1: Look for OTP in HTML with specific styling (like the new format)
        String otpFromHtml = extractOTPFromHtmlStructure(content);
        if (otpFromHtml != null) {
            logger.info("OTP found in HTML structure: {}", otpFromHtml);
            return otpFromHtml;
        }

        // Strategy 2: Clean HTML and search with regex patterns
        String cleanContent = content.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ");
        logger.debug("Cleaned content: {}", cleanContent.substring(0, Math.min(200, cleanContent.length())));
        
        String[] otpPatterns = {
            "\\b\\d{6}\\b",           // 6-digit code (most common)
            "\\b\\d{4}\\b",           // 4-digit code
            "\\b\\d{5}\\b",           // 5-digit code
            "\\b[A-Z0-9]{6}\\b",      // 6-character alphanumeric
            "\\b[A-Z0-9]{4}\\b",      // 4-character alphanumeric
            "\\b[A-Z0-9]{5}\\b"       // 5-character alphanumeric
        };
        
        for (String pattern : otpPatterns) {
            Pattern regex = Pattern.compile(pattern);
            Matcher matcher = regex.matcher(cleanContent);
            if (matcher.find()) {
                String code = matcher.group();
                logger.info("OTP pattern matched: {} with code: {}", pattern, code);
                return code;
            }
        }

        logger.warn("No OTP pattern found in email content");
        return null;
    }

    /**
     * Extract OTP from specific HTML structures (like the new email format)
     * @param htmlContent HTML email content
     * @return OTP code or null if not found
     */
    private String extractOTPFromHtmlStructure(String htmlContent) {
        if (htmlContent == null || !htmlContent.contains("<")) {
            return null; // Not HTML content
        }

        // Pattern 1: Look for OTP in styled paragraphs (like the new format)
        // <p style="...font-size: 32px..."> 692954 </p>
        Pattern styledOtpPattern = Pattern.compile(
            "<p[^>]*font-size:\\s*32px[^>]*>\\s*(\\d{4,6})\\s*</p>", 
            Pattern.CASE_INSENSITIVE
        );
        Matcher styledMatcher = styledOtpPattern.matcher(htmlContent);
        if (styledMatcher.find()) {
            String otp = styledMatcher.group(1).trim();
            logger.debug("Found OTP in styled paragraph: {}", otp);
            return otp;
        }

        // Pattern 2: Look for OTP in bold or emphasized text
        Pattern boldOtpPattern = Pattern.compile(
            "<(?:b|strong|em)[^>]*>\\s*(\\d{4,6})\\s*</(?:b|strong|em)>", 
            Pattern.CASE_INSENSITIVE
        );
        Matcher boldMatcher = boldOtpPattern.matcher(htmlContent);
        if (boldMatcher.find()) {
            String otp = boldMatcher.group(1).trim();
            logger.debug("Found OTP in bold/emphasized text: {}", otp);
            return otp;
        }

        // Pattern 3: Look for OTP in table cells with specific styling
        Pattern tableCellOtpPattern = Pattern.compile(
            "<td[^>]*>\\s*<p[^>]*>\\s*(\\d{4,6})\\s*</p>\\s*</td>", 
            Pattern.CASE_INSENSITIVE
        );
        Matcher tableMatcher = tableCellOtpPattern.matcher(htmlContent);
        if (tableMatcher.find()) {
            String otp = tableMatcher.group(1).trim();
            logger.debug("Found OTP in table cell: {}", otp);
            return otp;
        }

        // Pattern 4: Look for OTP with "verification code" context
        Pattern contextOtpPattern = Pattern.compile(
            "verification\\s+code[^>]*>\\s*[^<]*<[^>]*>\\s*(\\d{4,6})", 
            Pattern.CASE_INSENSITIVE
        );
        Matcher contextMatcher = contextOtpPattern.matcher(htmlContent);
        if (contextMatcher.find()) {
            String otp = contextMatcher.group(1).trim();
            logger.debug("Found OTP with verification code context: {}", otp);
            return otp;
        }

        return null;
    }

    /**
     * Gets list of emails in the mailbox
     * @return JSONArray of emails
     */
    private JSONArray getEmails() {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("f", "get_email_list");
            params.put("offset", "0");
            params.put("sid_token", sessionId);

            Response response = get(BASE_URL, params);

            if (response.getStatusCode() == 200) {
                String responseBody = response.getBody().asString();
                logger.debug("Get emails response: {}", responseBody);

                JSONObject jsonResponse = new JSONObject(responseBody);
                return jsonResponse.optJSONArray("list");
            } else {
                logger.debug("No emails found or error. Status: {}", response.getStatusCode());
                return new JSONArray();
            }

        } catch (Exception e) {
            logger.debug("Failed to get emails: {}", e.getMessage());
            return new JSONArray();
        }
    }

    /**
     * Deletes all emails in the temporary mailbox
     */
    public void clearMailbox() {
        if (tempEmail == null) {
            logger.warn("No temporary email to clear");
            return;
        }

        try {
            JSONArray emails = getEmails();
            logger.info("Found {} emails in mailbox", emails.length());

            // Delete each email individually
            for (int i = 0; i < emails.length(); i++) {
                JSONObject email = emails.getJSONObject(i);
                String emailId = JsonUtils.getString(email, "mail_id");
                deleteEmail(emailId);
            }

        } catch (Exception e) {
            logger.error("Failed to clear mailbox: {}", e.getMessage());
        }
    }

    /**
     * Deletes a specific email by ID
     * @param emailId email ID to delete
     */
    private void deleteEmail(String emailId) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("f", "del_email");
            params.put("email_ids[]", emailId);
            params.put("sid_token", sessionId);

            Response response = get(BASE_URL, params);

            if (response.getStatusCode() == 200) {
                logger.debug("Email {} deleted successfully", emailId);
            } else {
                logger.warn("Failed to delete email {}. Status: {}", emailId, response.getStatusCode());
            }

        } catch (Exception e) {
            logger.error("Failed to delete email {}: {}", emailId, e.getMessage());
        }
    }

    /**
     * Gets all available domains for temporary email generation
     * @return array of available domains
     */
    public String[] getAvailableDomains() {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("f", "get_domain_list");

            Response response = get(BASE_URL, params);

            if (response.getStatusCode() == 200) {
                String responseBody = response.getBody().asString();
                JSONArray domainsArray = new JSONArray(responseBody);
                String[] domains = new String[domainsArray.length()];

                for (int i = 0; i < domainsArray.length(); i++) {
                    domains[i] = domainsArray.getString(i);
                }

                return domains;
            } else {
                logger.warn("Failed to get available domains. Status: {}", response.getStatusCode());
                return new String[]{"guerrillamail.com"};
            }

        } catch (Exception e) {
            logger.error("Failed to get available domains: {}", e.getMessage());
            return new String[]{"guerrillamail.com"};
        }
    }

    /**
     * Sets a custom email address (if available)
     * @param emailPrefix desired email prefix
     * @return true if successful, false otherwise
     */
    public boolean setCustomEmail(String emailPrefix) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("f", "set_email_user");
            params.put("email_user", emailPrefix);
            params.put("sid_token", sessionId);

            Response response = get(BASE_URL, params);

            if (response.getStatusCode() == 200) {
                JSONObject jsonResponse = new JSONObject(response.getBody().asString());
                String newEmail = JsonUtils.getString(jsonResponse, "email_addr");

                if (newEmail != null && !newEmail.isEmpty()) {
                    tempEmail = newEmail;
                    logger.info("Custom email set successfully: {}", tempEmail);
                    return true;
                }
            }

            logger.warn("Failed to set custom email. Status: {}", response.getStatusCode());
            return false;

        } catch (Exception e) {
            logger.error("Failed to set custom email: {}", e.getMessage());
            return false;
        }
    }
} 