package com.quizapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Quiz Model - represents a quiz/exam.
 */
public class Quiz {
    private int id;
    private String title;
    private String description;
    private int createdBy;       // User ID of the teacher who created it
    private boolean published;   // Whether students can see/take it
    private int timeLimitMinutes; // 0 = no time limit
    private List<Question> questions;

    public Quiz() {
        this.questions = new ArrayList<>();
    }

    public Quiz(int id, String title, String description, int createdBy, boolean published, int timeLimitMinutes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.published = published;
        this.timeLimitMinutes = timeLimitMinutes;
        this.questions = new ArrayList<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }

    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }

    public int getTimeLimitMinutes() { return timeLimitMinutes; }
    public void setTimeLimitMinutes(int timeLimitMinutes) { this.timeLimitMinutes = timeLimitMinutes; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }

    @Override
    public String toString() {
        return title + (published ? " [Published]" : " [Draft]");
    }
}
