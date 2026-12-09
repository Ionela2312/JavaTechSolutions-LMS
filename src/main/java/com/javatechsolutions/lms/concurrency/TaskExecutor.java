package com.javatechsolutions.lms.concurrency;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class TaskExecutor {

    // Single worker thread for background operations
    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    // Prevent instantiation of this utility class
    private TaskExecutor() {
    }

    // Submit a task without a return value
    public static Future<?> submit(Runnable task) {
        return executor.submit(task);
    }

    // Submit a task with a return value
    public static <T> Future<T> submit(Callable<T> task) {
        return executor.submit(task);
    }

    // Shut down the executor after completing submitted tasks
    public static void shutdown() {
        executor.shutdown();
    }
}