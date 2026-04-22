package com.quizapp.decorator;

/**
 * BasicQuiz - Decorator Pattern (Structural) - Step 2: The Concrete Component
 *
 * This is the base quiz without any extra features.
 * We can "decorate" (wrap) it to add features like time limits.
 */
public class BasicQuiz implements QuizInterface {
    private String title;
    private String description;

    public BasicQuiz(String title, String description) {
        this.title = title;
        this.description = description;
    }

    @Override
    public String getTitle() { return title; }

    @Override
    public String getDescription() { return description; }

    @Override
    public int getTimeLimitMinutes() { return 0; } // No time limit by default

    @Override
    public String getDisplayInfo() {
        return "Quiz: " + title + " | " + description + " | No Time Limit";
    }
}
