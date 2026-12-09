package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.backup.BackupManager;
import com.javatechsolutions.lms.database.DatabaseSetup;
import com.javatechsolutions.lms.manager.*;
import com.javatechsolutions.lms.exception.LMSException;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;

public class BackupManagerManualTest {

    public static void main(String[] args) {

        BackupManager backupManager = new BackupManager();

        try {
            DatabaseSetup.initialize();

            Path filePath = Path.of("lms_backup.json");

            // Restore the database from the existing backup
            backupManager.restoreBackup(filePath);

            System.out.println("Backup restored successfully!");

            // Reload all caches after restoring the database
            UserManager.getInstance().initializeCache();
            CourseManager.getInstance().initializeCache();
            EnrollmentManager.getInstance().initializeCache();

            // Display the restored data
            System.out.println("Users: "
                    + UserManager.getInstance().getAllUsers().size());

            System.out.println("Courses: "
                    + CourseManager.getInstance().getAllCourses().size());

            System.out.println("Enrollments: "
                    + EnrollmentManager.getInstance().getAllEnrollments().size());

        } catch (SQLException | IOException | LMSException e) {
            System.err.println(e.getMessage());
        }
    }


}