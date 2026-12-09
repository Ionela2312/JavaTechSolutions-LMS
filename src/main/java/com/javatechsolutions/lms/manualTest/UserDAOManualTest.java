package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.dao.SqliteUserDAO;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.model.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDAOManualTest {

    private static final SqliteUserDAO dao = new SqliteUserDAO();

    public static void main(String[] args) {

        try {
            DatabaseSetup.initialize();

            // Select the test to execute

            // testSaveUser();
            // testDeleteUser();
            // testFindUser();
            testFindAllUsers();
            // testFindByEmail();
            // testUpdateUser();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Test saving a new student and instructor
    private static void testSaveUser() throws SQLException {

        Student student = new Student(
                "Anna", "Müller",
                "anna.mueller@example.com",
                "Anna123", 1
        );

        Instructor instructor = new Instructor(
                "Marc", "Neubereit",
                "marc@gmail.com",
                "Marc123", "Programming", "Bachelor"
        );

        dao.saveUser(student);
        dao.saveUser(instructor);

        System.out.println("Student ID: " + student.getId());
        System.out.println("Instructor ID: " + instructor.getId());
    }

    // Test deleting a user
    private static void testDeleteUser() throws SQLException {

        dao.deleteUser(2);
        System.out.println("User deleted successfully.");
    }

    // Test finding a user by ID
    private static void testFindUser() throws SQLException {

        Optional<User> result = dao.findUser(2);

        if (result.isPresent()) {
            displayUser(result.get());
        } else {
            System.out.println("User not found.");
        }
    }

    // Test retrieving all users
    private static void testFindAllUsers() throws SQLException {

        List<User> users = dao.findAllUsers();

        System.out.println("Number of users: " + users.size());

        for (User user : users) {
            displayUser(user);
        }
    }

    // Test finding a user by email
    private static void testFindByEmail() throws SQLException {

        Optional<User> result =
                dao.findByEmail("anna.mueller@example.com");

        if (result.isPresent()) {
            displayUser(result.get());
        } else {
            System.out.println("User not found.");
        }
    }

    // Test updating an existing user
    private static void testUpdateUser() throws SQLException {

        Optional<User> result = dao.findUser(2);

        if (result.isPresent()) {

            User user = result.get();
            user.setFirstName("Anna Maria");

            dao.updateUser(user);

            System.out.println("User updated successfully.");

            testFindUser();

        } else {
            System.out.println("User not found.");
        }
    }

    // Display user information and avoid code duplication
    private static void displayUser(User user) {

        System.out.println("-------------------------");
        System.out.println("ID: " + user.getId());
        System.out.println("First name: " + user.getFirstName());
        System.out.println("Last name: " + user.getLastName());
        System.out.println("Email: " + user.geteMail());
        System.out.println("Role: " + user.getClass().getSimpleName());
    }
}