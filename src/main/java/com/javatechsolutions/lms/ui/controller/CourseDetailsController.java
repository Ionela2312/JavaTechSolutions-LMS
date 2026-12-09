package com.javatechsolutions.lms.ui.controller;

import com.javatechsolutions.lms.ui.view.CourseDetailsView;
import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.model.Student;
import com.javatechsolutions.lms.model.Instructor;
import com.javatechsolutions.lms.model.Lesson;
import com.javatechsolutions.lms.manager.EnrollmentManager;
import com.javatechsolutions.lms.manager.CourseManager;
import com.javatechsolutions.lms.session.Session;
import com.javatechsolutions.lms.session.SessionManager;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.concurrency.UserActionQueue;
import com.javatechsolutions.lms.observer.CacheObserver;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.logging.Logger;

/**
 * Controller responsible for managing the course details screen.
 *
 * Connects the JavaFX user interface with the backend managers
 * and handles enrollment, unenrollment, lesson completion,
 * course ratings, lesson management and session validation.
 */
public class CourseDetailsController implements CacheObserver {

    private static final Logger logger =
            Logger.getLogger(CourseDetailsController.class.getName());

    // Reference to the graphical user interface
    private final CourseDetailsView view;

    // Currently selected course
    private final Course course;

    // Session of the authenticated user
    private final Session session;

    // Producer-consumer queue for asynchronous user actions
    private final UserActionQueue actionQueue;

    // Callback used to return to the course overview
    private final Runnable onBack;

    // Callback used to return to the login screen
    private final Runnable onLogout;

    // Singleton instance responsible for enrollment management
    private final EnrollmentManager enrollmentManager =
            EnrollmentManager.getInstance();

    // Singleton instance responsible for course management
    private final CourseManager courseManager =
            CourseManager.getInstance();

    // Singleton instance responsible for session management
    private final SessionManager sessionManager =
            SessionManager.getInstance();

    // Prevent simultaneous user actions during background processing
    private boolean processing = false;

