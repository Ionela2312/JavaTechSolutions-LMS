package com.javatechsolutions.lms.observer;

public interface CacheSubject {

    // Register a new observer
    void addObserver(CacheObserver observer);

    // Remove an existing observer
    void removeObserver(CacheObserver observer);

    // Notify all registered observers
    void notifyObservers();
}
