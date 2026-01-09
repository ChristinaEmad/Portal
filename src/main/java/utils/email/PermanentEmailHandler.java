package utils.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.common.ConfigManager;

import javax.mail.*;
import javax.mail.internet.MimeMultipart;
import javax.mail.search.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static utils.common.SystemUtils.waitSleep;

public class PermanentEmailHandler {
    private static final Logger logger = LoggerFactory.getLogger(PermanentEmailHandler.class);

    private static final int OTP_SEARCH_MINUTES = 10;
    private static final int OTP_FRESHNESS_MINUTES = 2;
    private static final String OTP_FOLDER = "";
    private static final String OTP_SUBJECT = "";
    // Simple OTP patterns - most common cases
    private static final String[] OTP_PATTERNS = {
            "\\b\\d{6}\\b",                       // 6-digit code (most common)
            "(?i)otp[:\\s]*([0-9]{4,6})",         // "OTP: 123456"
            "(?i)code[:\\s]*([0-9]{4,6})",        // "Code: 123456"
            "\\b\\d{4}\\b"                        // 4-digit code
    };
    private final String email;
    private final String appPassword;

    public PermanentEmailHandler() {
        this.email = ConfigManager.getInstance().getProperty("test.user.email", "2010machao@gmail.com");
        this.appPassword = "wohe rgzr auqt lfil";
    }

    public String getOTP() {
        for (int i = 0; i < 10; i++) {
            try {
                return getLatestOTP();
            } catch (Exception e) {
                logger.warn("Failed to get OTP (attempt {}): {}", i + 1, e.getMessage());
            }
            waitSleep(5000);
        }
        return getLatestOTP();
    }

    private String getLatestOTP() {
        try (EmailConnection connection = new EmailConnection()) {
            // Search for recent messages
            Date searchTime = Date.from(Instant.now().minus(OTP_SEARCH_MINUTES, ChronoUnit.MINUTES));
            SearchTerm search = new AndTerm(
                    new SubjectTerm(OTP_SUBJECT),
                    new ReceivedDateTerm(ComparisonTerm.GE, searchTime)
            );

            Message[] messages = connection.folder.search(search);
            if (messages.length == 0) {
                throw new RuntimeException("No OTP messages found in last " + OTP_SEARCH_MINUTES + " minutes");
            }

            // Sort by date (newest first) and process
            Arrays.sort(messages, (m1, m2) -> {
                try {
                    return m2.getReceivedDate().compareTo(m1.getReceivedDate());
                } catch (MessagingException e) {
                    return 0;
                }
            });
            Date freshnessThreshold = Date.from(Instant.now().minus(OTP_FRESHNESS_MINUTES, ChronoUnit.MINUTES));

            for (Message msg : messages) {
                try {
                    if (msg.getReceivedDate().after(freshnessThreshold)) {
                        String otp = extractOTP(msg);
                        if (otp != null) {
                            logger.info("Found fresh OTP: {} (received: {})", otp, msg.getReceivedDate());
                            return otp;
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Error processing message: {}", e.getMessage());
                }
            }

            throw new RuntimeException("No fresh OTP found in recent messages");

        } catch (Exception e) {
            logger.error("Failed to retrieve OTP: {}", e.getMessage());
            throw new RuntimeException("Failed to retrieve OTP", e);
        }
    }

    private String extractOTP(Message message) throws Exception {
        String content = getMessageContent(message);
        if (content == null) return null;

        // Clean content
        String cleanContent = content.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ");

        // Try each pattern
        for (String pattern : OTP_PATTERNS) {
            Pattern regex = Pattern.compile(pattern);
            Matcher matcher = regex.matcher(cleanContent);
            if (matcher.find()) {
                return matcher.groupCount() > 0 ? matcher.group(1) : matcher.group();
            }
        }

        return null;
    }

    private String getMessageContent(Message message) throws Exception {
        Object content = message.getContent();
        if (content instanceof String) {
            return (String) content;
        } else if (content instanceof MimeMultipart) {
            return getTextFromMultipart((MimeMultipart) content);
        }
        return null;
    }

    private String getTextFromMultipart(MimeMultipart multipart) throws Exception {
        for (int i = 0; i < multipart.getCount(); i++) {
            BodyPart part = multipart.getBodyPart(i);
            if (part.isMimeType("text/plain") || part.isMimeType("text/html")) {
                return (String) part.getContent();
            }
        }
        return null;
    }

    /**
     * Simple email connection with auto-close
     */
    private class EmailConnection implements AutoCloseable {
        final Store store;
        final Folder folder;

        EmailConnection() throws Exception {
            this(false);
        }

        EmailConnection(boolean writeAccess) throws Exception {
            Properties props = new Properties();
            props.put("mail.imaps.host", "imap.gmail.com");
            props.put("mail.imaps.ssl.trust", "imap.gmail.com");
            props.put("mail.imaps.port", "993");
            props.put("mail.imaps.starttls.enable", "true");
            props.put("mail.imaps.connectiontimeout", "10000");
            props.put("mail.imaps.timeout", "10000");

            Session session = Session.getInstance(props);
            this.store = session.getStore("imaps");
            store.connect("imap.gmail.com", email, appPassword);

            this.folder = store.getFolder(OTP_FOLDER);
            folder.open(writeAccess ? Folder.READ_WRITE : Folder.READ_ONLY);
        }

        @Override
        public void close() {
            try {
                if (folder != null && folder.isOpen()) folder.close(false);
            } catch (Exception e) {
            }
            try {
                if (store != null && store.isConnected()) store.close();
            } catch (Exception e) {
            }
        }
    }
}

