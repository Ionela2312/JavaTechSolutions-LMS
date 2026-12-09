package com.javatechsolutions.lms.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class DatabaseConnection {

    private DatabaseConnection() {}

    /**
     * Determines the database location in the user's
     * local application data directory.
     */
    public static Path getDatabasePath() {

        // Retrieve the Windows local application data directory
        String appData = System.getenv("LOCALAPPDATA");

        // Use the user's home directory as a fallback
        if (appData == null || appData.isBlank()) {
            appData = System.getProperty("user.home");
        }

        // Define the application-specific database location
        return Path.of(
                appData,
                "JavaTechSolutions",
                "LMS",
                "lms.db"
        );
    }

    /**
     * Creates, configures and returns a new database connection.
     */
    public static Connection getConnection() throws SQLException {

        // Retrieve the database file path
        Path databasePath = getDatabasePath();

        try {

            // Create the application directory if it does not exist
            Files.createDirectories(databasePath.getParent());

        } catch (IOException e) {

            throw new SQLException(
                    "Failed to create the database directory.", e);
        }

        // Build the SQLite connection URL
        String url = "jdbc:sqlite:" + databasePath.toAbsolutePath();

        // Open a new database connection
        Connection conn = DriverManager.getConnection(url);

        // Create a Statement that is automatically closed after use
        try (Statement stmt = conn.createStatement()) {

            // Enable foreign key constraints
            stmt.execute("PRAGMA foreign_keys = ON");

        } catch (SQLException e) {

            // Close the connection if configuration fails
            try {

                conn.close();

            } catch (SQLException closeException) {

                // Preserve the original exception
                e.addSuppressed(closeException);
            }

            throw e;
        }

        // Return the open and configured connection
        return conn;
    }
}