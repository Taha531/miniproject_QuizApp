package com.quizapp.decorator;

/**
 * TimedQuizDecorator - Decorator Pattern (Structural) - Step 3: The Decorator
 *
 * Wraps any QuizInterface object and ADDS a time limit feature on top.
 * This is more flexible than subclassing — you can wrap any quiz type.
 *
 * HOW IT'S USED:
 *   QuizInterface quiz = new BasicQuiz("Math Test", "Chapter 3");
 *   QuizInterface timedQuiz = new TimedQuizDecorator(quiz, 30); // 30 min limit
 *   System.out.println(timedQuiz.getDisplayInfo());
 *   // Output: "Quiz: Math Test | Chapter 3 | Time Limit: 30 minutes"
 */
public class TimedQuizDecorator implements QuizInterface {
    private QuizInterface wrappedQuiz; // The quiz being decorated
    private int timeLimitMinutes;

    public TimedQuizDecorator(QuizInterface quiz, int timeLimitMinutes) {
        this.wrappedQuiz = quiz;
        this.timeLimitMinutes = timeLimitMinutes;
    }

    @Override
    public String getTitle() { return wrappedQuiz.getTitle(); }

    @Override
    public String getDescription() { return wrappedQuiz.getDescription(); }

    @Override
    public int getTimeLimitMinutes() { return timeLimitMinutes; }

    @Override
    public String getDisplayInfo() {
        // Extends the base quiz's info with time limit
        return wrappedQuiz.getTitle() + " | " + wrappedQuiz.getDescription()
                + " | ⏱ Time Limit: " + timeLimitMinutes + " minutes";
    }
}
