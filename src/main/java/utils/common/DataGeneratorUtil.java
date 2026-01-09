package utils.common;

import org.slf4j.Logger;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Utility class for generating random test data
 * Provides methods for creating various types of test data like names, emails, phones, etc.
 */
public class DataGeneratorUtil {
    private static final Logger log = LoggerUtils.getLogger(DataGeneratorUtil.class);
    private static final Random random = new SecureRandom();
    private static final String ALPHA_UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALPHA_LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()_-+=<>?";
    private static final String ALL_CHARS = ALPHA_UPPER + ALPHA_LOWER + DIGITS + SPECIAL_CHARS;

    private static final String[] FIRST_NAMES = {
            "James", "Mary", "John", "Patricia", "Robert", "Jennifer", "Michael", "Linda",
            "William", "Elizabeth", "David", "Barbara", "Richard", "Susan", "Joseph", "Jessica",
            "Thomas", "Sarah", "Charles", "Karen", "Christopher", "Nancy", "Daniel", "Lisa",
            "Matthew", "Margaret", "Anthony", "Betty", "Mark", "Sandra", "Donald", "Ashley",
            "Steven", "Emily", "Paul", "Donna", "Andrew", "Michelle", "Joshua", "Carol",
            "Kenneth", "Amanda", "Kevin", "Melissa", "Brian", "Deborah", "George", "Stephanie"
    };

    private static final String[] LAST_NAMES = {
            "Smith", "Johnson", "Williams", "Jones", "Brown", "Davis", "Miller", "Wilson",
            "Moore", "Taylor", "Anderson", "Thomas", "Jackson", "White", "Harris", "Martin",
            "Thompson", "Garcia", "Martinez", "Robinson", "Clark", "Rodriguez", "Lewis", "Lee",
            "Walker", "Hall", "Allen", "Young", "Hernandez", "King", "Wright", "Lopez",
            "Hill", "Scott", "Green", "Adams", "Baker", "Gonzalez", "Nelson", "Carter",
            "Mitchell", "Perez", "Roberts", "Turner", "Phillips", "Campbell", "Parker", "Evans"
    };
    private static final String[] ARABIC_FIRST_NAMES = {
            "أحمد", "محمد", "علي", "محمود", "مصطفى", "سامر", "فايز", "مجدى", "نور", "يوسف" ,"مراد"
    };
    private static final String[] ARABIC_Second_NAMES = {
            "سليم", "حسانين", "وليد", "الطهطاوي", "عباس", "مهران", "جمعة", "إبراهيم", "رمزى", "حسين" , "عزيز"
    };
    private static final String[] ARABIC_Third_NAMES = {
            "رشاد", "مجاهد", "مهند", "اسامة", "فادى", "بلال", "حسام", "حسام", "ناجى", "صبرى"
    };
    private static final String[] ARABIC_LAST_NAMES = {
            "عبدالله", "حسن", "سليمان", "الطهطاوي", "خالد", "السيد", "عبدالرحمن", "إبراهيم", "الشافعي", "رمضان"
    };

    private static final String[] EMAIL_DOMAINS = {
            "gmail.com", "yahoo.com", "hotmail.com", "outlook.com", "icloud.com",
            "aol.com", "protonmail.com", "example.com", "test.com", "company.com"
    };

    private static final String[] STREET_NAMES = {
            "Main", "Park", "Oak", "Pine", "Maple", "Cedar", "Elm", "View", "Washington",
            "Lake", "Hill", "Forest", "River", "Spring", "North", "South", "East", "West",
            "Center", "Church", "School", "Mill", "Broad", "High", "Market", "Court"
    };

    private static final String[] STREET_TYPES = {
            "Street", "Avenue", "Boulevard", "Drive", "Lane", "Road", "Place", "Way",
            "Court", "Circle", "Terrace", "Highway", "Parkway", "Trail", "Path"
    };

