package com.javatechsolutions.lms.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginView extends VBox {

    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();

    private final Button loginButton = new Button("Login");
    private final Button registerButton = new Button("Create an account");

    private final Label errorLabel = new Label();

    public LoginView() {

        // Configure the main layout
        setAlignment(Pos.CENTER);
        setSpacing(15);
        setPadding(new Insets(30));

        // Application title
        Label titleLabel = new Label("JavaTech Solutions");
        titleLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");

        Label subtitleLabel = new Label("Learning Management System");
        subtitleLabel.setStyle("-fx-font-size: 18px;");

        // Configure input fields
        emailField.setPromptText("Email address");
        passwordField.setPromptText("Password");

        emailField.setMaxWidth(320);
        passwordField.setMaxWidth(320);

        // Configure buttons
        loginButton.setMaxWidth(320);
        registerButton.setMaxWidth(320);

        // Allow login by pressing Enter
        loginButton.setDefaultButton(true);

        // Configure the error message
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(320);

        // Add all components to the layout
        getChildren().addAll(
                titleLabel,
                subtitleLabel,
                emailField,
                passwordField,
                loginButton,
                registerButton,
                errorLabel
        );
    }

    public TextField getEmailField() {
        return emailField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public Button getLoginButton() {
        return loginButton;
    }

    public Button getRegisterButton() {
        return registerButton;
    }

    public Label getErrorLabel() {
        return errorLabel;
    }
}