// ============================================================================
// FILE : Validator.java
// ROLE : All input checks are here: mobile number, Gmail address and date text.
//        Every method is static, so it can be called directly, e.g. Validator.isValidGmail(text).
// KEY POINTS:
//   - Mobile: 10 digits after +880, first digit 1, second digit 3 to 9
//   - Email: small letters and digits only, ending with @gmail.com
//   - Today's date uses Bangladesh time (Asia/Dhaka)
// ============================================================================
package travelagency;

// Imports: LocalDate = a date, ZoneId = a time zone.
import java.time.LocalDate;
import java.time.ZoneId;

// All input checks are here: mobile, Gmail and date formatting.
public class Validator {
    // true if the character is 0 to 9.
    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // true if the character is a small letter a to z.
    private static boolean isLowerLetter(char c) {
        return c >= 'a' && c <= 'z';
    }

    // Keeps only digits. Removes a leading 880 (only if it is the country code) or 0.
    // The result is at most 10 digits, e.g. "1712345678".
    // ============================================================
    // LOGIC: Mobile number cleaning
    //   Keeps only digits, removes a leading 880 or 0, max 10 digits.
    //   So +8801712345678, 01712345678 and 1712-345678 all become 1712345678.
    // ============================================================
    public static String cleanMobile(String raw) {
        // STEP 1: remove everything that is not a digit ([^0-9] means "any character except 0-9").
        String s = raw.replaceAll("[^0-9]", "");
        // STEP 2: remove the country code 880, but only when it really is the country code
        // (the text started with + or it is longer than 10 digits).
        if (s.startsWith("880") && (s.length() > 10 || raw.trim().startsWith("+"))) s = s.substring(3);
        // STEP 3: remove the leading 0 (01712... becomes 1712...).
        if (s.startsWith("0")) s = s.substring(1);
        // STEP 4: only 10 digits are kept, extra digits are cut off.
        if (s.length() > 10) s = s.substring(0, 10);
        return s;
    }

    // Returns what is wrong with the number, or null if it is fine.
    // Rule: 10 digits after +880, first digit 1, second digit 3..9 (operators 013 - 019).
    // ============================================================
    // LOGIC: Mobile number validation
    //   Bangladesh rule: 10 digits after +880, 1st digit = 1, 2nd digit = 3..9 (operators 013-019).
    //   Returns an error message, or null when the number is valid.
    // ============================================================
    public static String mobileProblem(String digits) {
        // Rule 1: the box must not be empty.
        if (digits.isEmpty()) return "Enter your mobile number";
        // Rule 2: the first digit must be 1 (the number starts with 01).
        if (digits.charAt(0) != '1') return "A Bangladesh mobile number starts with 01";
        // Rule 3: the second digit must be 3 to 9 (operator codes 013 to 019).
        if (digits.length() >= 2 && (digits.charAt(1) < '3' || digits.charAt(1) > '9'))
            return "Operator code must be 013 - 019 (for example 017, 018, 019)";
        // Rule 4: exactly 10 digits are needed. Tell the person how many are still missing.
        int missing = 10 - digits.length();
        if (missing > 0) return missing + " more digit" + (missing == 1 ? "" : "s") + " needed";
        // null = no problem found, the number is valid.
        return null;
    }

    // The number as it is saved in the database, e.g. 01712345678
    public static String fullMobile(String digits) {
        return "0" + digits;
    }

    // Only small letters and numbers, then @gmail.com
    // ============================================================
    // LOGIC: Email validation
    //   Only small letters and numbers before @gmail.com. Must end with @gmail.com.
    // ============================================================
    public static boolean isValidGmail(String s) {
        // The email must end with @gmail.com.
        String ending = "@gmail.com";
        if (!s.endsWith(ending)) return false;
        // "name" = the part before @gmail.com. It must not be empty.
        String name = s.substring(0, s.length() - ending.length());
        if (name.isEmpty()) return false;
        // Every character of the name must be a small letter or a digit.
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!isLowerLetter(c) && !isDigit(c)) return false;
        }
        return true;
    }

    // ============================================================
    // LOGIC: Today's date (no past dates)
    //   Uses Bangladesh time (Asia/Dhaka). TripStep.submitTrip() rejects dates before today.
    // ============================================================
    public static LocalDate today() {
        return LocalDate.now(ZoneId.of("Asia/Dhaka"));
    }

    // 05-12-2026
    public static String formatDate(LocalDate d) {
        // %02d means at least 2 digits (a leading 0 is added), so day 5 is shown as 05.
        return String.format("%02d-%02d-%d", d.getDayOfMonth(), d.getMonthValue(), d.getYear());
    }
}
