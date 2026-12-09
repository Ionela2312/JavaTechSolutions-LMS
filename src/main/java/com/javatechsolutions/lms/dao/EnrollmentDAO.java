package com.javatechsolutions.lms.dao;
import com.javatechsolutions.lms.model.Enrollment;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface EnrollmentDAO {

    void saveEnrollment(Enrollment enrollment)
            throws SQLException;

    void deleteEnrollment(int id) throws SQLException;

    Optional<Enrollment> findEnrollment(int id)
            throws SQLException;

    List<Enrollment> findAllEnrollments()
            throws SQLException;

    void updateEnrollment(Enrollment enrollment)
            throws SQLException;

    void saveCompletedLesson(int enrollmentId, int lessonId)
            throws SQLException;

    void deleteCompletedLesson(int enrollmentId, int lessonId)
            throws SQLException;

    List<Integer> findCompletedLessonIds(int enrollmentId)
            throws SQLException;
}