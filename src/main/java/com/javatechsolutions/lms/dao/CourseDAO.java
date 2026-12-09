package com.javatechsolutions.lms.dao;

import com.javatechsolutions.lms.model.Course;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CourseDAO {

    void saveCourse(Course course) throws SQLException;

    void deleteCourse(int id) throws SQLException;

    Optional<Course> findCourse(int id) throws SQLException;

    List<Course> findAllCourses() throws SQLException;

    void updateCourse(Course course) throws SQLException;
}
