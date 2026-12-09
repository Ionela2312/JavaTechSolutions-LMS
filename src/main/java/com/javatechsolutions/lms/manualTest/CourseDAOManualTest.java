package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.dao.SqliteCourseDAO;
import com.javatechsolutions.lms.dao.SqliteEnrollmentDAO;
import com.javatechsolutions.lms.dao.SqliteUserDAO;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CourseDAOManualTest {

    private static final SqliteCourseDAO courseDAO =
            new SqliteCourseDAO();

    private static final SqliteUserDAO userDAO =
            new SqliteUserDAO();

    private static final SqliteEnrollmentDAO enrollmentDAO =
            new SqliteEnrollmentDAO();

    public static void main(String[] args) {
        try {
            DatabaseSetup.initialize();

           // testSaveCourse();
           // testDeleteCourse();
            //testFindCourse();
            //testFindAllCourses();
            testUpdateCourse();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }


    // Test saving a new course
    private static void testSaveCourse() throws SQLException {

        // Retrieve an existing instructor from the database
        User user = userDAO.findUser(3)
                .orElseThrow(() -> new SQLException("Instructor not found."));

        if (user instanceof Instructor instructor) {

            Course course = new Course(
                    "Java Programming",
                    "Learn the fundamentals of Java.",
                    instructor,
                    Category.PROGRAMMING,
                    Difficulty.BEGINNER,
                    49.99
            );

            courseDAO.saveCourse(course);

            System.out.println("Course ID: " + course.getId());
            System.out.println("Course title: " + course.getTitle());

        } else {
            throw new SQLException("User is not an instructor.");
        }
    }
    // Test deleting an existing course
    private static void testDeleteCourse() throws SQLException {

        courseDAO.deleteCourse(1);

        System.out.println("Course deleted successfully.");
    }

    // Test retrieving a course together with its instructor
    private static void testFindCourse() throws SQLException {

        Optional<Course> result = courseDAO.findCourse(2);

        if (result.isPresent()) {
            Course course = result.get();

            System.out.println("Course ID: " + course.getId());
            System.out.println("Title: " + course.getTitle());
            System.out.println("Description: " + course.getDescription());
            System.out.println("Category: " + course.getCategory());
            System.out.println("Difficulty: " + course.getDifficulty());
            System.out.println("Price: " + course.getPrice());

            // Verify the instructor data retrieved through INNER JOIN
            Instructor instructor = course.getInstructor();

            System.out.println("--- Instructor details ---");
            System.out.println("Instructor ID: " + instructor.getId());
            System.out.println("First name: " + instructor.getFirstName());
            System.out.println("Last name: " + instructor.getLastName());
            System.out.println("Email: " + instructor.geteMail());
            System.out.println("Specialization: " + instructor.getSpecialization());
            System.out.println("Qualification: " + instructor.getQualification());

        } else {
            System.out.println("Course not found.");
        }
    }

    // Test retrieving all courses from the database
    private static void testFindAllCourses() throws SQLException {

        List<Course> courses = courseDAO.findAllCourses();

        System.out.println("Number of courses: " + courses.size());

        for (Course course : courses) {
            System.out.println(
                    course.getId() + " - " +
                            course.getTitle() + " - " +
                            course.getInstructor().getFirstName() + " " +
                            course.getInstructor().getLastName() + " - " +
                            course.getPrice() + " EUR"
            );
        }
    }

    // Test updating an existing course
    private static void testUpdateCourse() throws SQLException {

        Optional<Course> result = courseDAO.findCourse(2);

        if (result.isPresent()) {

            Course course = result.get();

            // Display the original values
            System.out.println("Old title: " + course.getTitle());
            System.out.println("Old price: " + course.getPrice());

            // Modify the course attributes
            course.setTitle("Java Programming - Advanced");
            course.setDifficulty(Difficulty.ADVANCED);
            course.setPrice(79.99);

            // Save the updated values in the database
            courseDAO.updateCourse(course);

            System.out.println("Course updated successfully.");

            // Retrieve the course again to verify the changes
            testFindCourse();

        } else {
            System.out.println("Course not found.");
        }
    }


}