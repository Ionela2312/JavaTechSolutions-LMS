package com.javatechsolutions.lms.session;

import com.javatechsolutions.lms.model.User;
import com.javatechsolutions.lms.manager.UserManager;
import com.javatechsolutions.lms.exception.LMSException;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class SessionManager {

    // Singleton instance
    private static final SessionManager instance =
            new SessionManager();

    // Store all active sessions
    private final Map<String, Session> sessions = new HashMap<>();

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        return instance;
    }

    // Authenticate a user and create a new session
    public synchronized Session login(String email, String password)
            throws LMSException {

        User user = UserManager.getInstance().findByEmail(email);

        if (!user.checkPassword(password)) {
            throw new LMSException("Invalid email or password.");
        }

        Session session = new Session(user);

        sessions.put(session.getSessionId(), session);

        return session;
    }

    // Retrieve an active session and update its activity
    public synchronized Session getSession(String sessionId)
            throws LMSException {

        Session session = sessions.get(sessionId);

        if (session == null) {
            throw new LMSException("Session not found.");
        }

        if (session.isExpired()) {
            sessions.remove(sessionId);
            throw new LMSException("Session has expired.");
        }

        session.updateActivity();

        return session;
    }

    // Remove a session when the user logs out
    public synchronized void logout(String sessionId) {
        sessions.remove(sessionId);
    }

    // Remove all expired sessions
    public synchronized void removeExpiredSessions() {
        sessions.values().removeIf(Session::isExpired);
    }

    // Return all active sessions
    public synchronized List<Session> getActiveSessions() {

        removeExpiredSessions();

        return List.copyOf(sessions.values());
    }
}