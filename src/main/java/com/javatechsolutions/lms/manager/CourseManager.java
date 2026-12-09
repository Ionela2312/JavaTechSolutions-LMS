package com.javatechsolutions.lms.manager;

import com.javatechsolutions.lms.dao.CourseDAO;
import com.javatechsolutions.lms.dao.LessonDAO;
import com.javatechsolutions.lms.dao.SqliteCourseDAO;
import com.javatechsolutions.lms.dao.SqliteLessonDAO;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.filter.CourseFilter;
import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.model.Lesson;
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
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class CourseManager implements CacheSubject {

    // In-memory cache for courses
    private final Map<Integer, Course> courses = new HashMap<>();

    // DAOs responsible for persistent storage
    private final CourseDAO courseDAO = new SqliteCourseDAO();
    private final LessonDAO lessonDAO = new SqliteLessonDAO();

    // Thread-safe list of registered observers
    private final List<CacheObserver> observers =
            new CopyOnWriteArrayList<>();

    // Create a logger for this class, using the fully qualified class name.
    private static final Logger logger =Logger.getLogger(CourseManager.class.getName());

    //Singleton Pattern
    private static final CourseManager instance=new CourseManager(); // The instance belongs to the class, not to an individual object.

    // Prevent the creation of additional instances from outside the class.
    private CourseManager(){//for Singleton Pattern
        logger.setLevel(Level.INFO); // Configure the logging level during initialization
    }

    public static CourseManager getInstance(){
        return instance;
    }

    /*
     * Whenever I need to access the CourseManager instance, I use:
     * CourseManager courseManager = CourseManager.getInstance();
     */

    @Override
    public void addObserver(CacheObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(CacheObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {

        // Notify all registered observers about cache changes
        for (CacheObserver observer : observers) {
            try {
                observer.onCacheChanged();
            } catch (RuntimeException e) {
                logger.log(Level.WARNING,
                        "Observer notification failed.", e);
            }
        }
    }

    // Load all courses and their lessons into the in-memory cache
    public synchronized void initializeCache() throws LMSException{

        try {
            // Retrieve all persisted courses
            List<Course> databaseCourses = courseDAO.findAllCourses();

            // Create a temporary map for the loaded courses
            Map<Integer, Course> loadedCourses = new HashMap<>();

            // Load the lessons for each course
            for (Course course : databaseCourses) {

                List<Lesson> lessons =
                        lessonDAO.findLessonsByCourse(course.getId());

                // Restore the course lessons
                course.getLessons().addAll(lessons);

                // Store the reconstructed course
                loadedCourses.put(course.getId(), course);
            }

            // Replace the cache only after successful loading
            courses.clear();
            courses.putAll(loadedCourses);

            logger.info("Course cache initialized successfully. Courses: "
                    + courses.size());

            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE,
                    "Failed to initialize course cache.", e);

            throw new LMSException(
                    "Failed to initialize course cache.", e);
        }
    }

    // add course
    // Save a new course in the database and update the cache
    public synchronized void addCourse(Course course) throws LMSException {

        // Validate the course object
        if (course == null) {
            throw new LMSException("Course cannot be null.");
        }

        // Ensure that the course has not already been persisted
        if (course.getId() != 0) {
            throw new LMSException("Course already has an ID.");
        }

        // Validate the associated instructor
        if (course.getInstructor() == null ||
                course.getInstructor().getId() <= 0) {
            throw new LMSException("Invalid instructor.");
        }

        // Ensure that the course is saved before adding lessons
        if (!course.getLessons().isEmpty()) {
            throw new LMSException("Save the course before adding lessons.");
        }

        try {
            // Save the course and retrieve its generated database ID
            courseDAO.saveCourse(course);

            // Update the in-memory cache
            courses.put(course.getId(), course);

            logger.info("Course added successfully! Course ID: "
                    + course.getId());

            // Notify all registered observers
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save course.", e);

            throw new LMSException("Failed to save course.", e);
        }
    }

    // delete course
    // Delete a course from the database and update the cache
    public synchronized void deleteCourse(int id) throws LMSException {

        // Check whether the course exists
        if (!courses.containsKey(id)) {
            logger.warning("Course ID not found! Course ID: " + id);
            throw new LMSException("Course ID not found!");
        }

        try {
            // Delete the course from the database
            courseDAO.deleteCourse(id);

            // Remove the course from the cache
            courses.remove(id);
            //Remove associated enrollments from the enrollment cache
            EnrollmentManager.getInstance().removeEnrollmentsByCourse(id);

            logger.info("Course removed successfully! Course ID: " + id);

            // Notify all registered observers
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete course.", e);

            throw new LMSException("Failed to delete course.", e);
        }
    }
    //  Find course by ID
    public  synchronized Course findCourseById(int id) throws LMSException{
        if(courses.containsKey(id)){
            logger.fine("Course ID found! Course ID: "+id);
            return courses.get(id);
        }else{
            logger.warning("Course ID not found!  Course ID: " + id);
            throw new LMSException("Course ID not found!");
        }
    }
    // Find courses by title
    public  synchronized List<Course> findCourseByTitle(String title){
        List<Course> result=new ArrayList<>();
        for(Course course:courses.values()){
            if(course.getTitle().equalsIgnoreCase(title)){
                result.add(course);
                logger.fine("Course found! Course ID: " + course.getId());
            }
        }
        logger.fine("Number of courses found: " + result.size());
        return result;
    }
    //List all courses
    public  synchronized List<Course> getAllCourses(){
        logger.fine("Retrieving all courses.");
        return new ArrayList<>(courses.values());
    }

    //a) Suche nach Kurstitel oder Beschreibung
    public  synchronized List<Course> searchCourse(String keyword) throws LMSException {
        if (keyword == null || keyword.isBlank()) {
            logger.warning("Search keyword cannot be null or blank.");
            throw new LMSException("Search keyword cannot be null or blank.");
        }
        List<Course> result= courses.values().stream().filter(course-> course.getTitle().toLowerCase().contains(keyword.toLowerCase())||
                                                                                (course.getDescription() != null &&
                                                                                        course.getDescription().toLowerCase().contains(keyword.toLowerCase()))).toList();
        logger.fine("Number of courses found: " + result.size());
        return result;
    }

    //b) Verwendung von regulären Ausdrücken für flexiblere Suchen
    public List<Course> searchCourseByRegex(String regex) throws LMSException {

        // Check whether the regular expression is null, empty or contains only whitespace.
        if (regex== null || regex.isBlank()) {
            // Log a warning about the invalid search input.
            logger.warning("Search keyword cannot be null or blank.");
            // Throw a custom exception to stop the search.
            throw new LMSException("Search keyword cannot be null or blank.");
        }

        // Declare the Pattern variable outside the try block
        // so that it can also be accessed later in the Stream.
        Pattern pattern;
        try{
            // Compile the regular expression and enable case-insensitive searching.
            pattern=Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        }catch (PatternSyntaxException e){
            // Log a warning if the regular expression has invalid syntax.
            logger.warning("Invalid regular expression.");

            // Throw a custom exception while preserving the original cause.
            // This technique is called Exception Chaining.
            throw new LMSException("Invalid regular expression.", e );
        }

        // Create a Stream from all Course objects stored in the HashMap.
        List<Course> result=courses.values().stream()

                // Check whether the course title contains a match for the regex.
                .filter(course -> pattern.matcher(course.getTitle()).find()||

                // Alternatively, check the course description.
                // First, ensure that the description is not null.
                // Then, search for a match using the regular expression.
                (course.getDescription() != null && pattern.matcher(course.getDescription()).find()))

                // Collect all matching courses into an unmodifiable List.
                .toList();

        // Log the total number of matching courses for debugging purposes.
        logger.fine("Number of courses found: " + result.size());

        return result;
    }

    // Filters courses using the provided filtering strategy.
    public  synchronized List<Course> filterCourses(CourseFilter filter){
        if (filter == null) {           // Validate that the provided filtering strategy is not null.
            logger.warning("Course filter cannot be null.");         // Log a warning about the invalid filtering strategy.
            throw new IllegalArgumentException("Course filter cannot be null.");
        }
        List<Course> result= courses.values().stream().filter(filter::matches).toList(); //// Create a Stream from all Course objects stored in the HashMap.
        logger.fine("Number of filtered courses: " + result.size());
        return result; // Return the list of courses that satisfy the filtering criteria.
    }

    // Deletes a lesson from the course and updates all associated enrollments.
    // Delete a lesson from the database and update the cache
    public synchronized void deleteLessonFromCourse(Course course, Lesson lesson)
            throws LMSException {

        // Validate the input parameters
        if (course == null || lesson == null) {
            throw new LMSException("Course or lesson cannot be null.");
        }

        // Retrieve the existing course from the cache
        Course existingCourse = findCourseById(course.getId());

        // Find the corresponding lesson in the course
        Lesson existingLesson = existingCourse.getLessons().stream()
                .filter(l -> l.getId() == lesson.getId())
                .findFirst()
                .orElseThrow(() -> new LMSException(
                        "The lesson does not belong to this course."));

        try {
            // Delete the lesson from the database
            lessonDAO.deleteLesson(existingLesson.getId());

            // Remove the lesson from the course cache
            existingCourse.deleteLesson(existingLesson);

            // Update the associated enrollment progress
            EnrollmentManager.getInstance()
                    .removeLessonFromEnrollments(existingCourse, existingLesson);

            logger.info("Lesson deleted successfully. Course ID: "
                    + existingCourse.getId()
                    + ", Lesson ID: " + existingLesson.getId());

            // Notify all registered observers
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete lesson.", e);

            throw new LMSException("Failed to delete lesson.", e);
        }
    }

    // Update an existing course in the database and cache
    public synchronized void updateCourse(Course course)
            throws LMSException {

        // Validate the course object
        if (course == null) {
            throw new LMSException("Course cannot be null.");
        }

        // Check whether the course exists
        Course existingCourse = findCourseById(course.getId());

        try {
            // Update the course in the database
            courseDAO.updateCourse(course);

            // Update the existing cached course
            existingCourse.setTitle(course.getTitle());
            existingCourse.setDescription(course.getDescription());
            existingCourse.setInstructor(course.getInstructor());
            existingCourse.setCategory(course.getCategory());
            existingCourse.setDifficulty(course.getDifficulty());
            existingCourse.setPrice(course.getPrice());

            logger.info("Course updated successfully! Course ID: "
                    + course.getId());

            // Notify all registered observers
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to update course.", e);

            throw new LMSException("Failed to update course.", e);
        }
    }

    // Add a new lesson to an existing course
    public synchronized void addLessonToCourse(Course course, Lesson lesson)
            throws LMSException {

        // Validate the input parameters
        if (course == null || lesson == null) {
            throw new LMSException("Course or lesson cannot be null.");
        }

        // Retrieve the existing course from the cache
        Course existingCourse = findCourseById(course.getId());

        // Ensure that the lesson has not already been persisted
        if (lesson.getId() != 0) {
            throw new LMSException("Lesson already has an ID.");
        }

        try {
            // Save the lesson at the end of the course
            lessonDAO.saveLessonAtEnd(lesson, existingCourse.getId());

            // Update the course in the cache
            existingCourse.getLessons().add(lesson);

            logger.info("Lesson added successfully. Course ID: "
                    + existingCourse.getId()
                    + ", Lesson ID: " + lesson.getId());

            // Notify all registered observers
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save lesson.", e);

            throw new LMSException("Failed to save lesson.", e);
        }
    }
}


/*
 * Logging levels used in this class:
 *
 * INFO: Used to log important actions completed successfully,
 * such as adding or removing users, courses, and enrollments.
 *
 * WARNING: Used to log unexpected situations or failed operations,
 * such as duplicate entries or missing objects.
 *
 * FINE: Used to log detailed information for debugging purposes,
 * such as searching, filtering, and retrieving data.
 *
 * The configured logging level determines which messages
 * are displayed in the console.
 */
/*
 * The method filterCourses uses the Strategy Design Pattern to support
 * different course filtering criteria, such as category,
 * difficulty and price.
 *
 * The filtering logic is delegated to the provided CourseFilter
 * implementation, allowing new filtering strategies to be added
 * without modifying the CourseManager class.
 *
 * This approach follows the Open/Closed Principle (SOLID)
 * and improves flexibility, maintainability and extensibility.
 */
