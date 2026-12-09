package com.javatechsolutions.lms.ui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class RegistrationView extends VBox {

    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();

    private final ComboBox<String> roleBox = new ComboBox<>();

    private final TextField studentNumberField = new TextField();
    private final TextField specializationField = new TextField();
    private final TextField qualificationField = new TextField();

    private final Button registerButton = new Button("Register");
    private final Button backButton = new Button("Back to Login");

    private final Label errorLabel = new Label();

    public RegistrationView() {

        // Configure the main layout
        setAlignment(Pos.CENTER);
        setSpacing(12);
        setPadding(new Insets(30));

        Label titleLabel = new Label("Create an account");
        titleLabel.setStyle(
                "-fx-font-size: 28px; -fx-font-weight: bold;");

        // Configure input fields
        firstNameField.setPromptText("First name");
        lastNameField.setPromptText("Last name");
        emailField.setPromptText("Email address");
        passwordField.setPromptText("Password");

        studentNumberField.setPromptText("Student number");
        specializationField.setPromptText("Specialization");
        qualificationField.setPromptText("Qualification");

        // Configure available user roles
        roleBox.getItems().addAll("Student", "Instructor");
        roleBox.setValue("Student");

        // Configure component width
        for (Control control : new Control[]{
                firstNameField,
                lastNameField,
                emailField,
                passwordField,
                roleBox,
                studentNumberField,
                specializationField,
                qualificationField,
                registerButton,
                backButton
        }) {
            control.setMaxWidth(320);
        }

        // Configure the error message
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(320);

        // Update fields when the selected role changes
        roleBox.setOnAction(event -> updateRoleFields());

        getChildren().addAll(
                titleLabel,
                firstNameField,
                lastNameField,
                emailField,
                passwordField,
                roleBox,
                studentNumberField,
                specializationField,
                qualificationField,
                registerButton,
                backButton,
                errorLabel
        );

        updateRoleFields();
    }

    // Display only the fields required for the selected role
    private void updateRoleFields() {

        boolean isStudent = "Student".equals(roleBox.getValue());

        studentNumberField.setVisible(isStudent);
        studentNumberField.setManaged(isStudent);

        specializationField.setVisible(!isStudent);
        specializationField.setManaged(!isStudent);

        qualificationField.setVisible(!isStudent);
        qualificationField.setManaged(!isStudent);
    }

    public TextField getFirstNameField() {
        return firstNameField;
    }

    public TextField getLastNameField() {
        return lastNameField;
    }

    public TextField getEmailField() {
        return emailField;
    }

    public PasswordField getPasswordField() {
        return passwordField;
    }

    public ComboBox<String> getRoleBox() {
        return roleBox;
    }

    public TextField getStudentNumberField() {
        return studentNumberField;
    }

    public TextField getSpecializationField() {
        return specializationField;
    }

    public TextField getQualificationField() {
        return qualificationField;
    }

    public Button getRegisterButton() {
        return registerButton;
    }

    public Button getBackButton() {
        return backButton;
    }

    public Label getErrorLabel() {
        return errorLabel;
    }
}