    private static final String[] CITIES = {
            "New York", "Los Angeles", "Chicago", "Houston", "Phoenix", "Philadelphia",
            "San Antonio", "San Diego", "Dallas", "San Jose", "Austin", "Jacksonville",
            "Fort Worth", "Columbus", "San Francisco", "Charlotte", "Indianapolis", "Seattle",
            "Denver", "Boston", "Portland", "Las Vegas", "Nashville", "Oklahoma City", "Detroit"
    };

    private static final String[] STATES = {
            "AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA", "HI", "ID", "IL", "IN",
            "IA", "KS", "KY", "LA", "ME", "MD", "MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV",
            "NH", "NJ", "NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC", "SD", "TN",
            "TX", "UT", "VT", "VA", "WA", "WV", "WI", "WY"
    };

    private DataGeneratorUtil() {
        // Utility class, no instantiation
    }

    /**
     * Generate a random string of specified length
     *
     * @param length Length of the string
     * @return Random string
     */
    public static String randomString(int length) {
        return random.ints(length, 0, ALL_CHARS.length())
                .mapToObj(ALL_CHARS::charAt)
                .map(Object::toString)
                .collect(Collectors.joining());
    }


    /**
     * Generate a random string of specified length with certain character types
     *
     * @param length         Length of the string
     * @param includeUpper   Include uppercase letters
     * @param includeLower   Include lowercase letters
     * @param includeDigits  Include digits
     * @param includeSpecial Include special characters
     * @return Random string with specified character types
     */
    public static String randomString(int length, boolean includeUpper, boolean includeLower,
                                      boolean includeDigits, boolean includeSpecial) {
        StringBuilder allowedChars = new StringBuilder();

        if (includeUpper) allowedChars.append(ALPHA_UPPER);
        if (includeLower) allowedChars.append(ALPHA_LOWER);
        if (includeDigits) allowedChars.append(DIGITS);
        if (includeSpecial) allowedChars.append(SPECIAL_CHARS);

        if (allowedChars.length() == 0) {
            throw new IllegalArgumentException("At least one character type must be included");
        }

        String chars = allowedChars.toString();
        return random.ints(length, 0, chars.length())
                .mapToObj(chars::charAt)
                .map(Object::toString)
                .collect(Collectors.joining());
    }

    /**
     * Generate a random alphanumeric string of specified length
     *
     * @param length Length of the string
     * @return Random alphanumeric string
     */
    public static String randomAlphanumeric(int length) {
        return randomString(length, true, true, true, false);
    }

    /**
     * Generate a random alphabetic string of specified length
     *
     * @param length Length of the string
     * @return Random alphabetic string
     */
    public static String randomAlphabetic(int length) {
        return randomString(length, true, true, false, false);
    }

    /**
     * Generate a random numeric string of specified length
     *
     * @param length Length of the string
     * @return Random numeric string
     */
    public static String randomNumeric(int length) {
        return randomString(length, false, false, true, false);
    }

