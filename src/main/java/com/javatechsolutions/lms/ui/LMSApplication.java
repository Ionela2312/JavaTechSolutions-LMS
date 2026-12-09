package com.javatechsolutions.lms.ui;

import com.javatechsolutions.lms.config.LoggingConfig;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.manager.*;
import com.javatechsolutions.lms.session.Session;
import com.javatechsolutions.lms.concurrency.TaskExecutor;
import com.javatechsolutions.lms.ui.view.LoginView;
import com.javatechsolutions.lms.ui.controller.LoginController;
import com.javatechsolutions.lms.ui.view.RegistrationView;
import com.javatechsolutions.lms.ui.controller.RegistrationController;
import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.ui.view.CourseOverviewView;
import com.javatechsolutions.lms.ui.controller.CourseOverviewController;
import com.javatechsolutions.lms.ui.view.CourseDetailsView;
import com.javatechsolutions.lms.ui.controller.CourseDetailsController;
import com.javatechsolutions.lms.concurrency.UserActionQueue;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;

public class LMSApplication extends Application {

    private Stage primaryStage;
    private Scene scene;
    private UserActionQueue actionQueue;

    // Initialize the backend before starting the GUI
    @Override
    public void init() throws Exception {

        LoggingConfig.configureLogging();

        DatabaseSetup.initialize();

        UserManager.getInstance().initializeCache();
        CourseManager.getInstance().initializeCache();
        EnrollmentManager.getInstance().initializeCache();
    }

    @Override
    public void start(Stage primaryStage) {

        this.primaryStage = primaryStage;
        actionQueue = new UserActionQueue();

        // Get the available screen dimensions
        Rectangle2D screenBounds =
                Screen.getPrimary().getVisualBounds();

        double width = screenBounds.getWidth() * 0.8;
        double height = screenBounds.getHeight() * 0.8;

        // Create the initial scene
        scene = new Scene(new VBox(), width, height);

        primaryStage.setTitle("JavaTech Solutions - LMS");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);

        // Display the login screen
        showLoginView();

        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    // Display the login screen
    private void showLoginView() {

        LoginView loginView = new LoginView();

        new LoginController(
                loginView,
                this::showCourseOverview,
                this::showRegistrationView
        );

        scene.setRoot(loginView);
    }

    // Display the registration screen
    private void showRegistrationView() {

        RegistrationView registrationView = new RegistrationView();

        new RegistrationController(
                registrationView,
                this::showLoginView
        );

        scene.setRoot(registrationView);
    }

    // Display the main course overview
    private void showCourseOverview(Session session) {

        CourseOverviewView courseOverviewView =
                new CourseOverviewView();

        new CourseOverviewController(
                courseOverviewView,
                session,
                this::showLoginView,
                course -> showCourseDetails(session, course)
        );

        scene.setRoot(courseOverviewView);
    }

    // Display the selected course details
    // Display the selected course details
    private void showCourseDetails(Session session, Course course) {

        CourseDetailsView courseDetailsView =
                new CourseDetailsView();

        new CourseDetailsController(
                courseDetailsView,
                course,
                session,
                actionQueue,
                () -> showCourseOverview(session),
                this::showLoginView
        );

        scene.setRoot(courseDetailsView);
    }

    // Release resources when the application closes
    @Override
    public void stop() {

        if (actionQueue != null) {
            actionQueue.shutdown();
        }

        TaskExecutor.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}