package com.quizapp.dao;

import com.quizapp.model.Result;
import com.quizapp.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ResultDAO - Data Access Object for Result operations.
 */
public class ResultDAO {

    /** Save a quiz result after a student submits. */
    public void saveResult(Result result) {
        String sql = "INSERT INTO results (student_id, quiz_id, score, total) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, result.getStudentId());
            stmt.setInt(2, result.getQuizId());
            stmt.setInt(3, result.getScore());
            stmt.setInt(4, result.getTotal());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Get all results for a specific student (with quiz titles). */
    public List<Result> getResultsByStudent(int studentId) {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT r.*, q.title as quiz_title FROM results r " +
                     "JOIN quizzes q ON r.quiz_id = q.id WHERE r.student_id = ? ORDER BY r.attempted_at DESC";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Result res = mapResult(rs);
                res.setQuizTitle(rs.getString("quiz_title"));
                results.add(res);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    /** Get ALL results (for admin report). */
    public List<Result> getAllResults() {
        List<Result> results = new ArrayList<>();
        String sql = "SELECT r.*, q.title as quiz_title, u.username as student_name FROM results r " +
                     "JOIN quizzes q ON r.quiz_id = q.id " +
                     "JOIN users u ON r.student_id = u.id ORDER BY r.attempted_at DESC";
        try (Statement stmt = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Result res = mapResult(rs);
                res.setQuizTitle(rs.getString("quiz_title"));
                res.setStudentName(rs.getString("student_name"));
                results.add(res);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    /** Get leaderboard: top students by average score percentage. */
    public List<String[]> getLeaderboard() {
        List<String[]> leaderboard = new ArrayList<>();
        String sql = "SELECT u.username, COUNT(r.id) as attempts, " +
                     "AVG(CAST(r.score AS FLOAT)/r.total * 100) as avg_pct " +
                     "FROM results r JOIN users u ON r.student_id = u.id " +
                     "GROUP BY r.student_id ORDER BY avg_pct DESC LIMIT 10";
        try (Statement stmt = DatabaseManager.getInstance().getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            int rank = 1;
            while (rs.next()) {
                leaderboard.add(new String[]{
                    String.valueOf(rank++),
                    rs.getString("username"),
                    rs.getInt("attempts") + " quizzes",
                    String.format("%.1f%%", rs.getDouble("avg_pct"))
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaderboard;
    }

    /** Check if a student has already attempted a quiz. */
    public boolean hasAttempted(int studentId, int quizId) {
        String sql = "SELECT COUNT(*) FROM results WHERE student_id = ? AND quiz_id = ?";
        try (PreparedStatement stmt = DatabaseManager.getInstance().getConnection().prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, quizId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Result mapResult(ResultSet rs) throws SQLException {
        return new Result(
            rs.getInt("id"),
            rs.getInt("student_id"),
            rs.getInt("quiz_id"),
            rs.getInt("score"),
            rs.getInt("total"),
            rs.getString("attempted_at")
        );
    }
}
