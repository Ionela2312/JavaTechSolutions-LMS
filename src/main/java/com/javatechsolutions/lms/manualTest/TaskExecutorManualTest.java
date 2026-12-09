package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.concurrency.TaskExecutor;
import com.javatechsolutions.lms.database.DatabaseSetup;

import java.util.concurrent.Future;

public class TaskExecutorManualTest {

    public static void main(String[] args) {

        System.out.println("Main thread: "
                + Thread.currentThread().getName());

        try {
            // Submit a database operation to the background thread
            Future<String> future = TaskExecutor.submit(() -> {

                System.out.println("Worker thread: "
                        + Thread.currentThread().getName());

                // Initialize the database
                DatabaseSetup.initialize();

                return "Database initialized successfully.";
            });

            // Wait for the result of the background task
            System.out.println(future.get());

        } catch (Exception e) {
            System.err.println(e.getMessage());

        } finally {
            // Shut down the executor
            TaskExecutor.shutdown();
        }
    }
}