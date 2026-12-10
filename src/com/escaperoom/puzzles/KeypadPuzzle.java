package com.escaperoom.puzzles;

/**
 * Validates alphanumeric or numeric passcode entries (case-insensitive, trimmed).
 */
public class KeypadPuzzle {
    private final String expectedCode;

    public KeypadPuzzle(String expectedCode) {
        this.expectedCode = expectedCode == null ? "" : expectedCode.trim().toUpperCase();
    }

    public String getExpectedCode() {
        return expectedCode;
    }

    public boolean verify(String attempt) {
        if (attempt == null) {
            return false;
        }
        return expectedCode.equals(attempt.trim().toUpperCase());
    }
}
