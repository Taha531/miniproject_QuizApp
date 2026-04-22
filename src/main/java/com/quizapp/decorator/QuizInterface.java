package com.quizapp.decorator;

/**
 * QuizInterface - Decorator Pattern (Structural) - Step 1: The Component Interface
 *
 * Defines the base operations a quiz must support.
 * Both the real quiz and all decorators implement this interface.
 */
public interface QuizInterface {
    String getTitle();
    String getDescription();
    int getTimeLimitMinutes();
    String getDisplayInfo();
}
