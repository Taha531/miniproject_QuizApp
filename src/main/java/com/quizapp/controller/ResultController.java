package com.quizapp.controller;

import com.quizapp.dao.ResultDAO;
import com.quizapp.model.Question;
import com.quizapp.model.Result;

import java.util.List;
import java.util.Map;

/**
 * ResultController - MVC Controller for quiz results.
 * Member 3 owns this controller.
 */
public class ResultController {

    private ResultDAO resultDAO = new ResultDAO();

    /**
     * MAJOR USE CASE: Submit Quiz
     * Grades the student's answers and saves the result.
     * @param answers Map of questionId -> selectedOption (e.g. "A","B","C","D")
     * @param questions the list of questions in the quiz
     */
    public Result submitQuiz(int studentId, int quizId, List<Question> questions, Map<Integer, String> answers) {
        int score = 0;
        for (Question q : questions) {
            String given = answers.get(q.getId());
            if (given != null && given.equalsIgnoreCase(q.getCorrectOption())) {
                score++;
            }
        }

        Result result = new Result();
        result.setStudentId(studentId);
        result.setQuizId(quizId);
        result.setScore(score);
        result.setTotal(questions.size());

        resultDAO.saveResult(result);
        return result;
    }

    /** MINOR USE CASE: View score history for a student */
    public List<Result> getStudentHistory(int studentId) {
        return resultDAO.getResultsByStudent(studentId);
    }

    /** Get all results (admin) */
    public List<Result> getAllResults() {
        return resultDAO.getAllResults();
    }

    /** Get leaderboard data */
    public List<String[]> getLeaderboard() {
        return resultDAO.getLeaderboard();
    }

    /** Check if student already attempted this quiz */
    public boolean hasAttempted(int studentId, int quizId) {
        return resultDAO.hasAttempted(studentId, quizId);
    }
}
