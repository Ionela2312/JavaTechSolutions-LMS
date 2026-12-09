package com.javatechsolutions.lms.ui.view;

import com.javatechsolutions.lms.model.Course;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CourseOverviewView extends BorderPane {

    private final Label welcomeLabel = new Label();

    private final TextField searchField = new TextField();

    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final ComboBox<String> difficultyBox = new ComboBox<>();

    private final TextField minPriceField = new TextField();
    private final TextField maxPriceField = new TextField();

    private final Button searchButton = new Button("Search");
    private final Button resetButton = new Button("Reset");
    private final Button logoutButton = new Button("Logout");
    private final Button detailsButton = new Button("View Details");

    // Instructor-specific course management buttons
    private final Button createCourseButton =
            new Button("Create Course");

    private final Button editCourseButton =
            new Button("Edit Course");

    private final Button deleteCourseButton =
            new Button("Delete Course");

    private final ListView<Course> courseList = new ListView<>();

    private final Label errorLabel = new Label();

    // Label used to display successful operations
    private final Label successLabel = new Label();

    public CourseOverviewView() {

        setPadding(new Insets(25));

        // Configure the welcome label
        welcomeLabel.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;");

        // Create the header
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(
                15, welcomeLabel, spacer, logoutButton);

        header.setAlignment(Pos.CENTER_LEFT);

        // Configure the search field
        searchField.setPromptText("Search courses...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        HBox searchBar = new HBox(
                10, searchField, searchButton, resetButton);

        // Configure category filter
        categoryBox.getItems().addAll(
                "All categories",
                "PROGRAMMING",
                "DESIGN",
                "BUSINESS"
        );

        categoryBox.setValue("All categories");

        // Configure difficulty filter
        difficultyBox.getItems().addAll(
                "All difficulties",
                "BEGINNER",
                "INTERMEDIATE",
                "ADVANCED"
        );

        difficultyBox.setValue("All difficulties");

        // Configure price filters
        minPriceField.setPromptText("Min. price");
        maxPriceField.setPromptText("Max. price");

        minPriceField.setPrefWidth(100);
        maxPriceField.setPrefWidth(100);

        // Create the filter layout
        FlowPane filterBar = new FlowPane(10, 10);

        filterBar.getChildren().addAll(
                categoryBox,
                difficultyBox,
                minPriceField,
                maxPriceField
        );

        Label courseLabel = new Label("Available Courses");

        courseLabel.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold;");

        // Combine all top components
        VBox topLayout = new VBox(
                15, header, searchBar, filterBar, courseLabel);

        setTop(topLayout);

        // Display course information in the list
        courseList.setCellFactory(list -> new ListCell<Course>() {

            @Override
            protected void updateItem(Course course, boolean empty) {

                super.updateItem(course, empty);

                if (empty || course == null) {
                    setText(null);
                } else {
                    setText(
                            course.getTitle()
                                    + " | " + course.getCategory()
                                    + " | " + course.getDifficulty()
                                    + " | " + String.format(
                                    "%.2f €", course.getPrice())
                    );
                }
            }
        });

        courseList.setPlaceholder(
                new Label("No courses found."));

        setCenter(courseList);

        BorderPane.setMargin(
                courseList, new Insets(15, 0, 15, 0));

        // Hide instructor-specific buttons by default.
        // The controller will display them for instructors.
        createCourseButton.setVisible(false);
        createCourseButton.setManaged(false);

        editCourseButton.setVisible(false);
        editCourseButton.setManaged(false);

        deleteCourseButton.setVisible(false);
        deleteCourseButton.setManaged(false);

        // Editing and deletion require a selected course
        editCourseButton.setDisable(true);
        deleteCourseButton.setDisable(true);

        // Combine navigation and course management buttons
        HBox actionButtons = new HBox(
                10,
                detailsButton,
                createCourseButton,
                editCourseButton,
                deleteCourseButton
        );

        actionButtons.setAlignment(Pos.CENTER_LEFT);

        // Configure error and success messages
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setWrapText(true);

        successLabel.setStyle("-fx-text-fill: green;");
        successLabel.setWrapText(true);

        // Configure the bottom layout
        VBox bottomLayout = new VBox(
                10,
                actionButtons,
                errorLabel,
                successLabel
        );

        setBottom(bottomLayout);
    }

    public Label getWelcomeLabel() {
        return welcomeLabel;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public ComboBox<String> getCategoryBox() {
        return categoryBox;
    }

    public ComboBox<String> getDifficultyBox() {
        return difficultyBox;
    }

    public TextField getMinPriceField() {
        return minPriceField;
    }

    public TextField getMaxPriceField() {
        return maxPriceField;
    }

    public Button getSearchButton() {
        return searchButton;
    }

    public Button getResetButton() {
        return resetButton;
    }

    public Button getLogoutButton() {
        return logoutButton;
    }

    public Button getDetailsButton() {
        return detailsButton;
    }

    public ListView<Course> getCourseList() {
        return courseList;
    }

    public Label getErrorLabel() {
        return errorLabel;
    }

    // Instructor action getters

    public Button getCreateCourseButton() {
        return createCourseButton;
    }

    public Button getEditCourseButton() {
        return editCourseButton;
    }

    public Button getDeleteCourseButton() {
        return deleteCourseButton;
    }

    public Label getSuccessLabel() {
        return successLabel;
    }
}