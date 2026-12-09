package com.javatechsolutions.lms.backup;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.javatechsolutions.lms.database.DatabaseConnection;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class BackupManager {

    // Jackson object responsible for JSON serialization
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Database tables included in the backup
    private static final List<String> TABLES = List.of(
            "users",
            "courses",
            "lessons",
            "enrollments",
            "completed_lessons"
    );

    // Restore all records of a specific database table
    private void restoreTable(
            Connection conn,
            String table,
            List<Map<String, Object>> rows) throws SQLException {

        // Retrieve valid column names from the database
        Set<String> validColumns = new HashSet<>();

        try (PreparedStatement ps =
                     conn.prepareStatement("SELECT * FROM " + table);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData metadata = rs.getMetaData();

            for (int i = 1; i <= metadata.getColumnCount(); i++) {
                validColumns.add(metadata.getColumnName(i));
            }
        }

        for (Map<String, Object> row : rows) {

            // Validate column names before constructing the SQL statement
            if (row == null || !row.keySet().equals(validColumns)) {
                throw new SQLException("Invalid columns in table: " + table);
            }

            List<String> columns = new ArrayList<>(row.keySet());

            // Create the column names for the INSERT statement
            String columnNames = String.join(", ", columns);

            // Generate one placeholder for each column
            String placeholders = columns.stream()
                    .map(column -> "?")
                    .collect(Collectors.joining(", "));

            String sql = "INSERT INTO " + table
                    + " (" + columnNames + ")"
                    + " VALUES (" + placeholders + ")";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                // Bind each column value to its corresponding placeholder
                for (int i = 0; i < columns.size(); i++) {
                    ps.setObject(i + 1, row.get(columns.get(i)));
                }

                ps.executeUpdate();
            }
        }
    }

    // Export all database tables to a JSON backup file
    public void exportBackup(Path filePath)
            throws SQLException, IOException {

        // Store all tables and their corresponding records
        Map<String, List<Map<String, Object>>> backup =
                new LinkedHashMap<>();

        // Open a database connection
        try (Connection conn = DatabaseConnection.getConnection()) {

            // Start a transaction for a consistent database snapshot
            conn.setAutoCommit(false);

            // Iterate through all database tables
            for (String table : TABLES) {

                // Store all records of the current table
                List<Map<String, Object>> rows = new ArrayList<>();

                // Retrieve all records from the current table
                String sql = "SELECT * FROM " + table;

                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    // Retrieve information about the table columns
                    ResultSetMetaData metadata = rs.getMetaData();

                    int columnCount = metadata.getColumnCount();

                    // Iterate through all database records
                    while (rs.next()) {

                        // Store column names and their corresponding values
                        Map<String, Object> row = new LinkedHashMap<>();

                        for (int i = 1; i <= columnCount; i++) {

                            row.put(metadata.getColumnName(i),
                                    rs.getObject(i));
                        }

                        // Add the record to the table data
                        rows.add(row);
                    }
                }

                // Add the table and its records to the backup
                backup.put(table, rows);
            }

            conn.commit();
        }

        // Write the backup data to a formatted JSON file
        objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(filePath.toFile(), backup);
    }

    // Restore all database records from a JSON backup
    public void restoreBackup(Path filePath)
            throws SQLException, IOException {

        // Read the JSON backup file
        Map<String, List<Map<String, Object>>> backup =
                objectMapper.readValue(
                        filePath.toFile(),
                        new TypeReference<>() {}
                );

        // Validate the backup structure
        if (backup == null || !backup.keySet().equals(Set.copyOf(TABLES))) {
            throw new IOException("Invalid backup structure.");
        }

        for (String table : TABLES) {
            if (backup.get(table) == null) {
                throw new IOException("Missing table data: " + table);
            }
        }

        try (Connection conn = DatabaseConnection.getConnection()) {

            // Start a database transaction
            conn.setAutoCommit(false);

            try {
                // Delete existing records in reverse dependency order
                for (String table : TABLES.reversed()) {

                    String sql = "DELETE FROM " + table;

                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.executeUpdate();
                    }
                }

                // Restore records in the correct dependency order
                for (String table : TABLES) {
                    restoreTable(conn, table, backup.get(table));
                }

                // Commit all changes
                conn.commit();

            } catch (SQLException | RuntimeException e) {

                // Restore the previous database state if an error occurs
                conn.rollback();

                throw e;
            }
        }
    }


}
