package com.javatechsolutions.lms.ui.view;

import com.javatechsolutions.lms.model.Lesson;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class CourseDetailsView extends BorderPane {

    private final Label titleLabel = new Label();
    private final Label descriptionLabel = new Label();
    private final Label instructorLabel = new Label();
    private final Label categoryLabel = new Label();
    private final Label difficultyLabel = new Label();
    private final Label priceLabel = new Label();
    private final Label ratingLabel = new Label();

    private final ListView<Lesson> lessonList = new ListView<>();

    private final TextArea lessonContent = new TextArea();

    // Navigation button
    private final Button backButton = new Button("Back");

    // Student action buttons
    private final Button enrollButton = new Button("Enroll");
    private final Button unenrollButton = new Button("Unenroll");

    private final Button completeLessonButton =
            new Button("Mark as Completed");

    private final ComboBox<Integer> ratingBox =
            new ComboBox<>();

    private final Button rateButton =
            new Button("Rate Course");

    // Instructor action buttons
    private final Button addLessonButton =
            new Button("Add Lesson");

    private final Button deleteLessonButton =
            new Button("Delete Lesson");

    // Learning progress
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label progressLabel = new Label("Progress: 0%");

    private final Label messageLabel = new Label();

    public CourseDetailsView() {

        setPadding(new Insets(25));

        // Configure the course title
        titleLabel.setStyle(
                "-fx-font-size: 28px; -fx-font-weight: bold;");

        descriptionLabel.setWrapText(true);

        // Create the course information section
        VBox courseInfo = new VBox(
                10,
                backButton,
                titleLabel,
                descriptionLabel,
                instructorLabel,
                categoryLabel,
                difficultyLabel,
                priceLabel,
                ratingLabel
        );

        setTop(courseInfo);

        // Configure the lesson list
        lessonList.setCellFactory(list -> new ListCell<Lesson>() {

            @Override
            protected void updateItem(Lesson lesson, boolean empty) {

                super.updateItem(lesson, empty);

                if (empty || lesson == null) {
                    setText(null);
                } else {
                    setText(lesson.getTitle());
                }
            }
        });

        lessonList.setPlaceholder(
                new Label("No lessons available."));

        // Configure the lesson content area
        lessonContent.setEditable(false);
        lessonContent.setWrapText(true);
        lessonContent.setPromptText("Select a lesson...");

        Label lessonsLabel = new Label("Course Lessons");
        Label contentLabel = new Label("Lesson Content");

        VBox lessonsLayout = new VBox(
                10, lessonsLabel, lessonList);

        VBox contentLayout = new VBox(
                10, contentLabel, lessonContent);

        VBox.setVgrow(lessonList, Priority.ALWAYS);
        VBox.setVgrow(lessonContent, Priority.ALWAYS);

        // Divide the center into two sections
        SplitPane splitPane = new SplitPane(
                lessonsLayout, contentLayout);

        splitPane.setDividerPositions(0.35);

        setCenter(splitPane);

        BorderPane.setMargin(
                splitPane, new Insets(20, 0, 20, 0));

        // Configure the course rating options
        ratingBox.getItems().addAll(1, 2, 3, 4, 5);
        ratingBox.setPromptText("Rating");

        // Configure student action buttons
        HBox buttons = new HBox(
                10,
                enrollButton,
                unenrollButton,
                completeLessonButton,
                ratingBox,
                rateButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        // Create a separate section for instructor actions
        HBox instructorButtons = new HBox(
                10,
                addLessonButton,
                deleteLessonButton
        );

        instructorButtons.setAlignment(Pos.CENTER_LEFT);

        // Hide instructor buttons by default.
        // The controller will display them only for
        // the instructor who owns the selected course.
        addLessonButton.setVisible(false);
        addLessonButton.setManaged(false);

        deleteLessonButton.setVisible(false);
        deleteLessonButton.setManaged(false);

        // Disable lesson deletion until a lesson is selected
        deleteLessonButton.setDisable(true);

        // Hide the instructor section when both buttons are hidden
        instructorButtons.visibleProperty().bind(
                addLessonButton.visibleProperty()
                        .or(deleteLessonButton.visibleProperty())
        );

        instructorButtons.managedProperty().bind(
                instructorButtons.visibleProperty()
        );

        // Configure the progress bar
        progressBar.setMaxWidth(Double.MAX_VALUE);

        messageLabel.setWrapText(true);

        // Create the bottom section
        VBox bottomLayout = new VBox(
                10,
                buttons,
                instructorButtons,
                progressLabel,
                progressBar,
                messageLabel
        );

        setBottom(bottomLayout);
    }

    // Student action getters

    public Button getCompleteLessonButton() {
        return completeLessonButton;
    }

    public ComboBox<Integer> getRatingBox() {
        return ratingBox;
    }

    public Button getRateButton() {
        return rateButton;
    }

    public Button getEnrollButton() {
        return enrollButton;
    }

    public Button getUnenrollButton() {
        return unenrollButton;
    }

    // Instructor action getters

    public Button getAddLessonButton() {
        return addLessonButton;
    }

    public Button getDeleteLessonButton() {
        return deleteLessonButton;
    }

    // Course information getters

    public Label getTitleLabel() {
        return titleLabel;
    }

    public Label getDescriptionLabel() {
        return descriptionLabel;
    }

    public Label getInstructorLabel() {
        return instructorLabel;
    }

    public Label getCategoryLabel() {
        return categoryLabel;
    }

    public Label getDifficultyLabel() {
        return difficultyLabel;
    }

    public Label getPriceLabel() {
        return priceLabel;
    }

    public Label getRatingLabel() {
        return ratingLabel;
    }

    // Lesson getters

    public ListView<Lesson> getLessonList() {
        return lessonList;
    }

    public TextArea getLessonContent() {
        return lessonContent;
    }

    // Navigation getter

    public Button getBackButton() {
        return backButton;
    }

    // Learning progress getters

    public ProgressBar getProgressBar() {
        return progressBar;
    }

    public Label getProgressLabel() {
        return progressLabel;
    }

    public Label getMessageLabel() {
        return messageLabel;
    }
}