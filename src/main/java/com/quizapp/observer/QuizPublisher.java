package com.quizapp.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * QuizPublisher - Observer Pattern (Behavioral) - Step 2: The Publisher
 *
 * This class maintains a list of observers (listeners).
 * When a quiz is published, it notifies all registered observers.
 *
 * HOW IT'S USED:
 *   QuizPublisher.getInstance().addObserver(studentDashboard);
 *   QuizPublisher.getInstance().notifyObservers("Math Quiz 1");
 */
public class QuizPublisher {

    // Also using Singleton here so there's one central publisher
    private static QuizPublisher instance;
    private List<QuizObserver> observers = new ArrayList<>();

    private QuizPublisher() {}

    public static QuizPublisher getInstance() {
        if (instance == null) {
            instance = new QuizPublisher();
        }
        return instance;
    }

    /** Register a new observer */
    public void addObserver(QuizObserver observer) {
        observers.add(observer);
    }

    /** Remove an observer (e.g., when a window closes) */
    public void removeObserver(QuizObserver observer) {
        observers.remove(observer);
    }

    /**
     * Called when a teacher publishes a quiz.
     * Notifies ALL registered observers.
     */
    public void notifyObservers(String quizTitle) {
        for (QuizObserver observer : observers) {
            observer.onQuizPublished(quizTitle);
        }
    }
}
