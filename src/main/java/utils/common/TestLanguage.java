package utils.common;

/**
 * Utility class to manage test language configuration
 * Controls whether tests run in English or Arabic mode
 */
public class TestLanguage {
    private static final String DEFAULT_LANGUAGE = "EN";

    /**
     * Gets the configured test language from system properties or config
     *
     * @return language code (EN or AR)
     */
    public static String getLanguage() {
        String systemLanguage = System.getProperty("test.language");
        if (systemLanguage != null && !systemLanguage.trim().isEmpty()) {
            return systemLanguage.toUpperCase();
        }
        return ConfigManager.getInstance().getProperty("test.language", DEFAULT_LANGUAGE).toUpperCase();
    }

    /**
     * Sets the test language programmatically
     *
     * @param language EN or AR
     */
    public static void setLanguage(String language) {
        System.setProperty("test.language", language.toUpperCase());
    }

    public static void setDefaultLanguage() {
        setLanguage(ConfigManager.getInstance().getProperty("test.language", DEFAULT_LANGUAGE).toUpperCase());
    }

    /**
     * Checks if current test language is Arabic
     *
     * @return true if Arabic, false otherwise
     */
    public static boolean isArabic() {
        return "AR".equals(getLanguage());
    }

    /**
     * Checks if current test language is English
     *
     * @return true if English, false otherwise
     */
    public static boolean isEnglish() {
        return "EN".equals(getLanguage());
    }
} 