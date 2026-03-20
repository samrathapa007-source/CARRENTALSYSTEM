package util;

import java.time.LocalDate;
import java.util.regex.Pattern;

public final class InputValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s]{7,20}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{4,30}$");

    private InputValidator() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isEmail(String value) {
        return isNotBlank(value) && EMAIL_PATTERN.matcher(value).matches();
    }

    public static boolean isPhone(String value) {
        return isNotBlank(value) && PHONE_PATTERN.matcher(value).matches();
    }

    public static boolean isUsername(String value) {
        return isNotBlank(value) && USERNAME_PATTERN.matcher(value).matches();
    }

    public static boolean isStrongPassword(String value) {
        return isNotBlank(value) && value.length() >= 6;
    }

    public static boolean isPositiveNumber(String value) {
        if (!isNotBlank(value)) {
            return false;
        }
        try {
            return Double.parseDouble(value) >= 0;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    public static boolean isDateRangeValid(LocalDate startDate, LocalDate endDate) {
        return startDate != null && endDate != null && !endDate.isBefore(startDate);
    }
}
