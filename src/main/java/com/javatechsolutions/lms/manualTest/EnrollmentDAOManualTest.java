package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.dao.*;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EnrollmentDAOManualTest {

    private static final SqliteEnrollmentDAO enrollmentDAO =
            new SqliteEnrollmentDAO();

    private static final SqliteUserDAO userDAO =
            new SqliteUserDAO();

    private static final SqliteCourseDAO courseDAO =
            new SqliteCourseDAO();

    public static void main(String[] args) {

        try {
            DatabaseSetup.initialize();

            //testSaveEnrollment();
            // testDeleteEnrollment();
            //testFindEnrollment();
           // testFindAllEnrollments();
            //testUpdateEnrollment();
            //testSaveCompletedLesson();
            //testFindCompletedLessonIds();
            //testSaveCompletedLesson();
            //testFindCompletedLessonIds();
            //testDeleteCompletedLesson();
            //testFindCompletedLessonIds();
            //testSaveCompletedLesson();
            //testFindCompletedLessonIds();
            testFindEnrollment();
            testFindCompletedLessonIds();

            testDeleteEnrollment();

            testFindEnrollment();
            testFindCompletedLessonIds();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Test enrolling an existing student in an existing course
    private static void testSaveEnrollment() throws SQLException {

        User user = userDAO.findUser(2)
                .orElseThrow(() -> new SQLException("User not found."));

        Course course = courseDAO.findCourse(2)
                .orElseThrow(() -> new SQLException("Course not found."));

        if (user instanceof Student student) {

            Enrollment enrollment = new Enrollment(student, course);

            enrollmentDAO.saveEnrollment(enrollment);

            System.out.println("Enrollment ID: " + enrollment.getId());
            System.out.println("Student: " + student.getFirstName());
            System.out.println("Course: " + course.getTitle());
            System.out.println("Rating: " + enrollment.getRating());

        } else {
            System.out.println("User is not a student.");
        }
    }

    // Test deleting an existing enrollment
    private static void testDeleteEnrollment() throws SQLException {

        enrollmentDAO.deleteEnrollment(1);

        System.out.println("Enrollment deleted successfully.");
    }

    // Test finding an enrollment by ID
    private static void testFindEnrollment() throws SQLException {

        Optional<Enrollment> result = enrollmentDAO.findEnrollment(1);

        if (result.isPresent()) {

            Enrollment enrollment = result.get();

            System.out.println("Enrollment ID: " + enrollment.getId());
            System.out.println("Student: "
                    + enrollment.getStudent().getFirstName());
            System.out.println("Course: "
                    + enrollment.getCourse().getTitle());
            System.out.println("Enrollment date: "
                    + enrollment.getEnrollmentdate());
            System.out.println("Rating: " + enrollment.getRating());

        } else {
            System.out.println("Enrollment not found.");
        }
    }


    private static void testFindAllEnrollments() throws SQLException {

        List<Enrollment> enrollments = enrollmentDAO.findAllEnrollments();

        System.out.println("Number of enrollments: " + enrollments.size());

        for (Enrollment enrollment : enrollments) {

            System.out.println(
                    enrollment.getId() + " - "
                            + enrollment.getStudent().getFirstName() + " - "
                            + enrollment.getCourse().getTitle() + " - Rating: "
                            + enrollment.getRating()
            );
        }
    }

    private static void testUpdateEnrollment() throws SQLException {

        Optional<Enrollment> result = enrollmentDAO.findEnrollment(1);

        if (result.isPresent()) {

            Enrollment enrollment = result.get();

            System.out.println("Old rating: " + enrollment.getRating());

            // Assign a new rating
            enrollment.setRating(4);

            // Save the updated rating
            enrollmentDAO.updateEnrollment(enrollment);

            System.out.println("Enrollment updated successfully.");

            // Verify the updated data
            testFindAllEnrollments();

        } else {
            System.out.println("Enrollment not found.");
        }
    }
    // Test saving a completed lesson
    private static void testSaveCompletedLesson() throws SQLException {

        enrollmentDAO.saveCompletedLesson(1, 2);

        System.out.println("Lesson completed successfully.");
    }
    // Test all completed lesson
    private static void testFindCompletedLessonIds() throws SQLException {

        List<Integer> completedLessonIds =
                enrollmentDAO.findCompletedLessonIds(1);

        System.out.println("Completed lessons: " + completedLessonIds);
    }
    // Test delete a completed lesson by id
    private static void testDeleteCompletedLesson() throws SQLException {

        enrollmentDAO.deleteCompletedLesson(1, 2);

        System.out.println("Completed lesson removed successfully.");
    }

    private static void testEnrollmentProgress() throws SQLException {

        Enrollment enrollment = enrollmentDAO.findEnrollment(1)
                .orElseThrow(() -> new SQLException("Enrollment not found."));

        System.out.println("Student: "
                + enrollment.getStudent().getFirstName());

        System.out.println("Course: "
                + enrollment.getCourse().getTitle());

        System.out.println("Total lessons: "
                + enrollment.getCourse().getLessons().size());

        System.out.println("Completed lessons: "
                + enrollment.getCompletedLessons().size());

        System.out.printf("Progress: %.2f%%%n", enrollment.getProgress());
    }
}