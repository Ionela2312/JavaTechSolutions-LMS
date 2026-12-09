package com.javatechsolutions.lms.manager;

import com.javatechsolutions.lms.dao.SqliteUserDAO;
import com.javatechsolutions.lms.dao.UserDAO;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.model.User;
import com.javatechsolutions.lms.observer.CacheObserver;
import com.javatechsolutions.lms.observer.CacheSubject;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserManager implements CacheSubject {
    private final Map<Integer, User> users = new HashMap<>(); // Store the user ID as the key and a Student or Instructor object as the value

    // DAO responsible for persistent user storage
    private final UserDAO userDAO = new SqliteUserDAO();

    // Store all registered observers in a thread-safe list
    private final List<CacheObserver> observers =
            new CopyOnWriteArrayList<>();

    @Override
    public void addObserver(CacheObserver observer) {

        // Register the observer if it is valid
        if (observer != null) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(CacheObserver observer) {

        // Remove the observer from the list
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {

        // Notify all registered observers about cache changes
        for (CacheObserver observer : observers) {
            try {
                observer.onCacheChanged();
            } catch (RuntimeException e) {
                logger.log(Level.WARNING, "Observer notification failed.", e);
            }
        }
    }

    // Create a logger for this class, using the fully qualified class name.
    private static final Logger logger = Logger.getLogger(UserManager.class.getName());

    //Singleton
    // Create and store the single instance of UserManager.
    private static final UserManager instance = new UserManager();

    // Prevent the creation of additional instances from outside the class.
    private UserManager() {//for Singleton Pattern
        logger.setLevel(Level.FINE); // Configure the logging level during initialization
    }

    // Provide global access to the single UserManager instance.
    public static UserManager getInstance() {
        return instance; //Return the existing instance instead of creating a new one
    }

    //Add User wenn user's E-Mail doesn't exists
    // Register a new user and update the in-memory cache
    public synchronized void addUser(User user) throws LMSException {

        // Validate the user object
        if (user == null) {
            throw new LMSException("User cannot be null.");
        }

        // Check whether the email address already exists
        for (User existingUser : users.values()) {

            if (existingUser.geteMail().equalsIgnoreCase(user.geteMail())) {

                logger.warning("User E-Mail already exists!");
                throw new LMSException("User E-Mail already exists!");
            }
        }

        try {
            // Save the user and retrieve the generated database ID
            userDAO.saveUser(user);

            // Update the cache only after successful database insertion
            users.put(user.getId(), user);

            logger.info("User added successfully! User ID: "
                    + user.getId());

            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save user.", e);

            throw new LMSException("Failed to save user.", e);
        }
    }

    //Delete User
    // Delete a user from the database and the in-memory cache
    public synchronized void deleteUser(int id) throws LMSException {

        // Check whether the user exists in the cache
        if (!users.containsKey(id)) {
            logger.warning("User not found!");
            throw new LMSException("User not found!");
        }

        try {
            // Delete the user from the database
            userDAO.deleteUser(id);

            // Remove the user from the cache after successful deletion
            users.remove(id);
            //Remove associated enrollments from the enrollment cache
            EnrollmentManager.getInstance().removeEnrollmentsByStudent(id);

            logger.info("User removed successfully! User ID: " + id);

            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete user.", e);

            throw new LMSException("Failed to delete user.", e);
        }
    }

    //c) Benutzer nach ID oder Email suchen
    public synchronized User findById(int id) throws LMSException {
        if (users.containsKey(id)) {
            logger.fine("User found with ID: " + id);
            return users.get(id);
        } else {
            logger.warning("User not found!");
            throw new LMSException("User not found!");
        }
    }

    public synchronized User findByEmail(String email) throws LMSException {
        for (User existingUser : users.values()) { // Compare the entered email address with all existing email addresses in the map.
            if (existingUser.geteMail().equalsIgnoreCase(email)) { //when already exists, throw an Exception
                logger.fine("User found successfully. ");  //
                return existingUser;
            }
        }
        logger.warning("User not found! User E-Mail: ");
        throw new LMSException("User not found!");
    }

    //d) Liste aller Benutzer abrufen
    public synchronized List<User> getAllUsers() {
        logger.fine("Retrieving all users.");
        return new ArrayList<>(users.values()); // Return the users without the map keys.
    }

    // Load all users from the database into the in-memory cache
    public synchronized void initializeCache() throws LMSException {

        try {
            // Retrieve all persisted users
            List<User> databaseUsers = userDAO.findAllUsers();

            // Clear the existing cache
            users.clear();

            // Populate the cache using the database IDs
            for (User user : databaseUsers) {
                users.put(user.getId(), user);
            }

            logger.info("User cache initialized successfully. Users: "
                    + users.size());
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to initialize user cache.", e);

            throw new LMSException("Failed to initialize user cache.", e);
        }
    }

    // Update an existing user in the database and cache
    public synchronized void updateUser(User user) throws LMSException {

        // Validate the user object
        if (user == null) {
            throw new LMSException("User cannot be null.");
        }

        // Check whether the user exists
        if (!users.containsKey(user.getId())) {
            logger.warning("User not found!");
            throw new LMSException("User not found!");
        }

        // Check whether the email belongs to another user
        for (User existingUser : users.values()) {

            if (existingUser.getId() != user.getId() &&
                    existingUser.geteMail().equalsIgnoreCase(user.geteMail())) {

                logger.warning("User E-Mail already exists!");
                throw new LMSException("User E-Mail already exists!");
            }
        }

        try {
            // Update the user in the database
            userDAO.updateUser(user);

            // Update the in-memory cache
            users.put(user.getId(), user);

            logger.info("User updated successfully! User ID: "
                    + user.getId());

            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update user.", e);

            throw new LMSException("Failed to update user.", e);
        }
    }

    // The Singleton Pattern ensures that only one instance of UserManager
    // exists, allowing all parts of the application to access and manage
    // the same collection of users.

    /*
     * Whenever I need to access the UserManager instance, I use:
     * UserManager userManager = UserManager.getInstance();
     */

}
