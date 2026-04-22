package com.quizapp.dao;

import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * QuizDAO - Data Access Object for Quiz and Question operations.
 */
public class QuizDAO {

    /** Save a new quiz. Returns the generated quiz ID. */
    public int createQuiz(Quiz quiz) {
        String sql = "INSERT INTO quizzes (title, description, created_by, is_published, time_limit_minutes) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, quiz.getTitle());
            stmt.setString(2, quiz.getDescription());
            stmt.setInt(3, quiz.getCreatedBy());
            stmt.setInt(4, quiz.isPublished() ? 1 : 0);
            stmt.setInt(5, quiz.getTimeLimitMinutes());
            stmt.executeUpdate();
            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** Save a question to a quiz. */
    public void addQuestion(Question q) {
        String sql = "INSERT INTO questions (quiz_id, question_text, option_a, option_b, option_c, option_d, correct_option) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, q.getQuizId());
            stmt.setString(2, q.getQuestionText());
            stmt.setString(3, q.getOptionA());
            stmt.setString(4, q.getOptionB());
            stmt.setString(5, q.getOptionC());
            stmt.setString(6, q.getOptionD());
            stmt.setString(7, q.getCorrectOption());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Get all quizzes created by a specific teacher. */
    public List<Quiz> getQuizzesByTeacher(int teacherId) {
        List<Quiz> quizzes = new ArrayList<>();
        String sql = "SELECT * FROM quizzes WHERE created_by = ? ORDER BY id DESC";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                quizzes.add(mapQuiz(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return quizzes;
    }

    /** Get all published quizzes (for students). */
    public List<Quiz> getPublishedQuizzes() {
        List<Quiz> quizzes = new ArrayList<>();
        String sql = "SELECT * FROM quizzes WHERE is_published = 1 ORDER BY id DESC";
        try (Statement stmt = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                quizzes.add(mapQuiz(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return quizzes;
    }

    /** Get all quizzes (for Admin). */
    public List<Quiz> getAllQuizzes() {
        List<Quiz> quizzes = new ArrayList<>();
        String sql = "SELECT * FROM quizzes ORDER BY id DESC";
        try (Statement stmt = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                quizzes.add(mapQuiz(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return quizzes;
    }

    /** Load questions for a specific quiz. */
    public List<Question> getQuestionsByQuizId(int quizId) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE quiz_id = ?";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                questions.add(new Question(
                    rs.getInt("id"),
                    rs.getInt("quiz_id"),
                    rs.getString("question_text"),
                    rs.getString("option_a"),
                    rs.getString("option_b"),
                    rs.getString("option_c"),
                    rs.getString("option_d"),
                    rs.getString("correct_option")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questions;
    }

    /** Publish or unpublish a quiz. */
    public void setPublished(int quizId, boolean published) {
        String sql = "UPDATE quizzes SET is_published = ? WHERE id = ?";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, published ? 1 : 0);
            stmt.setInt(2, quizId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Delete a quiz and all its questions. */
    public void deleteQuiz(int quizId) {
        try {
            PreparedStatement delQ = DatabaseManager.getInstance().getConnection()
                    .prepareStatement("DELETE FROM questions WHERE quiz_id = ?");
            delQ.setInt(1, quizId);
            delQ.executeUpdate();

            PreparedStatement delQz = DatabaseManager.getInstance().getConnection()
                    .prepareStatement("DELETE FROM quizzes WHERE id = ?");
            delQz.setInt(1, quizId);
            delQz.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Helper: map a ResultSet row to a Quiz object
    private Quiz mapQuiz(ResultSet rs) throws SQLException {
        return new Quiz(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getInt("created_by"),
            rs.getInt("is_published") == 1,
            rs.getInt("time_limit_minutes")
        );
    }
}
