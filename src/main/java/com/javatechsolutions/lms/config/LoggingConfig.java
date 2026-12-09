package com.javatechsolutions.lms.config;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LoggingConfig {

    public static void configureLogging(){
        // Get the root logger of the application.
        Logger rootLogger = Logger.getLogger("");

        // Set the minimum logging level for the root logger.
        rootLogger.setLevel(Level.FINE);

        // Retrieve all handlers associated with the root logger.
        Handler[] handlers = rootLogger.getHandlers();

        // Iterate through all existing handlers.
        for (Handler handler : handlers) {
            // Set the minimum logging level for each handler to FINE.
            handler.setLevel(Level.FINE);
        }
        // Reduce unnecessary JavaFX internal logging
        Logger.getLogger("javafx").setLevel(Level.WARNING);
        Logger.getLogger("com.sun.javafx").setLevel(Level.WARNING);

    }
}
