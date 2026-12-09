package com.javatechsolutions.lms.security;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

public final class PasswordUtils {

    // Prevents instantiation of this utility class
    private PasswordUtils() {}

    public static String hashPassword(String password) {
        if(password==null || password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length>72){
            throw new IllegalArgumentException("Invalid password!");
        }
        // Generates a random salt with a cost factor of 12
        String salt=BCrypt.gensalt(12);
        // Generates and returns the secure password hash
        return BCrypt.hashpw(password, salt);
    }
    public static boolean verifyPassword(String password, String passwordHash) {
        // Validates the password and the stored hash
        if (password == null || password.isBlank() ||
                passwordHash == null || passwordHash.isBlank()||
                    password.getBytes(StandardCharsets.UTF_8).length>72) {
            return false;
        }

        // Verifies the password against the stored hash
        try {
            return BCrypt.checkpw(password, passwordHash);
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            // Returns false if the stored hash has an invalid format
            return false;
        }
    }
}
