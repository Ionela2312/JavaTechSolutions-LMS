package com.javatechsolutions.lms.ui.controller;

import com.javatechsolutions.lms.ui.view.RegistrationView;
import com.javatechsolutions.lms.model.User;
import com.javatechsolutions.lms.model.Student;
import com.javatechsolutions.lms.model.Instructor;
import com.javatechsolutions.lms.manager.UserManager;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.concurrency.TaskExecutor;

import javafx.application.Platform;
import javafx.scene.control.Alert;

public class RegistrationController {

    private final RegistrationView view;

    private final UserManager userManager =
            UserManager.getInstance();

    private final Runnable onBack;

    public RegistrationController(RegistrationView view,
                                  Runnable onBack) {

        this.view = view;
        this.onBack = onBack;

        // Register button event handlers
        view.getRegisterButton().setOnAction(
                event -> handleRegistration());

        view.getBackButton().setOnAction(
                event -> onBack.run());
    }

    private void handleRegistration() {

        // Read user input
        String firstName = view.getFirstNameField().getText().trim();
        String lastName = view.getLastNameField().getText().trim();
        String email = view.getEmailField().getText().trim();
        String password = view.getPasswordField().getText();

        String role = view.getRoleBox().getValue();

        String studentNumber = view.getStudentNumberField()
                .getText().trim();

        String specialization = view.getSpecializationField()
                .getText().trim();

        String qualification = view.getQualificationField()
                .getText().trim();

        // Validate mandatory fields
        if (firstName.isEmpty() || lastName.isEmpty()
                || email.isEmpty() || password.isBlank()) {

            view.getErrorLabel().setText(
                    "Please complete all required fields.");
            return;
        }

        // Validate email format
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            view.getErrorLabel().setText(
                    "Please enter a valid email address.");
            return;
        }

        // Validate student-specific fields
        if ("Student".equals(role) && studentNumber.isEmpty()) {

            view.getErrorLabel().setText(
                    "Please enter your student number.");
            return;
        }

        // Validate instructor-specific fields
        if ("Instructor".equals(role)
                && (specialization.isEmpty()
                || qualification.isEmpty())) {

            view.getErrorLabel().setText(
                    "Please enter your specialization and qualification.");
            return;
        }

        view.getErrorLabel().setText("");

        // Prevent multiple registration requests
        view.getRegisterButton().setDisable(true);
        view.getBackButton().setDisable(true);

        // Perform registration on a background thread
        TaskExecutor.submit(() -> {

            try {
                User user;

                // Create a user based on the selected role
                if ("Student".equals(role)) {

                    int number = Integer.parseInt(studentNumber);

                    if (number <= 0) {
                        throw new IllegalArgumentException(
                                "Student number must be positive.");
                    }

                    user = new Student(
                            firstName,
                            lastName,
                            email,
                            password,
                            number
                    );

                } else {

                    user = new Instructor(
                            firstName,
                            lastName,
                            email,
                            password,
                            specialization,
                            qualification
                    );
                }

                // Save the user in the database and update the cache
                userManager.addUser(user);

                // Display confirmation on the JavaFX thread
                Platform.runLater(() -> {

                    view.getPasswordField().clear();

                    Alert alert = new Alert(
                            Alert.AlertType.INFORMATION);

                    alert.setTitle("Registration");
                    alert.setHeaderText("Registration successful!");
                    alert.setContentText(
                            "You can now log in with your account.");

                    alert.showAndWait();

                    // Return to the login screen
                    onBack.run();
                });

            } catch (NumberFormatException e) {

                Platform.runLater(() ->
                        view.getErrorLabel().setText(
                                "Student number must be an integer."));

            } catch (LMSException | IllegalArgumentException e) {

                Platform.runLater(() ->
                        view.getErrorLabel().setText(e.getMessage()));

            } finally {

                Platform.runLater(() -> {
                    view.getRegisterButton().setDisable(false);
                    view.getBackButton().setDisable(false);
                });
            }
        });
    }
}