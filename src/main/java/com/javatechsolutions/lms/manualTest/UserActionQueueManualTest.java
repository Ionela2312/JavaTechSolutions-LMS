package com.javatechsolutions.lms.manualTest;

import com.javatechsolutions.lms.concurrency.UserActionQueue;

public class UserActionQueueManualTest {

    public static void main(String[] args) {

        // Create the producer-consumer queue
        UserActionQueue queue = new UserActionQueue();

        System.out.println("Producer thread: "
                + Thread.currentThread().getName());

        // Submit three user actions
        queue.submitAction(() -> displayAction("Register student"));
        queue.submitAction(() -> displayAction("Enroll student"));
        queue.submitAction(() -> displayAction("Rate course"));

        // Shut down after processing all submitted actions
        queue.shutdown();
    }

    private static void displayAction(String action) {

        System.out.println("Consumer thread: "
                + Thread.currentThread().getName()
                + " | Action: " + action);
    }
}