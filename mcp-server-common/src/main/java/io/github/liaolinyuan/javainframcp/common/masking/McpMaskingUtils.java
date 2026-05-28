package io.github.liaolinyuan.javainframcp.common.masking;

import java.util.regex.Pattern;

/**
 * Utility methods for data masking.
 */
public final class McpMaskingUtils {

    private McpMaskingUtils() {
    }

    /**
     * Mask phone number: 138****1234
     */
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) {
            return "******";
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * Mask email: ab***@example.com
     */
    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***@***";
        }
        int atIndex = email.indexOf('@');
        String local = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        if (local.length() <= 2) {
            return "***" + domain;
        }
        return local.substring(0, 2) + "***" + domain;
    }

    /**
     * Mask ID card: 110101********1234
     */
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) {
            return "****************";
        }
        return idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4);
    }

    /**
     * Mask credit card: **** **** **** 1234
     */
    public static String maskCreditCard(String cardNumber) {
        if (cardNumber == null) {
            return "**** **** **** ****";
        }
        String digits = cardNumber.replaceAll("\\s", "");
        if (digits.length() < 4) {
            return "**** **** **** ****";
        }
        return "**** **** **** " + digits.substring(digits.length() - 4);
    }

    /**
     * Fully mask a sensitive value.
     */
    public static String maskFully(String value) {
        return "******";
    }

    /**
     * Regex pattern for phone numbers.
     */
    public static final Pattern PHONE_PATTERN = Pattern.compile("1[3-9]\\d{9}");

    /**
     * Regex pattern for email addresses.
     */
    public static final Pattern EMAIL_PATTERN = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    /**
     * Regex pattern for Chinese ID card numbers.
     */
    public static final Pattern ID_CARD_PATTERN = Pattern.compile("\\d{17}[\\dXx]");

    /**
     * Regex pattern for credit card numbers.
     */
    public static final Pattern CREDIT_CARD_PATTERN = Pattern.compile("\\d{13,19}");
}