    /**
     * Generate a random integer within a specified range
     *
     * @param min Minimum value (inclusive)
     * @param max Maximum value (exclusive)
     * @return Random integer
     */
    public static int randomInt(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max);
    }

    /**
     * Generate a random long within a specified range
     *
     * @param min Minimum value (inclusive)
     * @param max Maximum value (exclusive)
     * @return Random long
     */
    public static long randomLong(long min, long max) {
        return ThreadLocalRandom.current().nextLong(min, max);
    }

    /**
     * Generate a random double within a specified range
     *
     * @param min Minimum value (inclusive)
     * @param max Maximum value (exclusive)
     * @return Random double
     */
    public static double randomDouble(double min, double max) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    /**
     * Generate a random boolean
     *
     * @return Random boolean
     */
    public static boolean randomBoolean() {
        return random.nextBoolean();
    }

    /**
     * Generate a random UUID
     *
     * @return Random UUID
     */
    public static String randomUuid() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generate a random email address
     *
     * @return Random email address
     */
    public static String randomEmail() {
        String username = randomAlphanumeric(8).toLowerCase();
        String domain = randomAlphabetic(5).toLowerCase() + "." + randomAlphabetic(3).toLowerCase();
        return username + "@" + domain;
    }

    /**
     * Generate a random phone number
     *
     * @return Random phone number
     */
    public static String randomPhoneNumber() {
        return "+" + randomNumeric(2) + randomNumeric(3) + randomNumeric(7);
    }
    public static String randomMobileNumber() {
        String[] prefixes = {"010", "011", "012", "015"};
        String prefix = prefixes[new java.util.Random().nextInt(prefixes.length)];
        StringBuilder number = new StringBuilder(prefix);
        for (int i = 0; i < 8; i++) {
            number.append(new java.util.Random().nextInt(10));
        }
        return number.toString();
    }

    /**
     * Generate a random date within a specified range
     *
     * @param startInclusive Start date (inclusive)
     * @param endExclusive   End date (exclusive)
     * @return Random date
     */
    public static LocalDate randomDate(LocalDate startInclusive, LocalDate endExclusive) {
        long startEpochDay = startInclusive.toEpochDay();
        long endEpochDay = endExclusive.toEpochDay();
        long randomDay = ThreadLocalRandom.current().nextLong(startEpochDay, endEpochDay);
        return LocalDate.ofEpochDay(randomDay);
    }

    /**
     * Generate a random date within the past specified number of days
     *
     * @param days Number of days in the past
     * @return Random date within the past specified days
     */
    public static LocalDate randomPastDate(int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        return randomDate(startDate, endDate);
    }

    /**
     * Generate a random date within the future specified number of days
     *
     * @param days Number of days in the future
     * @return Random date within the future specified days
     */
    public static LocalDate randomFutureDate(int days) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        return randomDate(startDate, endDate);
    }

    /**
     * Generate a random datetime within a specified range
     *
     * @param startInclusive Start datetime (inclusive)
     * @param endExclusive   End datetime (exclusive)
     * @return Random datetime
     */
    public static LocalDateTime randomDateTime(LocalDateTime startInclusive, LocalDateTime endExclusive) {
        long startEpochSecond = startInclusive.atZone(ZoneId.systemDefault()).toEpochSecond();
        long endEpochSecond = endExclusive.atZone(ZoneId.systemDefault()).toEpochSecond();
        long randomSecond = ThreadLocalRandom.current().nextLong(startEpochSecond, endEpochSecond);
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(randomSecond), ZoneId.systemDefault());
    }

    /**
     * Generate a random item from a list
     *
     * @param items List of items
     * @param <T>   Type of items
     * @return Random item from the list
     */
    public static <T> T randomItem(List<T> items) {
        return items.get(random.nextInt(items.size()));
    }



    /**
     * Generate a random NID
     */

    public static class NIDGenerator {

        // Generate valid Egyptian National ID
        public static String generateEgyptianNID() {
            Random random = new Random();

            // Generate a random birth year between 1963 and 2005
            int year = 1963 + random.nextInt(43); // 1963 to 2005 inclusive

            // Determine century based on year
            int century = (year >= 2000) ? 3 : 2; // 3 for 2000s, 2 for 1900s

            int month = 1 + random.nextInt(12); // Month between 01 and 12
            int day = 1 + random.nextInt(28);   // Day between 01 and 28 (safe for all months)

            // Egyptian governorate codes (valid ones)
            String[] govCodes = {
                    "01", "02", "03", "04", "11", "12", "13", "14", "15", "16", "17", "18", "19",
                    "21", "22", "23", "24", "25", "26", "27", "28", "29", "31", "32", "33", "34", "35", "88"
            };

            // Random governorate code
            String govCode = govCodes[random.nextInt(govCodes.length)];

            // Gender digit
            int genderDigit = 1 + random.nextInt(9); // 1-9 random digit

            // Generate a 3-digit random serial number
            int serial = 100 + random.nextInt(900); // 100 to 999

            // Build the NID without the check digit
            String nidWithoutCheckDigit = String.format("%d%02d%02d%02d%s%03d%d",
                    century, year % 100, month, day, govCode, serial, genderDigit);

            // Add check digit
            int checkDigit = calculateCheckDigit(nidWithoutCheckDigit);

            return nidWithoutCheckDigit + checkDigit;
        }

        /**
         * Calculates the check digit for the 13-digit NID prefix.
         */
        private static int calculateCheckDigit(String nidWithoutCheckDigit) {
            int[] weights = {2, 7, 6, 5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
            int sum = 0;

            // Loop over the 13 digits and multiply by the weight
            for (int i = 0; i < nidWithoutCheckDigit.length(); i++) {
                sum += Character.getNumericValue(nidWithoutCheckDigit.charAt(i)) * weights[i];
            }

            int remainder = sum % 11;
            int checkDigit = 11 - remainder;

            // Final check digit rules
            if (checkDigit == 10) {
                return 0;
            } else if (checkDigit == 11) {
                return 1;
            } else {
                return checkDigit;
            }

        }

    }
    /**
     * Generate a random item from an array
     *
     * @param items Array of items
     * @param <T>   Type of items
     * @return Random item from the array
     */
    public static <T> T randomItem(T[] items) {
        return items[random.nextInt(items.length)];
    }

    /**
     * Generate a random subset of a list
     *
     * @param items List of items
     * @param count Number of items to select
     * @param <T>   Type of items
     * @return Random subset of the list
     */
    public static <T> List<T> randomSubset(List<T> items, int count) {
        if (count > items.size()) {
            throw new IllegalArgumentException("Count cannot be greater than the list size");
        }

        List<T> copy = new ArrayList<>(items);
        List<T> result = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            int index = random.nextInt(copy.size());
            result.add(copy.remove(index));
        }

        return result;
    }

    /**
     * Generate a random IP address
     *
     * @return Random IP address
     */
    public static String randomIpAddress() {
        return randomInt(1, 255) + "." +
                randomInt(0, 255) + "." +
                randomInt(0, 255) + "." +
                randomInt(1, 255);
    }

    /**
     * Generate a random URL
     *
     * @return Random URL
     */
    public static String randomUrl() {
        String protocol = randomBoolean() ? "http" : "https";
        String domain = randomAlphabetic(8).toLowerCase() + "." +
                randomItem(new String[]{"com", "org", "net", "io"});
        return protocol + "://" + domain;
    }

    /**
     * Generate a random username
     *
     * @return Random username
     */
    public static String randomUsername() {
        return randomItem(new String[]{"user", "test", "qa", "dev", "admin"}) +
                "_" + randomAlphanumeric(5).toLowerCase();
    }

    /**
     * Generate a random strong password
     *
     * @return Random strong password
     */
    public static String randomPassword() {
        // Ensure at least one character of each type
        String upper = randomString(1, true, false, false, false);
        String lower = randomString(1, false, true, false, false);
        String digit = randomString(1, false, false, true, false);
        String special = randomString(1, false, false, false, true);

        // Add random characters
        String remaining = randomString(6, true, true, true, true);

        String password = upper + lower + digit + special + remaining;

        // Shuffle the string
        char[] chars = password.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            int j = random.nextInt(chars.length);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }

        return new String(chars);
    }

    /**
     * Generate a random first name
     *
     * @return A random first name
     */
    public static String randomFirstName() {
        return "Test_" + FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
    }

    /**
     * Generate a random last name
     *
     * @return A random last name
     */
    public static String randomLastName() {
        return LAST_NAMES[random.nextInt(LAST_NAMES.length)];
    }

    /**
     * Generate a random full name
     *
     * @return A random full name
     */
    public static String randomFullName() {
        return randomFirstName() + " " + randomLastName();
    }

    /**
     * Generate a random email address with a specific domain
     *
     * @param domain The domain to use
     * @return A random email address with the specified domain
     */
    public static String randomEmail(String domain) {
        String username = randomAlphanumeric(8).toLowerCase();
        return "Test_" + username + "@" + domain;
    }

    /**
     * Generate a random email address based on a person's name
     *
     * @param firstName The first name
     * @param lastName  The last name
     * @return A random email address based on the person's name
     */
    public static String randomNameBasedEmail(String firstName, String lastName) {
        String username = (firstName + "." + lastName).toLowerCase();
        String domain = EMAIL_DOMAINS[random.nextInt(EMAIL_DOMAINS.length)];
        return username + "@" + domain;
    }

    /**
     * Generate a random KSA (Saudi Arabia) phone number
     *
     * @return A random Saudi phone number in local format 05XXXXXXXX
     */
    public static String randomKSAPhoneNumber() {
        String[] prefixes = {"50", "51", "53", "54", "55", "56", "57", "58", "59"};
        String prefix = prefixes[random.nextInt(prefixes.length)];
        String remaining = randomNumeric(7);
        return "+9665" + prefix.substring(1) + remaining;
    }

    /**
     * Generate a random international phone number
     *
     * @param countryCode The country code (e.g., "+1", "+44")
     * @return A random international phone number
     */
    public static String randomInternationalPhoneNumber(String countryCode) {
        return countryCode + " " + randomNumeric(10);
    }

    /**
     * Generate a random street address
     *
     * @return A random street address
     */
    public static String randomStreetAddress() {
        int houseNumber = random.nextInt(999) + 1;
        String streetName = STREET_NAMES[random.nextInt(STREET_NAMES.length)];
        String streetType = STREET_TYPES[random.nextInt(STREET_TYPES.length)];
        return houseNumber + " " + streetName + " " + streetType;
    }

    /**
     * Generate a random city
     *
     * @return A random city
     */
    public static String randomCity() {
        return CITIES[random.nextInt(CITIES.length)];
    }

    /**
     * Generate a random US state code
     *
     * @return A random US state code
     */
    public static String randomState() {
        return STATES[random.nextInt(STATES.length)];
    }

    /**
     * Generate a random US ZIP code
     *
     * @return A random US ZIP code
     */
    public static String randomZipCode() {
        return randomNumeric(5);
    }

    /**
     * Generate a random US ZIP+4 code
     *
     * @return A random US ZIP+4 code
     */
    public static String randomZipPlusFour() {
        return randomNumeric(5) + "-" + randomNumeric(4);
    }

    public static String generateTaxCardNumber(){
        StringBuilder number = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 9; i++) {
            int digit = random.nextInt(10); // generates digit from 0 to 9
            number.append(digit);
        }
        return number.toString();

    }

    public static String generateRandomIban(){
        StringBuilder iban = new StringBuilder("EG");
        Random random = new Random();

        for (int i = 0; i < 27; i++) {
            int digit = random.nextInt(10); // generates digit from 0 to 9
            iban.append(digit);
        }
        return iban.toString();
    }
    public static String generateRandomNumbers(){
        StringBuilder number = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < 10; i++) {
            int digit = random.nextInt(10); // generates digit from 0 to 9
            number.append(digit);
        }
        return number.toString();
    }
    /**
     * Calculates the expected birth date from a national ID number.
     * <p>
     * The method extracts the century based on the first digit (2 for 1900s, 3 for 2000s)
     * and then parses the year, month, and day from the subsequent digits.
     * </p>
     *
     * @param id The national ID string (e.g., "2770907...")
     * @return A formatted birth date string in the format "dd/MM/yyyy"
     */
    public static String calculateExpectedBirthDate(String id) {
        String century = (id.startsWith("2")) ? "19" : "20";
        String year = century + id.substring(1, 3);
        String month = id.substring(3, 5);
        String day = id.substring(5, 7);
        return day + "/" + month + "/" + year;
    }

    public static String randomARABIC_FIRST_NAMES() {
        return ARABIC_FIRST_NAMES[random.nextInt(ARABIC_FIRST_NAMES.length)];
    }
    public static String randomARABIC_SECOND_NAMES() {
        return ARABIC_Second_NAMES[random.nextInt(ARABIC_Second_NAMES.length)];
    }
    public static String randomARABIC_THIRD_NAMES() {
        return ARABIC_Third_NAMES[random.nextInt(ARABIC_Third_NAMES.length)];
    }
    public static String randomARABIC_LAST_NAMES() {
        return ARABIC_LAST_NAMES[random.nextInt(ARABIC_LAST_NAMES.length)];
    }

} 