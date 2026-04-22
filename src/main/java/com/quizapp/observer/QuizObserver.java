package com.quizapp.observer;

/**
 * QuizObserver - Observer Pattern (Behavioral) - Step 1: The Interface
 *
 * Any class that wants to be "notified" when a quiz is published
 * must implement this interface.
 *
 * In our app: StudentDashboard implements this so students see a popup
 * when a new quiz becomes available.
 */
public interface QuizObserver {
    /**
     * Called automatically when a quiz is published.
     * @param quizTitle the title of the newly published quiz
     */
    void onQuizPublished(String quizTitle);
}
