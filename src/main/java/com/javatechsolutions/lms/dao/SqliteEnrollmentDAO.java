package com.javatechsolutions.lms.dao;

import com.javatechsolutions.lms.database.DatabaseConnection;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.model.Enrollment;
import com.javatechsolutions.lms.model.Lesson;
import com.javatechsolutions.lms.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteEnrollmentDAO implements EnrollmentDAO{
    private static final String SELECT_ENROLLMENT_SQL = """
        SELECT e.*,
               u.first_name,
               u.last_name,
               u.email,
               u.password_hash,
               u.student_number,
               u.registration_date
        FROM enrollments e
        INNER JOIN users u ON e.student_id = u.id
        WHERE u.role = 'STUDENT'
        """;
    private final SqliteCourseDAO courseDAO = new SqliteCourseDAO();
    private final SqliteLessonDAO lessonDAO = new SqliteLessonDAO();


    @Override
    public void saveEnrollment(Enrollment enrollment) throws SQLException {

        // Validate the enrollment object
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null.");
        }

        // Ensure that the enrollment does not already have an ID
        if (enrollment.getId() != 0) {
            throw new IllegalArgumentException("Enrollment already has an ID.");
        }

        // Ensure that the student and course are already persisted
        if (enrollment.getStudent().getId() <= 0 ||
                enrollment.getCourse().getId() <= 0) {
            throw new IllegalArgumentException("Invalid student or course ID.");
        }

        // Define the SQL INSERT statement
        String sql = """
            INSERT INTO enrollments
            (student_id, course_id, enrollment_date, rating)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            // Associate the enrollment with a student and a course
            ps.setInt(1, enrollment.getStudent().getId());
            ps.setInt(2, enrollment.getCourse().getId());

            // Convert LocalDate to a String
            ps.setString(3, enrollment.getEnrollmentdate().toString());

            // Store NULL if the course has not been rated yet
            if (enrollment.getRating() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, enrollment.getRating());
            }

            // Execute the INSERT statement
            ps.executeUpdate();

            // Retrieve the generated enrollment ID
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    enrollment.setId(keys.getInt(1));
                } else {
                    throw new SQLException(
                            "Failed to retrieve generated enrollment ID.");
                }
            }
        }
    }

    @Override
    public void deleteEnrollment(int id) throws SQLException {

        // Validate the enrollment ID
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid enrollment ID.");
        }

        // Define the SQL DELETE statement
        String sql = "DELETE FROM enrollments WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the enrollment ID
            ps.setInt(1, id);

            // Execute the DELETE statement
            int affectedRows = ps.executeUpdate();

            // Check whether the enrollment exists
            if (affectedRows == 0) {
                throw new SQLException("Enrollment not found. ID: " + id);
            }
        }
    }

    // Convert a database row into an Enrollment object
    // Reconstruct an enrollment including course lessons and progress
    private Enrollment mapRow(ResultSet rs) throws SQLException {

        // Reconstruct the student
        Student student = new Student(
                rs.getInt("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getInt("student_number"),
                LocalDate.parse(rs.getString("registration_date"))
        );

        // Retrieve the associated course
        Course course = courseDAO.findCourse(rs.getInt("course_id"))
                .orElseThrow(() -> new SQLException("Course not found."));

        // Load all lessons belonging to the course
        List<Lesson> lessons = lessonDAO.findLessonsByCourse(course.getId());

        // Add the lessons to the course
        course.getLessons().addAll(lessons);

        // Retrieve the rating while preserving NULL values
        Integer rating = rs.getInt("rating");

        if (rs.wasNull()) {
            rating = null;
        }

        // Reconstruct the enrollment
        Enrollment enrollment = new Enrollment(
                rs.getInt("id"),
                student,
                course,
                LocalDate.parse(rs.getString("enrollment_date")),
                rating
        );

        // Retrieve the IDs of completed lessons
        List<Integer> completedLessonIds =
                findCompletedLessonIds(enrollment.getId());

        // Restore the student's completed lessons
        for (Lesson lesson : course.getLessons()) {

            if (completedLessonIds.contains(lesson.getId())) {

                try {
                    enrollment.markLessonAsCompleted(lesson);
                } catch (LMSException e) {
                    throw new SQLException(
                            "Failed to restore completed lesson.", e);
                }
            }
        }

        return enrollment;
    }

    @Override
    public Optional<Enrollment> findEnrollment(int id) throws SQLException {

        // Validate the enrollment ID
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid enrollment ID.");
        }

        // Extend the JOIN query with the enrollment ID
        String sql = SELECT_ENROLLMENT_SQL + " AND e.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the enrollment ID
            ps.setInt(1, id);

            // Execute the query
            try (ResultSet rs = ps.executeQuery()) {

                // Reconstruct the enrollment if found
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }
        }
    }

    @Override
    public List<Enrollment> findAllEnrollments() throws SQLException {

        // Create a list to store all enrollments
        List<Enrollment> enrollments = new ArrayList<>();

        // Execute the JOIN query
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ENROLLMENT_SQL);
             ResultSet rs = ps.executeQuery()) {

            // Reconstruct each enrollment
            while (rs.next()) {
                enrollments.add(mapRow(rs));
            }
        }

        // Return all enrollments
        return enrollments;
    }

    @Override
    public void updateEnrollment(Enrollment enrollment) throws SQLException {

        // Validate the enrollment object
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment cannot be null.");
        }

        // Validate the enrollment ID
        if (enrollment.getId() <= 0) {
            throw new IllegalArgumentException("Invalid enrollment ID.");
        }

        // Define the SQL UPDATE statement
        String sql = """
            UPDATE enrollments
            SET rating = ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Preserve NULL if the course has not been rated
            if (enrollment.getRating() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, enrollment.getRating());
            }

            // Identify the enrollment to be updated
            ps.setInt(2, enrollment.getId());

            // Execute the UPDATE statement
            int affectedRows = ps.executeUpdate();

            // Check whether the enrollment exists
            if (affectedRows == 0) {
                throw new SQLException("Enrollment not found. ID: "
                        + enrollment.getId());
            }
        }
    }

    @Override
    public void saveCompletedLesson(int enrollmentId, int lessonId)
            throws SQLException {

        // Validate the IDs
        if (enrollmentId <= 0 || lessonId <= 0) {
            throw new IllegalArgumentException("Invalid enrollment or lesson ID.");
        }

        // Insert the completed lesson only if it belongs to the enrolled course
        String sql = """
            INSERT INTO completed_lessons (enrollment_id, lesson_id)
            SELECT e.id, l.id
            FROM enrollments e
            INNER JOIN lessons l ON e.course_id = l.course_id
            WHERE e.id = ? AND l.id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the enrollment and lesson IDs
            ps.setInt(1, enrollmentId);
            ps.setInt(2, lessonId);

            // Execute the INSERT statement
            int affectedRows = ps.executeUpdate();

            // Verify that the lesson belongs to the enrolled course
            if (affectedRows == 0) {
                throw new SQLException(
                        "Invalid enrollment or lesson does not belong to the course.");
            }
        }
    }

    @Override
    public void deleteCompletedLesson(int enrollmentId, int lessonId)
            throws SQLException {

        // Validate the IDs
        if (enrollmentId <= 0 || lessonId <= 0) {
            throw new IllegalArgumentException("Invalid enrollment or lesson ID.");
        }

        // Define the SQL DELETE statement
        String sql = """
            DELETE FROM completed_lessons
            WHERE enrollment_id = ? AND lesson_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the enrollment and lesson IDs
            ps.setInt(1, enrollmentId);
            ps.setInt(2, lessonId);

            // Execute the DELETE statement
            int affectedRows = ps.executeUpdate();

            // Check whether the completed lesson exists
            if (affectedRows == 0) {
                throw new SQLException("Completed lesson not found.");
            }
        }
    }

    @Override
    public List<Integer> findCompletedLessonIds(int enrollmentId)
            throws SQLException {

        // Validate the enrollment ID
        if (enrollmentId <= 0) {
            throw new IllegalArgumentException("Invalid enrollment ID.");
        }

        // Create a list to store completed lesson IDs
        List<Integer> completedLessonIds = new ArrayList<>();

        // Define the SQL SELECT statement
        String sql = """
            SELECT lesson_id
            FROM completed_lessons
            WHERE enrollment_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Set the enrollment ID
            ps.setInt(1, enrollmentId);

            try (ResultSet rs = ps.executeQuery()) {

                // Collect all completed lesson IDs
                while (rs.next()) {
                    completedLessonIds.add(rs.getInt("lesson_id"));
                }
            }
        }

        return completedLessonIds;
    }
}
