package com.javatechsolutions.lms.ui;

import com.javatechsolutions.lms.config.LoggingConfig;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.exception.LMSException;
import com.javatechsolutions.lms.manager.CourseManager;
import com.javatechsolutions.lms.manager.EnrollmentManager;
import com.javatechsolutions.lms.manager.UserManager;
import com.javatechsolutions.lms.model.Course;
import com.javatechsolutions.lms.model.Student;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class BenutzerOberflaeche {
    public static void consoleUi() {
        List<String> options = List.of("===== Learning Management System =====",
                "1. Register student",
                "2. Register instructor",
                "3. Create course",
                "4. Display courses",
                "5. Enroll in a course",
                "6. Display enrollments",
                "7. Exit",
                "Select an option: _");
        Scanner scanner = new Scanner(System.in);
        int number = 0;

        do {
            for (String s : options) {
                System.out.println(s);
            }
            try {
                String lesen = scanner.next();
                number = Integer.parseInt(lesen);
                scanner.nextLine();

                if ((number <= 0) || (number > 7)) {
                    System.out.println("Invalid number. Try again!");
                }
                switch (number) {
                    case 1 -> System.out.println("You chose: Register student");
                    case 2 -> System.out.println("You chose: Register instructor");
                    case 3 -> System.out.println("You chose: Create course");
                    case 4 -> System.out.println("You chose: Display courses");
                    case 5 -> System.out.println("You chose: Enroll in a course");
                    case 6 -> System.out.println("You chose: Display enrollments");
                    case 7 -> System.out.println("You chose: Exit");
                }
            } catch (NumberFormatException e) {
                System.out.println(e + " Try again!");
            }
        } while (number != 7);
    }

    public static void loggerTest() {
        LoggingConfig.configureLogging();

        //Test
        UserManager userManager = UserManager.getInstance();
        try {
            userManager.addUser(new Student("Ionela", "Boaca", "ionela@gmail.com", "12cfgasf", 1002));
            userManager.addUser(new Student("ione", "mihaila", "ionela@gmail.com", "12cfdwad", 1003));
            userManager.findById(1);
            System.out.println(userManager.getAllUsers());
            userManager.deleteUser(1);
        } catch (LMSException e) {
            System.out.println(e.getMessage());
        }
        try {
            userManager.findById(5);
        } catch (LMSException e) {
            System.out.println(e.getMessage());
        }

        try {
            userManager.findById(1);
            userManager.getAllUsers();
        } catch (LMSException e) {
            System.out.println(e.getMessage());
        }

    }

    public static void displayCourseRatings() {
        List<Course> ratingCourses = CourseManager.getInstance().getAllCourses();
        for (Course course : ratingCourses) {
            double average = EnrollmentManager.getInstance().getAverageRating(course.getId());
            if (average == 0.0) {
                System.out.printf("%-30s %15s %n", course.getTitle(), "Not rated yet!");
            } else {
                System.out.printf("%-30s \u2B50 %.2f / 5%n", course.getTitle(), average);
            }
        }
    }


    public static void main(String[] args) {
        //loggerTest();
        //consoleUi();

        // Configure the application logging
        LoggingConfig.configureLogging();

        try {
            // Initialize the database
            DatabaseSetup.initialize();

            UserManager.getInstance().initializeCache();
            CourseManager.getInstance().initializeCache();
            EnrollmentManager.getInstance().initializeCache();
            // Start the console user interface
            consoleUi();
            // TODO: Initialize managers and start the application menu

        } catch (SQLException | LMSException e) {
            System.out.println(e.getMessage());
        }
    }
}
