package com.javatechsolutions.lms.ui.controller;

import com.javatechsolutions.lms.ui.view.LoginView;
import com.javatechsolutions.lms.session.Session;
import com.javatechsolutions.lms.session.SessionManager;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.concurrency.TaskExecutor;

import javafx.application.Platform;

import java.util.function.Consumer;

public class LoginController {

    private final LoginView view;

    private final SessionManager sessionManager =
            SessionManager.getInstance();

    private final Consumer<Session> onLoginSuccess;

    public LoginController(LoginView view,
                           Consumer<Session> onLoginSuccess,
                           Runnable onRegister) {

        this.view = view;
        this.onLoginSuccess = onLoginSuccess;

        // Register button event handlers
        view.getLoginButton().setOnAction(event -> handleLogin());

        view.getRegisterButton().setOnAction(event -> onRegister.run());
    }

    private void handleLogin() {

        // Read user input
        String email = view.getEmailField().getText().trim();
        String password = view.getPasswordField().getText();

        // Validate user input
        if (email.isEmpty() || password.isBlank()) {
            view.getErrorLabel().setText(
                    "Please enter your email and password.");
            return;
        }

        // Clear previous error messages
        view.getErrorLabel().setText("");

        // Prevent multiple login requests
        view.getLoginButton().setDisable(true);
        view.getRegisterButton().setDisable(true);

        // Perform authentication on a background thread
        TaskExecutor.submit(() -> {

            try {
                Session session = sessionManager.login(email, password);

                // Update the GUI on the JavaFX Application Thread
                Platform.runLater(() -> {
                    view.getPasswordField().clear();
                    onLoginSuccess.accept(session);
                });

            } catch (LMSException | RuntimeException e) {

                Platform.runLater(() ->
                        view.getErrorLabel().setText(
                                "Invalid email or password."));
            } finally {

                Platform.runLater(() -> {
                    view.getLoginButton().setDisable(false);
                    view.getRegisterButton().setDisable(false);
                });
            }
        });
    }
}