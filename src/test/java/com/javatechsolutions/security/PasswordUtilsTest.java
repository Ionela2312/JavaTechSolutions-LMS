package com.javatechsolutions.security;

import com.javatechsolutions.lms.security.PasswordUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordUtilsTest {
    @Test
    void hashPassword_shouldGenerateHash() {
        String password = "Anna123";
        String hash = PasswordUtils.hashPassword(password);

        // Add assertions here
        assertNotNull(hash);
        assertNotEquals(password, hash);
        assertTrue(PasswordUtils.verifyPassword(password, hash));
    }
    @Test
    void verifyPassword_shouldReturnTrueForCorrectPassword() {
        String password = "Anna123";
        String hash = PasswordUtils.hashPassword(password);

        // Add assertion here
        assertTrue(PasswordUtils.verifyPassword(password, hash));
    }
    @Test
    void verifyPassword_shouldReturnFalseForWrongPassword() {
        String password = "Anna123";
        String hash = PasswordUtils.hashPassword(password);
        String wrongPassword = "Anna456";

        // Add assertion here
        assertFalse(PasswordUtils.verifyPassword(wrongPassword, hash));
    }
    @Test
    void hashPassword_shouldGenerateDifferentHashesForSamePassword() {
        String password = "Anna123";

        // Generate two hashes for the same password
        String hash1 = PasswordUtils.hashPassword(password);
        String hash2 = PasswordUtils.hashPassword(password);

        // Verify that the hashes are different
        assertNotEquals(hash1,hash2);
    }

    @Test
    void hashPassword_shouldThrowExceptionForNullPassword() {
        // Verify that a null password is rejected
        String password ="";
        assertThrows(IllegalArgumentException.class, () -> PasswordUtils.hashPassword(password));
    }
    @Test
    void hashPassword_shouldThrowExceptionForLongPassword() {
        String password = "a".repeat(73);

        assertThrows(IllegalArgumentException.class,
                () -> PasswordUtils.hashPassword(password));
    }
    @Test
    void verifyPassword_shouldReturnFalseForInvalidHash() {
        String password = "Anna123";
        String invalidHash = "invalidHash";

        assertFalse(PasswordUtils.verifyPassword(password, invalidHash));
    }
}

