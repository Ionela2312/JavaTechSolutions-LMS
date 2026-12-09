package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.config.LoggingConfig;
import com.javatechsolutions.lms.dao.SqliteCourseDAO;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.manager.CourseManager;
import com.javatechsolutions.lms.manager.UserManager;
import com.javatechsolutions.lms.model.*;
import com.javatechsolutions.lms.observer.CacheObserver;

import java.sql.SQLException;

public class CourseManagerManualTest {

    private static final CourseManager courseManager =
            CourseManager.getInstance();

    public static void main(String[] args) {

        LoggingConfig.configureLogging();

        try {
            DatabaseSetup.initialize();

            UserManager.getInstance().initializeCache();
            courseManager.initializeCache();

            //testGetAllCourses();
            //testAddCourse();
            //testGetAllCourses();
            //testUpdateCourse();
            //testAddLesson();
            //testDeleteLesson();
            testDeleteCourse();

        } catch (SQLException | LMSException e) {
            System.out.println(e.getMessage());
        }
    }

    // Display all cached courses and their lessons
    private static void testGetAllCourses() {

        for (Course course : courseManager.getAllCourses()) {

            System.out.println(course.getId() + " - "
                    + course.getTitle());

            System.out.println("Instructor: "
                    + course.getInstructor().getFirstName());

            System.out.println("Number of lessons: "
                    + course.getLessons().size());

            for (Lesson lesson : course.getLessons()) {
                System.out.println("Lesson: "
                        + lesson.getId() + " - "
                        + lesson.getTitle());
            }
        }
    }

    private static void testAddCourse() throws LMSException {
        // Retrieve an existing instructor from the user cache
        Instructor instructor = (Instructor)
                UserManager.getInstance().findById(3);

        // Create a new course
        Course course = new Course(
                "Java REST API",
                "Learn REST API development with Java.",
                instructor,
                Category.PROGRAMMING,
                Difficulty.INTERMEDIATE,
                59.99
        );

        // Create an observer
        CacheObserver observer = () ->
                System.out.println("Observer notified: Course cache changed!");

        // Register the observer
        courseManager.addObserver(observer);

        try {
            // Save the course in the database and cache
            courseManager.addCourse(course);

            System.out.println("Generated course ID: " + course.getId());

        } finally {
            // Unregister the observer
            courseManager.removeObserver(observer);
        }
    }

    private static void testUpdateCourse()
            throws LMSException, SQLException {

        // Retrieve a separate course object from the database
        Course course = new SqliteCourseDAO().findCourse(3)
                .orElseThrow(() -> new LMSException("Course not found."));

        System.out.println("Old title: " + course.getTitle());
        System.out.println("Old price: " + course.getPrice());

        // Modify the course information
        course.setTitle("Java REST API with Spring Boot");
        course.setPrice(69.99);

        // Update the database and cache
        courseManager.updateCourse(course);

        // Retrieve the updated course from the cache
        Course updatedCourse = courseManager.findCourseById(3);

        System.out.println("New title: " + updatedCourse.getTitle());
        System.out.println("New price: " + updatedCourse.getPrice());
    }

    private static void testAddLesson() throws LMSException {

        // Retrieve an existing course
        Course course = courseManager.findCourseById(2);

        // Create a new lesson
        Lesson lesson = new Lesson(
                "Java Collections",
                "Introduction to Java Collections.",
                "ArrayList, HashMap, HashSet and their usage."
        );

        // Save the lesson and update the cache
        courseManager.addLessonToCourse(course, lesson);

        System.out.println("Generated lesson ID: " + lesson.getId());

        System.out.println("Number of lessons: "
                + course.getLessons().size());

        // Display all course lessons
        for (Lesson existingLesson : course.getLessons()) {
            System.out.println(existingLesson.getId() + " - "
                    + existingLesson.getTitle());
        }
    }

    private static void testDeleteLesson() throws LMSException {

        // Retrieve the existing course
        Course course = courseManager.findCourseById(2);

        // Find the lesson to delete
        Lesson lesson = course.getLessons().stream()
                .filter(l -> l.getId() == 3)
                .findFirst()
                .orElseThrow(() -> new LMSException("Lesson not found."));

        // Delete the lesson
        courseManager.deleteLessonFromCourse(course, lesson);

        System.out.println("Number of remaining lessons: "
                + course.getLessons().size());

        for (Lesson remainingLesson : course.getLessons()) {
            System.out.println(remainingLesson.getId() + " - "
                    + remainingLesson.getTitle());
        }
    }
    private static void testDeleteCourse() throws LMSException {

        // Delete the course with ID 3
        courseManager.deleteCourse(3);

        // Display the remaining courses
        testGetAllCourses();
    }
}