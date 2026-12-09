package com.javatechsolutions.lms.dao;

import com.javatechsolutions.lms.database.DatabaseConnection;
import com.javatechsolutions.lms.model.Lesson;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteLessonDAO implements LessonDAO{

    // Shared insertion logic to avoid code duplication
    private void insertLesson(Lesson lesson, int courseId,
                              int fifthParameter, String sql)
            throws SQLException {

        // Validate the lesson object
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson cannot be null.");
        }

        // Ensure that the lesson does not already have an ID
        if (lesson.getId() != 0) {
            throw new IllegalArgumentException("Lesson already has an ID.");
        }

        // Validate the course ID
        if (courseId <= 0) {
            throw new IllegalArgumentException("Invalid course ID.");
        }

        // Open the connection and create a PreparedStatement
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            // Set the lesson attributes
            ps.setString(1, lesson.getTitle());
            ps.setString(2, lesson.getDescription());
            ps.setString(3, lesson.getContent());

            // Associate the lesson with a course
            ps.setInt(4, courseId);

            // Set the position or the course ID for the subquery
            ps.setInt(5, fifthParameter);

            // Execute the INSERT statement
            ps.executeUpdate();

            // Retrieve the generated lesson ID
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    lesson.setId(keys.getInt(1));
                } else {
                    throw new SQLException(
                            "Failed to retrieve generated lesson ID.");
                }
            }
        }
    }

    @Override
    public void saveLesson(Lesson lesson, int courseId, int position)
            throws SQLException {

        // Validate the lesson position
        if (position <= 0) {
            throw new IllegalArgumentException("Invalid lesson position.");
        }

        String sql = """
        INSERT INTO lessons
        (title, description, content, course_id, position)
        VALUES (?, ?, ?, ?, ?)
        """;

        // Delegate the insertion to the shared method
        insertLesson(lesson, courseId, position, sql);
    }

    @Override
    public void saveLessonAtEnd(Lesson lesson, int courseId)
            throws SQLException {

        // Automatically calculate the next available lesson position
        String sql = """
        INSERT INTO lessons
        (title, description, content, course_id, position)
        VALUES (?, ?, ?, ?,
            (SELECT COALESCE(MAX(position), 0) + 1
             FROM lessons
             WHERE course_id = ?))
        """;

        // The fifth parameter represents the course ID
        insertLesson(lesson, courseId, courseId, sql);
    }

    @Override
    public void deleteLesson(int id) throws SQLException {

        // Validate the lesson ID
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid lesson ID.");
        }

        // Define the SQL DELETE statement
        String sql = "DELETE FROM lessons WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the lesson ID
            ps.setInt(1, id);

            // Execute the DELETE statement
            int affectedRows = ps.executeUpdate();

            // Check whether the lesson was deleted
            if (affectedRows == 0) {
                throw new SQLException("Lesson not found. ID: " + id);
            }
        }
    }

    // Convert a database row into a Lesson object
    private Lesson mapRow(ResultSet rs) throws SQLException {

        return new Lesson(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("content")
        );
    }

    @Override
    public Optional<Lesson> findLesson(int id) throws SQLException {

        // Validate the lesson ID
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid lesson ID.");
        }

        // Define the SQL SELECT statement
        String sql = "SELECT * FROM lessons WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the lesson ID
            ps.setInt(1, id);

            // Execute the query
            try (ResultSet rs = ps.executeQuery()) {

                // Reconstruct the lesson if found
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                // Return an empty Optional if the lesson does not exist
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Lesson> findLessonsByCourse(int courseId) throws SQLException {

        // Validate the course ID
        if (courseId <= 0) {
            throw new IllegalArgumentException("Invalid course ID.");
        }

        // Create a list to store the course lessons
        List<Lesson> lessons = new ArrayList<>();

        // Retrieve lessons in their defined order
        String sql = """
            SELECT * FROM lessons
            WHERE course_id = ?
            ORDER BY position ASC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the course ID
            ps.setInt(1, courseId);

            // Execute the query
            try (ResultSet rs = ps.executeQuery()) {

                // Reconstruct each lesson
                while (rs.next()) {
                    lessons.add(mapRow(rs));
                }
            }
        }

        // Return the ordered list of lessons
        return lessons;
    }

    @Override
    public void updateLesson(Lesson lesson) throws SQLException {

        // Validate the lesson object
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson cannot be null.");
        }

        // Validate the lesson ID
        if (lesson.getId() <= 0) {
            throw new IllegalArgumentException("Invalid lesson ID.");
        }

        // Define the SQL UPDATE statement
        String sql = """
            UPDATE lessons
            SET title = ?, description = ?, content = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the updated lesson attributes
            ps.setString(1, lesson.getTitle());
            ps.setString(2, lesson.getDescription());
            ps.setString(3, lesson.getContent());

            // Identify the lesson to be updated
            ps.setInt(4, lesson.getId());

            // Execute the UPDATE statement
            int affectedRows = ps.executeUpdate();

            // Check whether the lesson exists
            if (affectedRows == 0) {
                throw new SQLException("Lesson not found. ID: "
                        + lesson.getId());
            }
        }
    }
}
