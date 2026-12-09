package com.javatechsolutions.lms.dao;

import com.javatechsolutions.lms.database.DatabaseConnection;
import com.javatechsolutions.lms.model.Category;
import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.model.Difficulty;
import com.javatechsolutions.lms.model.Instructor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteCourseDAO implements CourseDAO{
    // Base query used to retrieve courses together with their instructors
    private static final String SELECT_COURSE_SQL = """
        SELECT c.*,
               u.first_name,
               u.last_name,
               u.email,
               u.password_hash,
               u.specialization,
               u.qualification
        FROM courses c
        INNER JOIN users u ON c.instructor_id = u.id
        WHERE u.role = 'INSTRUCTOR'
        """;

    @Override
    public void saveCourse(Course course) throws SQLException {

        // Validate the course object
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        // Ensure that the course does not already have an ID
        if (course.getId() != 0) {
            throw new IllegalArgumentException("Course already has an ID.");
        }

        // Ensure that the instructor exists and has an assigned ID
        if (course.getInstructor() == null ||
                course.getInstructor().getId() <= 0) {
            throw new IllegalArgumentException("Instructor must be saved first.");
        }

        // Define the SQL INSERT statement
        String sql = """
            INSERT INTO courses
            (title, description, instructor_id, category, difficulty, price)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        // Open the connection and create a PreparedStatement
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            // Set the course attributes
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());

            // Set the foreign key referencing the instructor
            ps.setInt(3, course.getInstructor().getId());

            // Convert enum values to Strings
            ps.setString(4, course.getCategory().name());
            ps.setString(5, course.getDifficulty().name());

            // Set the course price
            ps.setDouble(6, course.getPrice());

            // Execute the INSERT statement
            ps.executeUpdate();

            // Retrieve the generated course ID
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    course.setId(keys.getInt(1));
                } else {
                    throw new SQLException("Failed to retrieve generated course ID.");
                }
            }
        }
    }

    @Override
    public void deleteCourse(int id) throws SQLException {

        // Validate the course ID
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid course ID.");
        }

        // Define the SQL DELETE statement
        String sql = "DELETE FROM courses WHERE id = ?";

        // Open the connection and create a PreparedStatement
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the course ID
            ps.setInt(1, id);

            // Execute the DELETE statement
            int affectedRows = ps.executeUpdate();

            // Check whether the course was deleted
            if (affectedRows == 0) {
                throw new SQLException("Course not found. ID: " + id);
            }
        }
    }

    // Convert a database row into a Course object
    private Course mapRow(ResultSet rs) throws SQLException {

        // Reconstruct the instructor from the joined user data
        Instructor instructor = new Instructor(
                rs.getInt("instructor_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("specialization"),
                rs.getString("qualification")
        );

        // Reconstruct the course with its associated instructor
        return new Course(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                instructor,
                Category.valueOf(rs.getString("category")),
                Difficulty.valueOf(rs.getString("difficulty")),
                rs.getDouble("price")
        );
    }

    @Override
    public Optional<Course> findCourse(int id) throws SQLException {

        // Validate the course ID
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid course ID.");
        }

        // Extend the base query to search for a specific course
        String sql = SELECT_COURSE_SQL + " AND c.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the course ID
            ps.setInt(1, id);

            // Execute the query
            try (ResultSet rs = ps.executeQuery()) {

                // Reconstruct the course if found
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                // Return an empty Optional if no course was found
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Course> findAllCourses() throws SQLException {

        // Create a list to store all courses
        List<Course> courses = new ArrayList<>();

        // Open the connection and execute the JOIN query
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_COURSE_SQL);
             ResultSet rs = ps.executeQuery()) {

            // Iterate through all database rows
            while (rs.next()) {

                // Reconstruct each course together with its instructor
                courses.add(mapRow(rs));
            }
        }

        // Return the list of all courses
        return courses;
    }

    @Override
    public void updateCourse(Course course) throws SQLException {

        // Validate the course object
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        // Validate the course ID
        if (course.getId() <= 0) {
            throw new IllegalArgumentException("Invalid course ID.");
        }

        // Ensure that the instructor has an assigned ID
        if (course.getInstructor() == null ||
                course.getInstructor().getId() <= 0) {
            throw new IllegalArgumentException("Invalid instructor.");
        }

        // Define the SQL UPDATE statement
        String sql = """
            UPDATE courses
            SET title = ?, description = ?, instructor_id = ?,
                category = ?, difficulty = ?, price = ?
            WHERE id = ?
            """;

        // Open the connection and create a PreparedStatement
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the updated course attributes
            ps.setString(1, course.getTitle());
            ps.setString(2, course.getDescription());
            ps.setInt(3, course.getInstructor().getId());
            ps.setString(4, course.getCategory().name());
            ps.setString(5, course.getDifficulty().name());
            ps.setDouble(6, course.getPrice());

            // Identify the course to be updated
            ps.setInt(7, course.getId());

            // Execute the UPDATE statement
            int affectedRows = ps.executeUpdate();

            // Check whether the course exists
            if (affectedRows == 0) {
                throw new SQLException("Course not found. ID: "
                        + course.getId());
            }
        }
    }
}
