package com.javatechsolutions.lms.session;

import com.javatechsolutions.lms.model.User;

import java.time.LocalDateTime;
import java.util.UUID;

public class Session {

    // Unique session identifier
    private final String sessionId;

    // Authenticated user
    private final User user;

    // Session creation time
    private final LocalDateTime createdAt;

    // Time of the last user activity
    private LocalDateTime lastActivity;

    // Session timeout in minutes
    private static final int TIMEOUT_MINUTES = 30;

    public Session(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        this.sessionId = UUID.randomUUID().toString(); //UUID.randomUUID() generates a random identifier automatically, so there is no need for an ID counter.
        this.user = user;
        this.createdAt = LocalDateTime.now();
        this.lastActivity = createdAt;
    }

    // Check whether the session has expired
    public synchronized boolean isExpired() {
        return !LocalDateTime.now().isBefore(
                lastActivity.plusMinutes(TIMEOUT_MINUTES));
    }

    // Update the last activity time of an active session
    public synchronized void updateActivity() {
        if (isExpired()) {
            throw new IllegalStateException("Session has expired.");
        }

        lastActivity = LocalDateTime.now();
    }

    public String getSessionId() {
        return sessionId;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public synchronized LocalDateTime getLastActivity() {
        return lastActivity;
    }
}