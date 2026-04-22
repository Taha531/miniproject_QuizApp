package com.quizapp.model;

/**
 * Result Model - stores the outcome of a student's quiz attempt.
 */
public class Result {
    private int id;
    private int studentId;
    private int quizId;
    private int score;
    private int total;
    private String attemptedAt;
    private String quizTitle;    // Populated via JOIN for display purposes
    private String studentName;  // Populated via JOIN for display purposes

    public Result() {}

    public Result(int id, int studentId, int quizId, int score, int total, String attemptedAt) {
        this.id = id;
        this.studentId = studentId;
        this.quizId = quizId;
        this.score = score;
        this.total = total;
        this.attemptedAt = attemptedAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getQuizId() { return quizId; }
    public void setQuizId(int quizId) { this.quizId = quizId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public String getAttemptedAt() { return attemptedAt; }
    public void setAttemptedAt(String attemptedAt) { this.attemptedAt = attemptedAt; }

    public String getQuizTitle() { return quizTitle; }
    public void setQuizTitle(String quizTitle) { this.quizTitle = quizTitle; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getPercentage() {
        if (total == 0) return "0%";
        return String.format("%.1f%%", (score * 100.0) / total);
    }
}