    /**
     * Initializes the controller, connects event handlers
     * and loads the initial course information.
     */
    public CourseDetailsController(
            CourseDetailsView view,
            Course course,
            Session session,
            UserActionQueue actionQueue,
            Runnable onBack,
            Runnable onLogout) {

        // Initialize controller dependencies
        this.view = view;
        this.course = course;
        this.session = session;
        this.actionQueue = actionQueue;
        this.onBack = onBack;
        this.onLogout = onLogout;

        // Return to the course overview if the session is valid
        view.getBackButton().setOnAction(event -> {
            if (validateSession()) {
                onBack.run();
            }
        });

        // Register the enrollment event handler
        view.getEnrollButton().setOnAction(
                event -> handleEnrollment(true));

        // Register the unenrollment event handler
        view.getUnenrollButton().setOnAction(
                event -> handleEnrollment(false));

        // Register the lesson completion event handler
        view.getCompleteLessonButton().setOnAction(
                event -> handleCompleteLesson());

        // Register the course rating event handler
        view.getRateButton().setOnAction(
                event -> handleRating());

        // Register the instructor action handlers
        view.getAddLessonButton().setOnAction(
                event -> handleAddLesson());

        view.getDeleteLessonButton().setOnAction(
                event -> handleDeleteLesson());

        // Listen for changes in the selected lesson
        view.getLessonList().getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldLesson, newLesson) -> {

                    // Prevent access if the session has expired
                    if (!validateSession()) {
                        return;
                    }

                    // Clear the content if no lesson is selected
                    if (newLesson == null) {
                        view.getLessonContent().clear();

                    } else {

                        // Display the description and content
                        // of the selected lesson
                        view.getLessonContent().setText(
                                newLesson.getDescription()
                                        + "\n\n"
                                        + newLesson.getContent());
                    }

                    // Update the instructor buttons according
                    // to the current lesson selection
                    refreshInstructorActions();
                });

        // Configure the interface according to the user role
        configureRoleBasedActions();

        // Load the general course information
        displayCourseDetails();

        // Initialize enrollment status and learning progress
        refreshEnrollmentStatus();

        // Initialize instructor action buttons
        refreshInstructorActions();

        // Register the controller as an observer
        // of enrollment and course cache changes
        enrollmentManager.addObserver(this);
        courseManager.addObserver(this);

        // Remove both observers when the view is no longer displayed
        view.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {

                    if (newScene == null) {
                        enrollmentManager.removeObserver(this);
                        courseManager.removeObserver(this);
                    }
                });
    }

    /**
     * Checks whether the authenticated user is the instructor
     * who owns the currently selected course.
     *
     * @return true if the user owns the course
     */
    private boolean isCourseOwner() {

        return session.getUser() instanceof Instructor instructor
                && instructor.getId()
                == course.getInstructor().getId();
    }

    /**
     * Configures the visibility of the action buttons
     * according to the authenticated user's role.
     */
    private void configureRoleBasedActions() {

        boolean isStudent = session.getUser() instanceof Student;
        boolean isOwner = isCourseOwner();

        // Student actions are visible only to students
        setControlVisibility(view.getEnrollButton(), isStudent);
        setControlVisibility(view.getUnenrollButton(), isStudent);
        setControlVisibility(view.getCompleteLessonButton(), isStudent);
        setControlVisibility(view.getRatingBox(), isStudent);
        setControlVisibility(view.getRateButton(), isStudent);

        // Instructor actions are visible only to the course owner
        setControlVisibility(view.getAddLessonButton(), isOwner);
        setControlVisibility(view.getDeleteLessonButton(), isOwner);

        // Learning progress is displayed only to students
        setControlVisibility(view.getProgressLabel(), isStudent);
        setControlVisibility(view.getProgressBar(), isStudent);
    }

    /**
     * Changes the visibility of a JavaFX control and removes
     * it from the layout when it is hidden.
     */
    private void setControlVisibility(
            Control control, boolean visible) {

        control.setVisible(visible);
        control.setManaged(visible);
    }

    /**
     * Updates the instructor action buttons according to
     * course ownership, lesson selection and processing status.
     */
    private void refreshInstructorActions() {

        boolean isOwner = isCourseOwner();

        boolean lessonSelected = view.getLessonList()
                .getSelectionModel().getSelectedItem() != null;

        // Only the course owner can add lessons
        view.getAddLessonButton().setDisable(
                processing || !isOwner);

        // A lesson must be selected before it can be deleted
        view.getDeleteLessonButton().setDisable(
                processing || !isOwner || !lessonSelected);
    }

    /**
     * Transfers course information from the model
     * to the corresponding JavaFX components.
     */
    private void displayCourseDetails() {

        // Display the course title
        view.getTitleLabel().setText(course.getTitle());

        // Display the course description
        view.getDescriptionLabel().setText(
                course.getDescription());

        // Display the instructor's full name
        view.getInstructorLabel().setText(
                "Instructor: "
                        + course.getInstructor().getFirstName()
                        + " "
                        + course.getInstructor().getLastName());

        // Display the course category
        view.getCategoryLabel().setText(
                "Category: " + course.getCategory());

        // Display the course difficulty
        view.getDifficultyLabel().setText(
                "Difficulty: " + course.getDifficulty());

        // Format the course price with two decimal places
        view.getPriceLabel().setText(
                String.format("Price: %.2f €", course.getPrice()));

        // Load the course lessons
        refreshLessons();
    }

    /**
     * Refreshes the lesson list after changes in the course cache.
     * Preserves the selected lesson if it still exists.
     */
    private void refreshLessons() {

        Lesson selectedLesson = view.getLessonList()
                .getSelectionModel().getSelectedItem();

        // Avoid unnecessary list updates
        if (!view.getLessonList().getItems()
                .equals(course.getLessons())) {

            // Replace the current list with the updated lessons
            view.getLessonList().getItems().setAll(
                    course.getLessons());

            // Restore the previous selection if possible
            if (selectedLesson != null) {

                course.getLessons().stream()
                        .filter(lesson ->
                                lesson.getId()
                                        == selectedLesson.getId())
                        .findFirst()
                        .ifPresentOrElse(
                                lesson -> view.getLessonList()
                                        .getSelectionModel()
                                        .select(lesson),

                                () -> view.getLessonList()
                                        .getSelectionModel()
                                        .clearSelection()
                        );
            }
        }

        // Clear the content when no lesson is selected
        if (view.getLessonList().getSelectionModel()
                .getSelectedItem() == null) {

            view.getLessonContent().clear();
        }

        refreshInstructorActions();
    }

    /**
     * Refreshes the graphical interface according to the
     * current enrollment status, user role, rating and progress.
     */
    private void refreshEnrollmentStatus() {

        // Calculate the average rating of the selected course
        double averageRating =
                enrollmentManager.getAverageRating(course.getId());

        // Display the average rating or a default message
        view.getRatingLabel().setText(
                averageRating == 0
                        ? "Rating: Not rated yet"
                        : String.format(
                        "Rating: %.2f / 5", averageRating));

        // Only students can perform enrollment actions
        if (!(session.getUser() instanceof Student student)) {

            view.getEnrollButton().setDisable(true);
            view.getUnenrollButton().setDisable(true);
            view.getCompleteLessonButton().setDisable(true);
            view.getRatingBox().setDisable(true);
            view.getRateButton().setDisable(true);

            return;
        }

        // Retrieve the student's enrollment for the selected course
        var enrollment = enrollmentManager
                .getEnrollmentListByStudent(student.getId())
                .stream()
                .filter(item ->
                        item.getCourse().getId() == course.getId())
                .findFirst();

        // Check whether the student is enrolled
        boolean enrolled = enrollment.isPresent();

        // Prevent duplicate enrollment and simultaneous actions
        view.getEnrollButton().setDisable(
                processing || enrolled);

        // Allow unenrollment only if an enrollment exists
        view.getUnenrollButton().setDisable(
                processing || !enrolled);

        // Enable learning actions only for enrolled students
        view.getCompleteLessonButton().setDisable(
                processing || !enrolled);

        view.getRatingBox().setDisable(
                processing || !enrolled);

        view.getRateButton().setDisable(
                processing || !enrolled);

        // Restore the previously saved rating
        view.getRatingBox().setValue(
                enrollment.map(item -> item.getRating())
                        .orElse(null));

        // Retrieve the student's learning progress
        double progress = enrollment
                .map(item -> (double) item.getProgress())
                .orElse(0.0);

        // Convert the percentage into the range expected
        // by the JavaFX ProgressBar
        view.getProgressBar().setProgress(progress / 100.0);

        // Display the progress percentage
        view.getProgressLabel().setText(
                String.format("Progress: %.1f%%", progress));
    }

    /**
     * Handles enrollment and unenrollment requests.
     *
     * @param enroll true for enrollment, false for unenrollment
     */
    private void handleEnrollment(boolean enroll) {

        // Verify that the current session is still valid
        if (!validateSession()) {
            return;
        }

        // Only students can perform enrollment actions
        if (!(session.getUser() instanceof Student student)) {
            return;
        }

        // Execute the requested operation asynchronously
        executeUserAction(() -> {

            if (enroll) {

                // Create and persist a new enrollment
                enrollmentManager.enrollStudent(student, course);

            } else {

                // Remove the existing enrollment
                enrollmentManager.unenrollStudent(student, course);
            }

        }, enroll
                ? "Enrollment successful!"
                : "Unenrollment successful!");
    }

    /**
     * Marks the currently selected lesson as completed
     * and updates the student's learning progress.
     */
    private void handleCompleteLesson() {

        // Verify the user's session
        if (!validateSession()) {
            return;
        }

        // Restrict lesson completion to students
        if (!(session.getUser() instanceof Student student)) {
            return;
        }

        // Retrieve the selected lesson
        Lesson selectedLesson = view.getLessonList()
                .getSelectionModel().getSelectedItem();

        // Validate that a lesson has been selected
        if (selectedLesson == null) {

            view.getMessageLabel().setText(
                    "Please select a lesson.");
            return;
        }

        // Execute lesson completion in the background
        executeUserAction(() -> {

            enrollmentManager.completeLesson(
                    student, course, selectedLesson);

        }, "Lesson completed successfully!");
    }

    /**
     * Saves or updates the student's rating
     * for the currently selected course.
     */
    private void handleRating() {

        // Verify that the session is still valid
        if (!validateSession()) {
            return;
        }

        // Only students are allowed to rate courses
        if (!(session.getUser() instanceof Student student)) {
            return;
        }

        // Retrieve the selected rating
        Integer rating = view.getRatingBox().getValue();

        // Validate that a rating has been selected
        if (rating == null) {

            view.getMessageLabel().setText(
                    "Please select a rating between 1 and 5.");
            return;
        }

        // Save the rating asynchronously
        executeUserAction(() -> {

            enrollmentManager.rateCourse(
                    student, course, rating);

        }, "Rating saved successfully!");
    }

    /**
     * Opens a dialog that allows the course owner
     * to create and add a new lesson.
     */
    private void handleAddLesson() {

        // Verify the session and course ownership
        if (!validateSession() || !isCourseOwner() || processing) {
            return;
        }

        // Create a dialog that returns a Lesson object
        Dialog<Lesson> dialog = new Dialog<>();

        dialog.setTitle("Add Lesson");
        dialog.setHeaderText("Create a new course lesson");
        dialog.initOwner(view.getScene().getWindow());

        // Create the confirmation and cancellation buttons
        ButtonType addButtonType = new ButtonType(
                "Add Lesson", ButtonBar.ButtonData.OK_DONE);

        dialog.getDialogPane().getButtonTypes().addAll(
                addButtonType,
                ButtonType.CANCEL
        );

        // Create input fields for the lesson information
        TextField titleField = new TextField();
        titleField.setPromptText("Lesson title");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Lesson description");
        descriptionField.setPrefRowCount(3);
        descriptionField.setWrapText(true);

        TextArea contentField = new TextArea();
        contentField.setPromptText("Lesson content");
        contentField.setPrefRowCount(8);
        contentField.setWrapText(true);

        // Organize the input fields vertically
        VBox form = new VBox(
                10,
                new Label("Title:"),
                titleField,
                new Label("Description:"),
                descriptionField,
                new Label("Content:"),
                contentField
        );

        form.setPadding(new Insets(15));
        form.setPrefWidth(450);

        // Display the form inside the dialog
        dialog.getDialogPane().setContent(form);

        // Disable confirmation while the title or content is empty
        Button addButton = (Button) dialog.getDialogPane()
                .lookupButton(addButtonType);

        addButton.disableProperty().bind(
                javafx.beans.binding.Bindings.createBooleanBinding(
                        () -> titleField.getText().isBlank()
                                || contentField.getText().isBlank(),

                        titleField.textProperty(),
                        contentField.textProperty()
                )
        );

        // Convert the input values into a Lesson object
        // when the instructor confirms the dialog
        dialog.setResultConverter(buttonType -> {

            if (buttonType == addButtonType) {

                return new Lesson(
                        titleField.getText().trim(),
                        descriptionField.getText().trim(),
                        contentField.getText().trim()
                );
            }

            // Return null if the dialog was cancelled
            return null;
        });

        // Execute the backend operation only if the
        // instructor has confirmed the new lesson
        dialog.showAndWait().ifPresent(lesson -> {

            // Validate the session again after closing the dialog
            if (!validateSession() || !isCourseOwner()) {
                return;
            }

            executeUserAction(() -> {

                // Verify course ownership before modifying the course
                if (!isCourseOwner()) {
                    throw new LMSException("Access denied.");
                }

                // Save the lesson in the database
                // and update the course cache
                courseManager.addLessonToCourse(course, lesson);

            }, "Lesson added successfully!");
        });
    }

    /**
     * Deletes the currently selected lesson after
     * receiving confirmation from the course owner.
     */
    private void handleDeleteLesson() {

        // Verify the session and course ownership
        if (!validateSession() || !isCourseOwner() || processing) {
            return;
        }

        // Retrieve the selected lesson
        Lesson selectedLesson = view.getLessonList()
                .getSelectionModel().getSelectedItem();

        // Validate that a lesson has been selected
        if (selectedLesson == null) {

            view.getMessageLabel().setText(
                    "Please select a lesson to delete.");
            return;
        }

        // Create a confirmation dialog
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.initOwner(view.getScene().getWindow());
        confirmation.setTitle("Delete Lesson");
        confirmation.setHeaderText("Delete the selected lesson?");

        confirmation.setContentText(
                "Are you sure you want to delete \""
                        + selectedLesson.getTitle()
                        + "\"?\n\n"
                        + "The learning progress of enrolled "
                        + "students may also be affected."
        );

        // Execute deletion only after explicit confirmation
        confirmation.showAndWait().ifPresent(response -> {

            if (response != ButtonType.OK) {
                return;
            }

            // Validate the session again after confirmation
            if (!validateSession() || !isCourseOwner()) {
                return;
            }

            executeUserAction(() -> {

                // Verify course ownership before deletion
                if (!isCourseOwner()) {
                    throw new LMSException("Access denied.");
                }

                // Delete the lesson from the database and cache
                // and update the associated enrollment progress
                courseManager.deleteLessonFromCourse(
                        course, selectedLesson);

            }, "Lesson deleted successfully!");
        });
    }

    /**
     * Custom functional interface representing a user action.
     *
     * Unlike Runnable, this interface allows the action
     * to throw the checked LMSException.
     *
     * It supports both student and instructor operations.
     */
    @FunctionalInterface
    private interface UserAction {

        void execute() throws LMSException;
    }

    /**
     * Executes a user action asynchronously using
     * the Producer-Consumer Pattern.
     *
     * Centralizes background execution, exception handling
     * and GUI updates to avoid duplicated code.
     *
     * @param action the backend operation to execute
     * @param successMessage the message displayed after success
     */
    private void executeUserAction(
            UserAction action, String successMessage) {

        // Prevent simultaneous user actions
        if (processing) {
            return;
        }

        processing = true;

        // Disable all student action buttons
        view.getEnrollButton().setDisable(true);
        view.getUnenrollButton().setDisable(true);
        view.getCompleteLessonButton().setDisable(true);
        view.getRatingBox().setDisable(true);
        view.getRateButton().setDisable(true);

        // Disable instructor action buttons
        view.getAddLessonButton().setDisable(true);
        view.getDeleteLessonButton().setDisable(true);

        // Prevent navigation and lesson selection
        // while the current operation is running
        view.getBackButton().setDisable(true);
        view.getLessonList().setDisable(true);

        // Inform the user that an operation is being processed
        view.getMessageLabel().setText("Processing...");

        // Submit the operation to the thread-safe action queue
        actionQueue.submitAction(() -> {

            try {

                // Validate the session again because the action
                // may have been waiting in the queue
                sessionManager.getSession(session.getSessionId());

                // Execute the requested backend operation
                action.execute();

                // Update JavaFX components on the
                // JavaFX Application Thread
                Platform.runLater(() ->
                        view.getMessageLabel()
                                .setText(successMessage));

            } catch (LMSException | RuntimeException e) {

                // Display backend or unexpected runtime errors
                Platform.runLater(() ->
                        view.getMessageLabel()
                                .setText(e.getMessage()));

            } finally {

                // Restore the interface after background processing
                Platform.runLater(() -> {

                    processing = false;

                    // Ignore updates if the view is no longer displayed
                    if (view.getScene() == null) {
                        return;
                    }

                    // Restore navigation and lesson selection
                    view.getBackButton().setDisable(false);
                    view.getLessonList().setDisable(false);

                    // Refresh the interface only if the session
                    // is still valid
                    if (validateSession()) {

                        refreshLessons();
                        refreshEnrollmentStatus();
                        refreshInstructorActions();
                    }
                });
            }
        });
    }

    /**
     * Validates the current user session and updates
     * its last activity timestamp.
     *
     * If the session is invalid or expired, the user
     * is redirected to the login screen.
     *
     * @return true if the session is valid, otherwise false
     */
    private boolean validateSession() {

        try {

            // Retrieve and validate the session
            sessionManager.getSession(session.getSessionId());

            return true;

        } catch (LMSException e) {

            // Remove the invalid or expired session
            sessionManager.logout(session.getSessionId());

            // Display the login screen
            onLogout.run();

            return false;
        }
    }

    /**
     * Called automatically whenever the enrollment
     * or course cache changes.
     *
     * Ensures that graphical components are updated safely
     * on the JavaFX Application Thread.
     */
    @Override
    public void onCacheChanged() {

        logger.fine("Observer notified: Cache changed.");

        Platform.runLater(() -> {

            // Ignore notifications if the view is no longer displayed
            if (view.getScene() == null) {
                return;
            }

            // The finally block will refresh the interface
            // after the current background operation is finished
            if (processing) {
                return;
            }

            // Refresh course lessons, enrollment status,
            // rating, learning progress and instructor actions
            refreshLessons();
            refreshEnrollmentStatus();
            refreshInstructorActions();
        });
    }
}