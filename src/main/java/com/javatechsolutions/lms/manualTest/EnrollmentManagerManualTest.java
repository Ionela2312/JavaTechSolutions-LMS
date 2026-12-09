package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.config.LoggingConfig;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.manager.*;
import com.javatechsolutions.lms.model.*;

import java.sql.SQLException;

public class EnrollmentManagerManualTest {

    private static final UserManager userManager =
            UserManager.getInstance();

    private static final CourseManager courseManager =
            CourseManager.getInstance();

    private static final EnrollmentManager enrollmentManager =
            EnrollmentManager.getInstance();

    public static void main(String[] args) {

        LoggingConfig.configureLogging();

        try {
            DatabaseSetup.initialize();

            userManager.initializeCache();
            courseManager.initializeCache();
            enrollmentManager.initializeCache();

            //testEnrollStudent();
            //testRateCourse();
            //testCompleteLesson();
            //testGetCourseProgress();
            testUnenrollStudent();

        } catch (SQLException | LMSException e) {
            System.err.println(e.getMessage());
        }
    }

    private static void testEnrollStudent() throws LMSException {

        Student student = (Student) userManager.findById(2);
        Course course = courseManager.findCourseById(2);

        enrollmentManager.enrollStudent(student, course);

        testGetAllEnrollments();
    }

    private static void testGetAllEnrollments() {

        for (Enrollment enrollment :
                enrollmentManager.getAllEnrollments()) {

            System.out.println("Enrollment ID: "
                    + enrollment.getId());

            System.out.println("Student: "
                    + enrollment.getStudent().getFirstName());

            System.out.println("Course: "
                    + enrollment.getCourse().getTitle());

            System.out.println("Progress: "
                    + enrollment.getProgress() + "%");

            System.out.println("-------------------------");
        }
    }

    private static void testRateCourse() throws LMSException {

        Student student = (Student) userManager.findById(2);
        Course course = courseManager.findCourseById(2);

        enrollmentManager.rateCourse(student, course, 5);

        System.out.println("Average rating: "
                + enrollmentManager.getAverageRating(course.getId()));
    }

    private static void testCompleteLesson() throws LMSException {

        Student student = (Student) userManager.findById(2);
        Course course = courseManager.findCourseById(2);

        Lesson lesson = course.getLessons().getFirst();

        enrollmentManager.completeLesson(student, course, lesson);

        System.out.println("Course progress: "
                + enrollmentManager.getCourseProgress(student, course)
                + "%");
    }
    private static void testGetCourseProgress() throws LMSException {

        Student student = (Student) userManager.findById(2);
        Course course = courseManager.findCourseById(2);

        System.out.println("Course progress: "
                + enrollmentManager.getCourseProgress(student, course)
                + "%");

        System.out.println("Average rating: "
                + enrollmentManager.getAverageRating(course.getId()));
    }
    private static void testUnenrollStudent() throws LMSException {

        Student student = (Student) userManager.findById(2);
        Course course = courseManager.findCourseById(2);

        enrollmentManager.unenrollStudent(student, course);

        System.out.println("Number of enrollments: "
                + enrollmentManager.getAllEnrollments().size());
    }
}