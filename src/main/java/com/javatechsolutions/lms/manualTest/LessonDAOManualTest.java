package com.javatechsolutions.lms.manualTest;
import com.javatechsolutions.lms.dao.SqliteLessonDAO;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.model.Lesson;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class LessonDAOManualTest {

    private static final SqliteLessonDAO lessonDAO =
            new SqliteLessonDAO();

    public static void main(String[] args) {

        try {
            DatabaseSetup.initialize();

            //testSaveLesson();
            //testFindLesson();
            //testDeleteLesson();
            //testFindLesson();
            //testFindLessonsByCourse();
            testUpdateLesson();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Test saving lessons for an existing course
    private static void testSaveLesson() throws SQLException {

        Lesson lesson1 = new Lesson(
                "Introduction to Java",
                "Basic Java concepts",
                "Variables, data types and operators"
        );

        Lesson lesson2 = new Lesson(
                "Object-Oriented Programming",
                "Introduction to OOP",
                "Classes, objects and inheritance"
        );

        lessonDAO.saveLesson(lesson1, 2, 1);
        lessonDAO.saveLesson(lesson2, 2, 2);

        System.out.println("Lesson 1 ID: " + lesson1.getId());
        System.out.println("Lesson 2 ID: " + lesson2.getId());
    }

    // Test finding a lesson by ID
    private static void testFindLesson() throws SQLException {

        Optional<Lesson> result = lessonDAO.findLesson(1);

        if (result.isPresent()) {
            Lesson lesson = result.get();

            System.out.println("Lesson ID: " + lesson.getId());
            System.out.println("Title: " + lesson.getTitle());
            System.out.println("Description: " + lesson.getDescription());
            System.out.println("Content: " + lesson.getContent());

        } else {
            System.out.println("Lesson not found.");
        }
    }

    // Test deleting an existing lesson
    private static void testDeleteLesson() throws SQLException {

        lessonDAO.deleteLesson(1);

        System.out.println("Lesson deleted successfully.");
    }

    // Test retrieving all lessons belonging to a course
    private static void testFindLessonsByCourse() throws SQLException {

        List<Lesson> lessons = lessonDAO.findLessonsByCourse(2);

        System.out.println("Number of lessons: " + lessons.size());

        for (Lesson lesson : lessons) {
            System.out.println(lesson.getId() + " - " + lesson.getTitle());
        }
    }

    // Test updating an existing lesson
    private static void testUpdateLesson() throws SQLException {

        Optional<Lesson> result = lessonDAO.findLesson(2);

        if (result.isPresent()) {

            Lesson lesson = result.get();

            System.out.println("Old title: " + lesson.getTitle());

            lesson.setTitle("Advanced OOP");
            lesson.setContent("Inheritance, polymorphism and abstraction");

            lessonDAO.updateLesson(lesson);

            System.out.println("Lesson updated successfully.");

            testFindLessonsByCourse();

        } else {
            System.out.println("Lesson not found.");
        }
    }
}