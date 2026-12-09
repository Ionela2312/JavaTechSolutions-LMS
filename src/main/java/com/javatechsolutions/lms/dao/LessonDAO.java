package com.javatechsolutions.lms.dao;

import com.javatechsolutions.lms.model.Lesson;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface LessonDAO {
    void saveLesson(Lesson lesson, int courseId, int position) throws SQLException;

    void deleteLesson(int id) throws SQLException;

    Optional<Lesson> findLesson(int id) throws SQLException;

    List<Lesson> findLessonsByCourse(int courseId) throws SQLException;

    void updateLesson(Lesson lesson) throws SQLException;

    // Save a lesson at the end of the course
    void saveLessonAtEnd(Lesson lesson, int courseId) throws SQLException;
}
