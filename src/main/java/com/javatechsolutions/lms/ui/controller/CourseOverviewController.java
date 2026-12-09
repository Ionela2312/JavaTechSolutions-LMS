package com.javatechsolutions.lms.ui.controller;

import com.javatechsolutions.lms.ui.view.CourseOverviewView;
import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.model.Instructor;
import com.javatechsolutions.lms.manager.CourseManager;
import com.javatechsolutions.lms.session.Session;
import com.javatechsolutions.lms.session.SessionManager;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.concurrency.TaskExecutor;

import com.javatechsolutions.lms.filter.CategoryFilter;
import com.javatechsolutions.lms.filter.DifficultyFilter;
import com.javatechsolutions.lms.filter.PriceFilter;
import com.javatechsolutions.lms.model.Category;
import com.javatechsolutions.lms.model.Difficulty;
import com.javatechsolutions.lms.observer.CacheObserver;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CourseOverviewController implements CacheObserver {

    private static final Logger logger =
            Logger.getLogger(CourseOverviewController.class.getName());

    private final CourseOverviewView view;
    private final Session session;

    private final CourseManager courseManager =
            CourseManager.getInstance();

    private final SessionManager sessionManager =
            SessionManager.getInstance();

    private final Runnable onLogout;
    private final Consumer<Course> onCourseSelected;

    // Prevent simultaneous operations during background processing
    private boolean processing = false;

    public CourseOverviewController(
            CourseOverviewView view,
            Session session,
            Runnable onLogout,
            Consumer<Course> onCourseSelected) {

        this.view = view;
        this.session = session;
        this.onLogout = onLogout;
        this.onCourseSelected = onCourseSelected;

        // Display the authenticated user's name
        view.getWelcomeLabel().setText(
                "Welcome, " + session.getUser().getFirstName() + "!");

        // Register existing button event handlers
        view.getSearchButton().setOnAction(
                event -> handleSearch());

        view.getResetButton().setOnAction(
                event -> handleReset());

        view.getLogoutButton().setOnAction(
                event -> handleLogout());

        view.getDetailsButton().setOnAction(
                event -> handleCourseDetails());

        // Register instructor-specific event handlers
        view.getCreateCourseButton().setOnAction(
                event -> handleCreateCourse());

        view.getEditCourseButton().setOnAction(
                event -> handleEditCourse());

        view.getDeleteCourseButton().setOnAction(
                event -> handleDeleteCourse());

        // Update instructor buttons whenever the selection changes
        view.getCourseList().getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldCourse, newCourse) -> {

                    refreshInstructorActions();
                });

        // Configure button visibility according to the user role
        configureRoleBasedActions();

        // Load all available courses
        refreshCourses();

        // Initialize instructor button states
        refreshInstructorActions();

        // Register the controller as an observer of course changes
        courseManager.addObserver(this);

        // Remove the observer when the view is no longer displayed
        // to prevent memory leaks and unnecessary notifications
        view.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {

                    if (newScene == null) {
                        courseManager.removeObserver(this);
                    }
                });
    }

    /**
     * Configures the visibility of course management buttons
     * according to the authenticated user's role.
     */
    private void configureRoleBasedActions() {

        boolean isInstructor =
                session.getUser() instanceof Instructor;

        // Course management is available only to instructors
        setControlVisibility(
                view.getCreateCourseButton(), isInstructor);

        setControlVisibility(
                view.getEditCourseButton(), isInstructor);

        setControlVisibility(
                view.getDeleteCourseButton(), isInstructor);
    }

    /**
     * Changes the visibility of a JavaFX control and removes
     * it from the layout when hidden.
     */
    private void setControlVisibility(
            Control control, boolean visible) {

        control.setVisible(visible);
        control.setManaged(visible);
    }

    /**
     * Checks whether the authenticated instructor
     * owns the specified course.
     */
    private boolean isCourseOwner(Course course) {

        return course != null
                && course.getInstructor() != null
                && session.getUser() instanceof Instructor instructor
                && instructor.getId()
                == course.getInstructor().getId();
    }

    /**
     * Updates the instructor buttons according to the current
     * selection, course ownership and processing status.
     */
    private void refreshInstructorActions() {

        boolean isInstructor =
                session.getUser() instanceof Instructor;

        Course selectedCourse = view.getCourseList()
                .getSelectionModel().getSelectedItem();

        boolean isOwner = isCourseOwner(selectedCourse);

        // Instructors can create new courses
        view.getCreateCourseButton().setDisable(
                processing || !isInstructor);

        // Only the course owner can edit or delete a course
        view.getEditCourseButton().setDisable(
                processing || !isOwner);

        view.getDeleteCourseButton().setDisable(
                processing || !isOwner);
    }

    // Display all available courses
    public void refreshCourses() {

        if (!validateSession()) {
            return;
        }

        List<Course> courses = courseManager.getAllCourses();

        view.getCourseList().getItems().setAll(courses);

        refreshInstructorActions();
    }

    /**
     * Searches and filters available courses using
     * the existing filtering strategies.
     */
    private void handleSearch() {

        if (!validateSession()) {
            return;
        }

        try {

            // Read search and filter values
            String keyword = view.getSearchField().getText().trim();

            String category = view.getCategoryBox().getValue();
            String difficulty = view.getDifficultyBox().getValue();

            String minPriceText =
                    view.getMinPriceField().getText().trim();

            String maxPriceText =
                    view.getMaxPriceField().getText().trim();

            // Define default price limits
            double minPrice = minPriceText.isEmpty()
                    ? 0.0 : Double.parseDouble(minPriceText);

            double maxPrice = maxPriceText.isEmpty()
                    ? Double.MAX_VALUE
                    : Double.parseDouble(maxPriceText);

            // Create the price filter
            PriceFilter priceFilter =
                    new PriceFilter(minPrice, maxPrice);

            // Create the category filter if selected
            CategoryFilter categoryFilter =
                    "All categories".equals(category)
                            ? null
                            : new CategoryFilter(
                            Category.valueOf(category));

            // Create the difficulty filter if selected
            DifficultyFilter difficultyFilter =
                    "All difficulties".equals(difficulty)
                            ? null
                            : new DifficultyFilter(
                            Difficulty.valueOf(difficulty));

            // Search courses using the existing manager
            List<Course> courses = keyword.isEmpty()
                    ? courseManager.getAllCourses()
                    : courseManager.searchCourse(keyword);

            // Apply the selected filter strategies
            List<Course> filteredCourses = courses.stream()

                    .filter(course -> categoryFilter == null
                            || categoryFilter.matches(course))

                    .filter(course -> difficultyFilter == null
                            || difficultyFilter.matches(course))

                    .filter(priceFilter::matches)

                    .toList();

            // Update the course list
            view.getCourseList().getItems().setAll(filteredCourses);

            // Refresh the cells after course information changes
            view.getCourseList().refresh();

            view.getErrorLabel().setText("");

            refreshInstructorActions();

        } catch (NumberFormatException e) {

            view.getErrorLabel().setText(
                    "Please enter valid price values.");

        } catch (IllegalArgumentException | LMSException e) {

            view.getErrorLabel().setText(e.getMessage());
        }
    }

    // Reset all search and filter fields
    private void handleReset() {

        view.getSearchField().clear();

        view.getCategoryBox().setValue("All categories");
        view.getDifficultyBox().setValue("All difficulties");

        view.getMinPriceField().clear();
        view.getMaxPriceField().clear();

        view.getErrorLabel().setText("");
        view.getSuccessLabel().setText("");

        refreshCourses();
    }

    // Open the selected course
    private void handleCourseDetails() {

        if (!validateSession() || processing) {
            return;
        }

        Course selectedCourse = view.getCourseList()
                .getSelectionModel().getSelectedItem();

        if (selectedCourse == null) {

            view.getErrorLabel().setText(
                    "Please select a course.");
            return;
        }

        onCourseSelected.accept(selectedCourse);
    }

    /**
     * Opens the course creation dialog and saves the new course
     * using the authenticated instructor as its owner.
     */
    private void handleCreateCourse() {

        // Validate the session and user role
        if (!validateSession() || processing) {
            return;
        }

        if (!(session.getUser() instanceof Instructor instructor)) {
            return;
        }

        // Passing null indicates that a new course is created
        showCourseDialog(null, instructor).ifPresent(newCourse -> {

            // Validate the session again after closing the dialog
            if (!validateSession()) {
                return;
            }

            // Execute course creation in the background
            executeCourseAction(() -> {

                courseManager.addCourse(newCourse);

            }, "Course created successfully!");
        });
    }

    /**
     * Opens the course editing dialog for the selected course.
     * Only the instructor who owns the course may modify it.
     */
    private void handleEditCourse() {

        if (!validateSession() || processing) {
            return;
        }

        Course selectedCourse = view.getCourseList()
                .getSelectionModel().getSelectedItem();

        // Validate course selection
        if (selectedCourse == null) {

            view.getErrorLabel().setText(
                    "Please select a course.");
            return;
        }

        // Verify course ownership
        if (!isCourseOwner(selectedCourse)) {

            view.getErrorLabel().setText(
                    "You can only edit your own courses.");
            return;
        }

        // Open the dialog with the existing course information
        showCourseDialog(
                selectedCourse,
                selectedCourse.getInstructor()
        ).ifPresent(updatedCourse -> {

            if (!validateSession()) {
                return;
            }

            // Execute the update in the background
            executeCourseAction(() -> {

                // Retrieve the current course from the cache
                Course existingCourse = courseManager
                        .findCourseById(updatedCourse.getId());

                // Verify ownership again before modifying the course
                if (!isCourseOwner(existingCourse)) {

                    throw new LMSException("Access denied.");
                }

                // Persist the updated course information
                courseManager.updateCourse(updatedCourse);

            }, "Course updated successfully!");
        });
    }

    /**
     * Opens a confirmation dialog and deletes the selected
     * course if the authenticated instructor owns it.
     */
    private void handleDeleteCourse() {

        if (!validateSession() || processing) {
            return;
        }

        Course selectedCourse = view.getCourseList()
                .getSelectionModel().getSelectedItem();

        // Validate course selection
        if (selectedCourse == null) {

            view.getErrorLabel().setText(
                    "Please select a course.");
            return;
        }

        // Verify course ownership
        if (!isCourseOwner(selectedCourse)) {

            view.getErrorLabel().setText(
                    "You can only delete your own courses.");
            return;
        }

        // Create a confirmation dialog
        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.initOwner(view.getScene().getWindow());

        confirmation.setTitle("Delete Course");

        confirmation.setHeaderText(
                "Delete the selected course?");

        confirmation.setContentText(
                "Are you sure you want to delete \""
                        + selectedCourse.getTitle()
                        + "\"?\n\n"
                        + "All associated lessons, enrollments, "
                        + "ratings and learning progress "
                        + "will also be deleted.\n\n"
                        + "This action cannot be undone."
        );

        // Continue only if the instructor confirms deletion
        confirmation.showAndWait().ifPresent(response -> {

            if (response != ButtonType.OK) {
                return;
            }

            // Validate the session again after confirmation
            if (!validateSession()) {
                return;
            }

            // Execute course deletion in the background
            executeCourseAction(() -> {

                // Retrieve the current course from the cache
                Course existingCourse = courseManager
                        .findCourseById(selectedCourse.getId());

                // Verify ownership again before deletion
                if (!isCourseOwner(existingCourse)) {

                    throw new LMSException("Access denied.");
                }

                // Delete the course using its database ID
                courseManager.deleteCourse(
                        selectedCourse.getId());

            }, "Course deleted successfully!");
        });
    }

    /**
     * Displays a reusable dialog for creating or editing a course.
     *
     * @param existingCourse null for creation, otherwise the course
     *                       that should be edited
     * @param instructor the owner of the course
     * @return the created or updated course, if confirmed
     */
    private Optional<Course> showCourseDialog(
            Course existingCourse,
            Instructor instructor) {

        // Determine whether the dialog is used for editing
        boolean editing = existingCourse != null;

        // Create a dialog that returns a Course object
        Dialog<Course> dialog = new Dialog<>();

        dialog.initOwner(view.getScene().getWindow());

        dialog.setTitle(
                editing ? "Edit Course" : "Create Course");

        dialog.setHeaderText(
                editing
                        ? "Update course information"
                        : "Create a new course");

        // Create the confirmation button
        ButtonType saveButtonType = new ButtonType(
                editing ? "Save Changes" : "Create Course",
                ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButtonType,
                ButtonType.CANCEL
        );

        // Create input fields
        TextField titleField = new TextField();
        titleField.setPromptText("Course title");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Course description");
        descriptionField.setWrapText(true);
        descriptionField.setPrefRowCount(4);

        // Populate the category ComboBox using the enum values
        ComboBox<Category> categoryField = new ComboBox<>();

        categoryField.getItems().setAll(Category.values());
        categoryField.setValue(Category.PROGRAMMING);

        // Populate the difficulty ComboBox using the enum values
        ComboBox<Difficulty> difficultyField = new ComboBox<>();

        difficultyField.getItems().setAll(Difficulty.values());
        difficultyField.setValue(Difficulty.BEGINNER);

        // Create the price input field
        TextField priceField = new TextField();
        priceField.setPromptText("Course price in EUR");
        priceField.setText("0.00");

        // Display the instructor assigned to the course
        Label instructorLabel = new Label(
                instructor.getFirstName()
                        + " "
                        + instructor.getLastName()
        );

        // Display validation errors inside the dialog
        Label validationLabel = new Label();

        validationLabel.setStyle("-fx-text-fill: red;");
        validationLabel.setWrapText(true);

        // Load the existing course information when editing
        if (editing) {

            titleField.setText(existingCourse.getTitle());

            descriptionField.setText(
                    existingCourse.getDescription());

            categoryField.setValue(
                    existingCourse.getCategory());

            difficultyField.setValue(
                    existingCourse.getDifficulty());

            priceField.setText(
                    String.valueOf(existingCourse.getPrice()));
        }

        // Organize all form components vertically
        VBox form = new VBox(
                10,
                new Label("Title:"),
                titleField,

                new Label("Description:"),
                descriptionField,

                new Label("Category:"),
                categoryField,

                new Label("Difficulty:"),
                difficultyField,

                new Label("Price (€):"),
                priceField,

                new Label("Instructor:"),
                instructorLabel,

                validationLabel
        );

        form.setPadding(new Insets(15));
        form.setPrefWidth(450);

        dialog.getDialogPane().setContent(form);

        // Retrieve the confirmation button
        Button saveButton = (Button) dialog.getDialogPane()
                .lookupButton(saveButtonType);

        // Validate input before allowing the dialog to close
        saveButton.addEventFilter(
                javafx.event.ActionEvent.ACTION, event -> {

                    validationLabel.setText("");

                    // Validate the course title
                    if (titleField.getText().isBlank()) {

                        validationLabel.setText(
                                "Course title cannot be empty.");

                        event.consume();
                        return;
                    }

                    // Validate the selected category and difficulty
                    if (categoryField.getValue() == null
                            || difficultyField.getValue() == null) {

                        validationLabel.setText(
                                "Please select a category and difficulty.");

                        event.consume();
                        return;
                    }

                    try {

                        // Accept both decimal points and commas
                        double price = Double.parseDouble(
                                priceField.getText()
                                        .trim()
                                        .replace(',', '.'));

                        // Reject negative or non-finite prices
                        if (!Double.isFinite(price) || price < 0) {

                            validationLabel.setText(
                                    "Price must be a finite, "
                                            + "non-negative number.");

                            event.consume();
                        }

                    } catch (NumberFormatException e) {

                        validationLabel.setText(
                                "Please enter a valid price.");

                        // Prevent the dialog from closing
                        event.consume();
                    }
                });

        // Convert the validated form values into a Course object
        dialog.setResultConverter(buttonType -> {

            // Return null when the operation is cancelled
            if (buttonType != saveButtonType) {
                return null;
            }

            // Retrieve the validated input values
            String title = titleField.getText().trim();

            String description =
                    descriptionField.getText().trim();

            Category category = categoryField.getValue();

            Difficulty difficulty = difficultyField.getValue();

            double price = Double.parseDouble(
                    priceField.getText()
                            .trim()
                            .replace(',', '.'));

            if (editing) {

                // Create a separate object with the existing ID.
                // The cached course is not modified until
                // the database update succeeds.
                return new Course(
                        existingCourse.getId(),
                        title,
                        description,
                        instructor,
                        category,
                        difficulty,
                        price
                );
            }

            // Create a new course without a database ID.
            // SQLite will generate the ID during persistence.
            return new Course(
                    title,
                    description,
                    instructor,
                    category,
                    difficulty,
                    price
            );
        });

        // Display the dialog and return the confirmed result
        return dialog.showAndWait();
    }

    /**
     * Functional interface representing a course management action.
     *
     * Unlike Runnable, this interface allows the action
     * to throw the checked LMSException.
     */
    @FunctionalInterface
    private interface CourseAction {

        void execute() throws LMSException;
    }

    /**
     * Executes course management operations asynchronously
     * using the existing TaskExecutor.
     *
     * Centralizes background execution, exception handling
     * and graphical interface updates.
     */
    private void executeCourseAction(
            CourseAction action,
            String successMessage) {

        // Prevent simultaneous operations
        if (processing) {
            return;
        }

        processing = true;

        // Clear previous messages
        view.getErrorLabel().setText("");
        view.getSuccessLabel().setText("Processing...");

        // Disable the interface during background processing
        setProcessingControls(true);

        try {

            // Submit the operation to the existing ExecutorService
            TaskExecutor.submit(() -> {

                String errorMessage = null;

                try {

                    // Validate the session again before execution
                    Session activeSession = sessionManager
                            .getSession(session.getSessionId());

                    // Only instructors may manage courses
                    if (!(activeSession.getUser()
                            instanceof Instructor)) {

                        throw new LMSException("Access denied.");
                    }

                    // Execute the requested backend operation
                    action.execute();

                } catch (LMSException | RuntimeException e) {

                    logger.log(
                            Level.WARNING,
                            "Course operation failed.",
                            e
                    );

                    errorMessage = e.getMessage() != null
                            ? e.getMessage()
                            : "Course operation failed.";
                }

                // Store the result for use inside the lambda
                String finalErrorMessage = errorMessage;

                // Update JavaFX components on the
                // JavaFX Application Thread
                Platform.runLater(() -> {

                    processing = false;

                    // Ignore updates if the view is no longer displayed
                    if (view.getScene() == null) {
                        return;
                    }

                    // Restore the interface
                    setProcessingControls(false);

                    // Verify that the session is still valid
                    if (!validateSession()) {
                        return;
                    }

                    // Refresh the list using the current search filters
                    handleSearch();

                    if (finalErrorMessage == null) {

                        // Display the successful operation message
                        view.getSuccessLabel().setText(
                                successMessage);

                    } else {

                        // Display the error message
                        view.getSuccessLabel().setText("");

                        view.getErrorLabel().setText(
                                finalErrorMessage);
                    }

                    refreshInstructorActions();
                });
            });

        } catch (RuntimeException e) {

            // Restore the interface if task submission fails
            processing = false;

            setProcessingControls(false);

            view.getSuccessLabel().setText("");

            view.getErrorLabel().setText(
                    "Unable to submit the course operation.");

            logger.log(
                    Level.SEVERE,
                    "Task submission failed.",
                    e
            );
        }
    }

    /**
     * Disables or restores interactive controls during
     * asynchronous course management operations.
     */
    private void setProcessingControls(boolean disabled) {

        // Disable navigation and course selection
        view.getLogoutButton().setDisable(disabled);
        view.getDetailsButton().setDisable(disabled);
        view.getCourseList().setDisable(disabled);

        // Disable search and filter controls
        view.getSearchButton().setDisable(disabled);
        view.getResetButton().setDisable(disabled);

        view.getSearchField().setDisable(disabled);
        view.getCategoryBox().setDisable(disabled);
        view.getDifficultyBox().setDisable(disabled);

        view.getMinPriceField().setDisable(disabled);
        view.getMaxPriceField().setDisable(disabled);

        // Update instructor-specific button states
        refreshInstructorActions();
    }

    // Validate the session and update its activity
    private boolean validateSession() {

        try {

            sessionManager.getSession(session.getSessionId());

            return true;

        } catch (LMSException e) {

            handleLogout();

            return false;
        }
    }

    // End the current session
    private void handleLogout() {

        sessionManager.logout(session.getSessionId());

        onLogout.run();
    }

    /**
     * Called automatically whenever the course cache changes.
     *
     * Updates the course list on the JavaFX Application Thread
     * while preserving the currently selected search filters.
     */
    @Override
    public void onCacheChanged() {

        logger.fine("Observer notified: Course cache changed.");

        Platform.runLater(() -> {

            // Ignore notifications if the view is no longer displayed
            if (view.getScene() == null) {
                return;
            }

            // The background operation will refresh the interface
            // after processing has finished
            if (processing) {
                return;
            }

            // Refresh the course list using the current search filters
            handleSearch();

            refreshInstructorActions();
        });
    }
}