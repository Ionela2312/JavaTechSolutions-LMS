package com.javatechsolutions.lms.concurrency;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserActionQueue {

    private static final Logger logger =
            Logger.getLogger(UserActionQueue.class.getName());

    // Thread-safe queue for pending user actions
    private final BlockingQueue<Runnable> queue =
            new LinkedBlockingQueue<>();

    // Special action used to stop the consumer
    private static final Runnable STOP_ACTION = () -> {};

    // Background consumer thread
    private final Thread consumer;

    // Indicates whether new actions are accepted
    private boolean running = true;

    public UserActionQueue() {

        // Create and start the consumer thread
        consumer = new Thread(this::processActions,
                "UserActionConsumer");

        consumer.start();
    }

    // Producer: add a new action to the queue
    public synchronized void submitAction(Runnable action) {

        if (action == null) {
            throw new IllegalArgumentException(
                    "Action cannot be null.");
        }

        if (!running) {
            throw new IllegalStateException(
                    "Action queue is closed.");
        }

        queue.add(action);
    }

    // Consumer: retrieve and execute pending actions
    private void processActions() {

        try {
            while (true) {

                // Wait until an action becomes available
                Runnable action = queue.take();

                // Stop after processing all previously submitted actions
                if (action == STOP_ACTION) {
                    break;
                }

                try {
                    // Execute the user action
                    action.run();

                } catch (RuntimeException e) {
                    logger.log(Level.SEVERE,
                            "User action failed.", e);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Stop accepting new actions and finish pending actions
    public synchronized void shutdown() {

        if (running) {
            running = false;
            queue.add(STOP_ACTION);
        }
    }
}