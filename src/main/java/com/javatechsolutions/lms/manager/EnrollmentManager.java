package com.javatechsolutions.lms.manager;

import com.javatechsolutions.lms.dao.EnrollmentDAO;
import com.javatechsolutions.lms.dao.SqliteEnrollmentDAO;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.model.*;
import com.javatechsolutions.lms.observer.CacheObserver;
import com.javatechsolutions.lms.observer.CacheSubject;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EnrollmentManager implements CacheSubject {
    // In-memory cache for enrollments
    private final List<Enrollment> enrollmentList = new ArrayList<>();

    // DAO responsible for persistent enrollment storage
    private final EnrollmentDAO enrollmentDAO =
            new SqliteEnrollmentDAO();

    // Thread-safe list of registered observers
    private final List<CacheObserver> observers =
            new CopyOnWriteArrayList<>();

    // Create a logger for this class, using the fully qualified class name.
    private static final Logger logger =Logger.getLogger(EnrollmentManager.class.getName());

    //Singleton Pattern
    private static final EnrollmentManager instance=new EnrollmentManager();

    private EnrollmentManager(){
        logger.setLevel(Level.FINE); // Configure the logging level during initialization
    }

    public static EnrollmentManager getInstance(){
        return instance;
    }

    /*
     * Whenever I need to access the EnrollmentManager instance, I use:
     * EnrollmentManager enrollmentManager = EnrollmentManager.getInstance();
     */

    //Observer Pattern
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

    // Load persisted enrollments and reconnect them to cached objects
    public synchronized void initializeCache() throws LMSException {

        try {
            // Retrieve all persisted enrollments
            List<Enrollment> databaseEnrollments =
                    enrollmentDAO.findAllEnrollments();

            // Create a temporary list for the reconstructed enrollments
            List<Enrollment> loadedEnrollments = new ArrayList<>();

            for (Enrollment databaseEnrollment : databaseEnrollments) {

                // Retrieve the existing user from the user cache
                User user = UserManager.getInstance().findById(
                        databaseEnrollment.getStudent().getId());

                // Ensure that the user is a student
                if (!(user instanceof Student student)) {
                    throw new LMSException("Invalid student.");
                }

                // Retrieve the existing course from the course cache
                Course course = CourseManager.getInstance().findCourseById(
                        databaseEnrollment.getCourse().getId());

                // Reconstruct the enrollment using cached objects
                Enrollment enrollment = new Enrollment(
                        databaseEnrollment.getId(),
                        student,
                        course,
                        databaseEnrollment.getEnrollmentdate(),
                        databaseEnrollment.getRating()
                );

                // Restore completed lessons using their database IDs
                for (Lesson completedLesson :
                        databaseEnrollment.getCompletedLessons()) {

                    Lesson existingLesson = course.getLessons().stream()
                            .filter(lesson ->
                                    lesson.getId() == completedLesson.getId())
                            .findFirst()
                            .orElseThrow(() -> new LMSException(
                                    "Completed lesson not found."));

                    enrollment.markLessonAsCompleted(existingLesson);
                }

                // Add the reconstructed enrollment
                loadedEnrollments.add(enrollment);
            }

            // Replace the cache only after successful loading
            enrollmentList.clear();
            enrollmentList.addAll(loadedEnrollments);

            logger.info("Enrollment cache initialized successfully. Enrollments: "
                    + enrollmentList.size());

            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE,
                    "Failed to initialize enrollment cache.", e);

            throw new LMSException(
                    "Failed to initialize enrollment cache.", e);
        }
    }

    //a) Student in Kurs einschreiben
    // Enroll a student in a course and persist the enrollment
    public synchronized void enrollStudent(Student student, Course course)
            throws LMSException {

        // Validate the input parameters
        if (student == null || course == null) {
            throw new LMSException("Student or course cannot be null.");
        }

        // Check whether the student and course have been persisted
        if (student.getId() <= 0 || course.getId() <= 0) {
            throw new LMSException("Invalid student or course ID.");
        }

        // Prevent duplicate enrollments
        for (Enrollment existingEnrollment : enrollmentList) {
            if (existingEnrollment.getStudent().getId() == student.getId()
                    && existingEnrollment.getCourse().getId() == course.getId()) {

                logger.warning("Student already enrolled.");
                throw new LMSException(
                        "Student is already enrolled in this course!");
            }
        }

        // Create a new enrollment
        Enrollment enrollment = new Enrollment(student, course);

        try {
            // Save the enrollment in the database
            enrollmentDAO.saveEnrollment(enrollment);

            // Update the in-memory cache
            enrollmentList.add(enrollment);

            logger.info("Student successfully enrolled. Enrollment ID: "
                    + enrollment.getId());

            // Notify all registered observers
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to save enrollment.", e);

            throw new LMSException("Failed to save enrollment.", e);
        }
    }

    //a) Student aus Kurs ausschreiben
    // Remove an enrollment from the database and cache
    public synchronized void unenrollStudent(Student student, Course course)
            throws LMSException {

        // Retrieve the existing enrollment
        Enrollment enrollment = findEnrollment(student, course);

        try {
            // Delete the enrollment from the database
            enrollmentDAO.deleteEnrollment(enrollment.getId());

            // Remove the enrollment from the cache
            enrollmentList.remove(enrollment);

            logger.info("Student successfully unenrolled. Student ID: "
                    + student.getId()
                    + ", Course ID: " + course.getId());

            // Notify all registered observers
            notifyObservers();

        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to delete enrollment.", e);

            throw new LMSException("Failed to delete enrollment.", e);
        }
    }

    // Finds the matching enrollment and avoids code duplication by following the DRY principle.
    private Enrollment findEnrollment(Student student, Course course) throws LMSException{
        if (student == null || course == null) { //// Validate the input parameters
            logger.warning("Student or course cannot be null.");
            throw new IllegalArgumentException("Student or course cannot be null.");
        }
        for (Enrollment existingEnrollment : enrollmentList) {// Find the corresponding enrollment
            if ((existingEnrollment.getStudent().getId() == student.getId()) && (existingEnrollment.getCourse().getId() == course.getId())) {
                return existingEnrollment;
            }
        }
        logger.warning("Student not found in this course!");
        throw new LMSException("Student not found in this course!");
    }

    //c) Liste aller Einschreibungen für einen Kurs oder Studenten abrufen
    //Liste aller Einschreibungen für einen Kurs
    public synchronized List<Enrollment> getEnrollmentListByCourse(int courseId){
        logger.fine("Retrieving enrollments by course ID."+courseId);
        return enrollmentList.stream().filter(enrollment ->
                enrollment.getCourse().getId()==courseId).toList();
    }
    public synchronized List<Enrollment> getEnrollmentListByStudent(int studentId){
        logger.fine("Retrieving enrollments by student ID."+studentId);
        return enrollmentList.stream().filter(enrollment ->
                enrollment.getStudent().getId()==studentId).toList();
    }
    // Return a copy of all cached enrollments
    public synchronized List<Enrollment> getAllEnrollments() {
        return new ArrayList<>(enrollmentList);
    }

    //Fortgeschrittene Konzepte
    // 4. a)) Studenten können Kurse bewerten (1-5 Sterne)
    // Update the course rating in the database and cache
    public synchronized void rateCourse(Student student, Course course,
                                        Integer rating) throws LMSException {

        // Retrieve the existing enrollment
        Enrollment enrollment = findEnrollment(student, course);

        // Store the previous rating for rollback
        Integer previousRating = enrollment.getRating();

        // Validate and update the rating
        enrollment.setRating(rating);

        try {
            // Persist the updated rating
            enrollmentDAO.updateEnrollment(enrollment);

            logger.info("Rating updated for student ID: " + student.getId()
                    + ", Course ID: " + course.getId()
                    + ", Rating: " + rating);

            // Notify registered observers
            notifyObservers();

        } catch (SQLException e) {

            // Restore the previous rating if persistence fails
            enrollment.setRating(previousRating);

            logger.log(Level.SEVERE, "Failed to update rating.", e);

            throw new LMSException("Failed to update rating.", e);
        }
    }

    //b)Berechnung und Anzeige der Durchschnittsbewertung für jeden Kurs
    //Reviews average
    public synchronized double getAverageRating(int courseId){
        logger.fine("Calculating average rating for course ID: " + courseId);
        double result= getEnrollmentListByCourse(courseId).stream()     // Retrieve all enrollments associated with the specified course.
               .filter(enrollment -> enrollment.getRating()!=null) // Exclude students who have not rated the course yet.
               .mapToInt(Enrollment::getRating).average().orElse(0.0);
        logger.fine("Average rating for course ID: " + courseId
                + " is: " + result);
        return result;

    }

    // 5 a) Markieren von Lektionen als abgeschlossen in dem Kurs von einem Student
    // Finds the student's enrollment and marks the specified lesson as completed.
    // Mark a lesson as completed and persist the student's progress
    public synchronized void completeLesson(Student student, Course course,
                                            Lesson lesson) throws LMSException {

        // Validate the lesson
        if (lesson == null) {
            throw new LMSException("Lesson cannot be null.");
        }

        // Retrieve the existing enrollment
        Enrollment enrollment = findEnrollment(student, course);

        // Retrieve the corresponding cached lesson
        Lesson existingLesson = enrollment.getCourse().getLessons().stream()
                .filter(l -> l.getId() == lesson.getId())
                .findFirst()
                .orElseThrow(() -> new LMSException(
                        "The lesson does not belong to this course."));

        // Mark the lesson as completed
        enrollment.markLessonAsCompleted(existingLesson);

        try {
            // Persist the completed lesson
            enrollmentDAO.saveCompletedLesson(
                    enrollment.getId(), existingLesson.getId());

            logger.info("Lesson completed successfully. Student ID: "
                    + student.getId()
                    + ", Course ID: " + course.getId()
                    + ", Lesson ID: " + existingLesson.getId());

            // Notify registered observers
            notifyObservers();

        } catch (SQLException e) {

            // Restore the previous progress if persistence fails
            enrollment.removeCompletedLesson(existingLesson);

            logger.log(Level.SEVERE, "Failed to save completed lesson.", e);

            throw new LMSException("Failed to save completed lesson.", e);
        }
    }

    //5. b))
    // Finds the student's enrollment and returns the calculated course progress.
    public synchronized double getCourseProgress(Student student, Course course) throws LMSException{
        Enrollment enrollment=findEnrollment(student, course);
        // Retrieve the student's course progress
        double progress = enrollment.getProgress();
        // Log the calculated progress
        logger.fine("Progress for student ID: " + student.getId()
                + ", course ID: " + course.getId()
                + ": " + progress + "%");
        return progress;
    }

    // Removes a deleted lesson from all enrollments of the course.
    public synchronized void removeLessonFromEnrollments(Course course, Lesson lesson){
        // Validate the input parameters
        if (course == null || lesson == null) { //// Validate the input parameters
            logger.warning("Lesson or course cannot be null.");
            throw new IllegalArgumentException("Lesson or course cannot be null.");
        }
        // Validate the input parameters
        List<Enrollment> enrollmetList=getEnrollmentListByCourse(course.getId());
        for(Enrollment enrollment:enrollmetList){
            enrollment.removeCompletedLesson(lesson);  // Remove the lesson from each enrollment
        }
        // Log the successful update
        logger.info("Lesson removed successfully. Lesson ID: " + lesson.getId());
        notifyObservers();
    }
    // Remove cached enrollments associated with a deleted course
    public synchronized void removeEnrollmentsByCourse(int courseId) {

        enrollmentList.removeIf(enrollment ->
                enrollment.getCourse().getId() == courseId);

        notifyObservers();
    }

    // Remove cached enrollments associated with a deleted student
    public synchronized void removeEnrollmentsByStudent(int studentId) {

        enrollmentList.removeIf(enrollment ->
                enrollment.getStudent().getId() == studentId);

        notifyObservers();
    }
}
