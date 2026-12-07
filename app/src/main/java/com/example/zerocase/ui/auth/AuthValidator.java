package com.example.zerocase.ui.auth;

import java.util.regex.Pattern;

/**
 * Pure-Java input validation for the login/register form.
 * Client-side validation = user experience, NOT security (the server enforces its own rules).
 */
public final class AuthValidator {

    // Own regex instead of android.util.Patterns so it runs in JVM unit tests
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    static final int MIN_PASSWORD = 8;
    static final int MAX_PASSWORD = 128;

    private AuthValidator() { }

    /** @return an error message, or null if the input is valid. */
    public static String validate(String email, String password, String confirm, boolean register) {
        String e = email == null ? "" : email.trim();
        String p = password == null ? "" : password;

        if (!EMAIL.matcher(e).matches()) {
            return "Enter a valid email address.";
        }
        if (!register) {
            return p.isEmpty() ? "Enter your password." : null;
        }
        if (p.length() < MIN_PASSWORD || p.length() > MAX_PASSWORD) {
            return "Password must contain 8 to 128 characters.";
        }
        if (!p.matches(".*[A-Za-z].*") || !p.matches(".*\\d.*")) {
            return "Password must contain letters and numbers.";
        }
        if (!p.equals(confirm)) {
            return "Passwords do not match.";
        }
        return null;
    }
}