package com.example.zerocase.ui.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class AuthValidatorTest {

    @Test public void rejectsInvalidEmail() {
        assertEquals("Enter a valid email address.",
                AuthValidator.validate("agent-at-mail", "x", "x", false));
    }

    @Test public void loginOnlyNeedsNonEmptyPassword() {
        assertNull(AuthValidator.validate("agent@zerocase.dev", "x", null, false));
        assertEquals("Enter your password.",
                AuthValidator.validate("agent@zerocase.dev", "", null, false));
    }

    @Test public void registerRejectsShortPassword() {
        assertEquals("Password must contain 8 to 128 characters.",
                AuthValidator.validate("agent@zerocase.dev", "abc12", "abc12", true));
    }

    @Test public void registerRequiresLettersAndDigits() {
        assertEquals("Password must contain letters and numbers.",
                AuthValidator.validate("agent@zerocase.dev", "abcdefgh", "abcdefgh", true));
    }

    @Test public void registerRejectsMismatch() {
        assertEquals("Passwords do not match.",
                AuthValidator.validate("agent@zerocase.dev", "Secret123", "Secret124", true));
    }

    @Test public void registerAcceptsValidInput() {
        assertNull(AuthValidator.validate("  agent@zerocase.dev ", "Secret123", "Secret123", true));
    }
}