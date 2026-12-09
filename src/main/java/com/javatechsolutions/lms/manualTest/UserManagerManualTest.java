package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.config.LoggingConfig;
import com.javatechsolutions.lms.dao.SqliteUserDAO;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.manager.UserManager;
import com.javatechsolutions.lms.model.Student;
import com.javatechsolutions.lms.model.User;
import com.javatechsolutions.lms.observer.CacheObserver;

import java.sql.SQLException;

public class UserManagerManualTest {

    private static final UserManager userManager =
            UserManager.getInstance();

    public static void main(String[] args) {

        LoggingConfig.configureLogging();

        try {
            DatabaseSetup.initialize();
            userManager.initializeCache();

            //testAddUser();
            //testGetAllUsers();
            //testDeleteUser();
            //testUpdateUser();
            testObserver();

        } catch (SQLException | LMSException e) {
            System.out.println(e.getMessage());
        }
    }

    // Test registering a new student
    private static void testAddUser() throws LMSException {

        Student student = new Student(
                "Thomas",
                "Schmidt",
                "thomas.schmidt@example.com",
                "Thomas123",
                1002
        );

        userManager.addUser(student);

        System.out.println("Generated user ID: " + student.getId());
    }

    // Test retrieving all users from the cache
    private static void testGetAllUsers() {

        for (User user : userManager.getAllUsers()) {

            System.out.println(
                    user.getId() + " - "
                            + user.getFirstName() + " "
                            + user.getLastName()
            );
        }
    }
    // Test deleting a user from the database and cache
    private static void testDeleteUser() throws LMSException {

        userManager.deleteUser(4);

        System.out.println("User deleted successfully.");

        testGetAllUsers();
    }

    // Test updating an existing user
    private static void testUpdateUser()
            throws LMSException, SQLException {

        User user = new SqliteUserDAO().findUser(2)
                .orElseThrow(() -> new LMSException("User not found."));

        System.out.println("Old name: " + user.getFirstName());

        // Modify the user's first name
        user.setFirstName("Anna");

        // Update the database and cache
        userManager.updateUser(user);

        // Verify the updated cache
        testGetAllUsers();
    }

    private static void testObserver() throws LMSException {

        // Create an observer using a lambda expression
        CacheObserver observer = () ->
                System.out.println("Observer notified: User cache changed!");

        // Register the observer
        userManager.addObserver(observer);

        try {
            // Trigger a cache change
            testAddUser();
        } finally {
            // Unregister the observer
            userManager.removeObserver(observer);
        }
    }
}