package com.yandelaroli.rpgsolo.core.narrative;

final class NarrativeValidation {
    private NarrativeValidation() {}

    static String requireIdentifier(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
