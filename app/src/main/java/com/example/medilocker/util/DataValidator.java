package com.example.medilocker.util;

import android.text.TextUtils;
import android.util.Patterns;
import com.example.medilocker.nfc.EmergencyData;
import java.util.Arrays;
import java.util.List;

public class DataValidator {

    private static final List<String> BLOOD_GROUPS = Arrays.asList(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

    public static class ValidationResult {
        public final boolean isValid;
        public final String message;

        public ValidationResult(boolean isValid, String message) {
            this.isValid = isValid;
            this.message = message;
        }
    }

    public static ValidationResult validateEmergencyData(EmergencyData data) {
        if (data == null) return new ValidationResult(false, "No data provided");

        ValidationResult nameRes = validateName(data.getName());
        if (!nameRes.isValid) return nameRes;

        if (data.getAge() < 1 || data.getAge() > 120) {
            return new ValidationResult(false, "Age must be between 1 and 120");
        }

        if (!validateBloodGroup(data.getBloodGroup())) {
            return new ValidationResult(false, "Invalid blood group selected");
        }

        ValidationResult contactNameRes = validateName(data.getEmergencyContactName());
        if (!contactNameRes.isValid) return new ValidationResult(false, "Emergency contact name: " + contactNameRes.message);

        if (!validatePhone(data.getEmergencyContactPhone())) {
            return new ValidationResult(false, "Invalid emergency contact phone number");
        }

        if (data.getAllergies() != null && data.getAllergies().length() > 200) {
            return new ValidationResult(false, "Allergies info too long (max 200 chars)");
        }

        if (data.getRecentOperation() != null && data.getRecentOperation().length() > 200) {
            return new ValidationResult(false, "Recent operation info too long (max 200 chars)");
        }

        return new ValidationResult(true, "Valid");
    }

    public static ValidationResult validateName(String name) {
        if (TextUtils.isEmpty(name)) return new ValidationResult(false, "Name is required");
        String trimmed = name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 50) {
            return new ValidationResult(false, "Name must be between 2 and 50 characters");
        }
        if (!trimmed.matches("^[a-zA-Z\\s]+$")) {
            return new ValidationResult(false, "Name should only contain letters and spaces");
        }
        return new ValidationResult(true, "Valid");
    }

    public static boolean validateBloodGroup(String bloodGroup) {
        return bloodGroup != null && BLOOD_GROUPS.contains(bloodGroup.toUpperCase());
    }

    public static boolean validatePhone(String phone) {
        return !TextUtils.isEmpty(phone) && Patterns.PHONE.matcher(phone).matches();
    }

    /**
     * Sanitizes input to prevent code injection by removing HTML/script tags
     */
    public static String sanitizeInput(String input) {
        if (input == null) return null;
        // Remove HTML tags
        String sanitized = input.replaceAll("<[^>]*>", "");
        // Basic protection against common script injections
        sanitized = sanitized.replaceAll("(?i)javascript:", "");
        sanitized = sanitized.replaceAll("(?i)onload=", "");
        return sanitized.trim();
    }
}
