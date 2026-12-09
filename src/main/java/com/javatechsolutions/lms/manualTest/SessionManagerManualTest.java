package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.manager.UserManager;
import com.javatechsolutions.lms.session.Session;
import com.javatechsolutions.lms.session.SessionManager;
import com.javatechsolutions.lms.exception.LMSException;

import java.sql.SQLException;

public class SessionManagerManualTest {

    public static void main(String[] args) {

        try {
            DatabaseSetup.initialize();
            UserManager.getInstance().initializeCache();

            SessionManager manager = SessionManager.getInstance();

            // Test successful login
            Session session = manager.login(
                    "anna.mueller@example.com",
                    "Anna123"
            );

            System.out.println("Login successful!");
            System.out.println("Session ID: " + session.getSessionId());
            System.out.println("User: " + session.getUser().getFirstName());
            System.out.println("Created at: " + session.getCreatedAt());
            System.out.println("Active sessions: "
                    + manager.getActiveSessions().size());

            // Test session activity
            manager.getSession(session.getSessionId());

            System.out.println("Last activity: "
                    + session.getLastActivity());

            // Test login with an invalid password
            try {
                manager.login("anna.mueller@example.com", "wrongPassword");
            } catch (LMSException e) {
                System.out.println("Invalid login rejected: "
                        + e.getMessage());
            }

            // Test logout
            manager.logout(session.getSessionId());

            System.out.println("Logout successful!");
            System.out.println("Active sessions: "
                    + manager.getActiveSessions().size());

            // Test access after logout
            try {
                manager.getSession(session.getSessionId());
            } catch (LMSException e) {
                System.out.println("Access rejected: " + e.getMessage());
            }

        } catch (SQLException | LMSException e) {
            System.err.println(e.getMessage());
        }
    }
}