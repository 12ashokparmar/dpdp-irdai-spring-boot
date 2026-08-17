package com.compliance.dpdpirdai.crypto;

/**
 * Masking helpers for values that must never appear in full in logs, dashboards, or
 * support tooling. These return display strings only — they are not a substitute for
 * encryption at rest.
 */
public final class PiiMaskingUtil {

    private PiiMaskingUtil() {
    }

    public static String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }
        String[] parts = email.split("@", 2);
        String local = parts[0];
        String masked = local.length() <= 2
                ? "*".repeat(local.length())
                : local.charAt(0) + "*".repeat(local.length() - 2) + local.charAt(local.length() - 1);
        return masked + "@" + parts[1];
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) {
            return "****";
        }
        return "*".repeat(phone.length() - 4) + phone.substring(phone.length() - 4);
    }

    public static String maskPan(String pan) {
        if (pan == null || pan.length() != 10) {
            return "**********";
        }
        return pan.substring(0, 2) + "****" + pan.substring(6);
    }

    public static String maskAadhaar(String aadhaar) {
        if (aadhaar == null) {
            return null;
        }
        String digits = aadhaar.replaceAll("\\s", "");
        if (digits.length() != 12) {
            return "*".repeat(digits.length());
        }
        return "XXXX-XXXX-" + digits.substring(8);
    }

    public static String maskPolicyNumber(String policyNumber) {
        if (policyNumber == null || policyNumber.length() <= 4) {
            return "****";
        }
        return "*".repeat(policyNumber.length() - 4) + policyNumber.substring(policyNumber.length() - 4);
    }

    /** Generic fallback: masks everything except the last {@code visibleSuffixChars} characters. */
    public static String maskGeneric(String value, int visibleSuffixChars) {
        if (value == null) {
            return null;
        }
        if (value.length() <= visibleSuffixChars) {
            return "*".repeat(value.length());
        }
        return "*".repeat(value.length() - visibleSuffixChars) + value.substring(value.length() - visibleSuffixChars);
    }
}
