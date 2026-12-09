package com.javatechsolutions.lms.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {
    public static void initialize()throws SQLException{
        String sqlUsers= """
                CREATE TABLE IF NOT EXISTS users(
                id              INTEGER	PRIMARY KEY AUTOINCREMENT,
                first_name	    TEXT	NOT NULL,
                last_name	    TEXT	NOT NULL,
                email	        TEXT	NOT NULL UNIQUE COLLATE NOCASE,
                password_hash   TEXT    NOT NULL,
                role            TEXT    NOT NULL  CHECK(role IN ('STUDENT', 'INSTRUCTOR')),
                student_number	INTEGER UNIQUE,
                registration_date	TEXT,
                specialization	    TEXT,
                qualification	    TEXT
                )
                """;

        String sqlCourses = """
                CREATE TABLE IF NOT EXISTS courses (
                    id              INTEGER PRIMARY KEY AUTOINCREMENT,
                    title           TEXT NOT NULL,
                    description     TEXT,
                    instructor_id   INTEGER NOT NULL,
                    category        TEXT NOT NULL CHECK(category IN ('PROGRAMMING', 'DESIGN', 'BUSINESS')),
                    difficulty      TEXT NOT NULL CHECK(difficulty IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
                    price           REAL NOT NULL CHECK(price >= 0),
                    FOREIGN KEY (instructor_id) REFERENCES users(id)
                )
                """;
        String sqlLessons = """
                CREATE TABLE IF NOT EXISTS lessons (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    title       TEXT NOT NULL,
                    description TEXT,
                    content     TEXT,
                    course_id   INTEGER NOT NULL,
                    position    INTEGER NOT NULL CHECK(position > 0),  -- Ensures that the lesson position is greater than zero
                    UNIQUE(course_id, position), -- Prevents duplicate lesson positions within the same course
                    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE -- Automatically deletes associated lessons when a course is deleted
                )
                """;

        String sqlEnrollments = """
                CREATE TABLE IF NOT EXISTS enrollments (
                    id	            INTEGER	PRIMARY KEY AUTOINCREMENT,
                    student_id      INTEGER	NOT NULL, 
                    course_id	    INTEGER	NOT NULL, 
                    enrollment_date	TEXT	NOT NULL,
                    rating          INTEGER CHECK((rating>=1) AND (rating<=5)),   -- Allows ratings between 1 and 5 or NULL
                    UNIQUE(student_id, course_id), -- Prevents duplicate enrollments
                    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
                    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
                )
                """;

        String sqlCompletedLessons = """
                CREATE TABLE IF NOT EXISTS completed_lessons (
                    enrollment_id INTEGER NOT NULL,
                    lesson_id     INTEGER NOT NULL,
        
                    -- Prevents duplicate lesson completions
                    PRIMARY KEY (enrollment_id, lesson_id),
        
                    -- Removes completion records when an enrollment is deleted
                    FOREIGN KEY (enrollment_id) REFERENCES enrollments(id) ON DELETE CASCADE,
        
                    -- Removes completion records when a lesson is deleted
                    FOREIGN KEY (lesson_id) REFERENCES lessons(id) ON DELETE CASCADE
                )
                """;
        try(Connection conn=DatabaseConnection.getConnection();
            Statement stmt=conn.createStatement()){
            stmt.execute(sqlUsers);
            stmt.execute(sqlCourses);
            stmt.execute(sqlLessons);
            stmt.execute(sqlEnrollments);
            stmt.execute(sqlCompletedLessons);
        }
    }
}
