package com.quizapp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseManager - Singleton Pattern (Creational)
 *
 * Ensures only ONE database connection exists throughout the application.
 * This avoids opening multiple connections and wasting resources.
 *
 * Design Principle Applied: Single Responsibility Principle (SRP)
 * - This class is only responsible for managing the database connection.
 */
public class DatabaseManager {

    private static DatabaseManager instance;    // The single instance
    private Connection connection;
    private static final String DB_URL = "jdbc:sqlite:quizapp.db";

    // Private constructor - prevents anyone from calling new DatabaseManager()
    private DatabaseManager() {}

    /**
     * Returns the single instance of DatabaseManager.
     * If it doesn't exist yet, creates it (lazy initialization).
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * Returns an active database connection.
     */
    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Creates all tables if they do not exist.
     * Called once at application startup.
     */
    public void initializeDatabase() {
        String createUsers = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                role TEXT NOT NULL CHECK(role IN ('ADMIN','TEACHER','STUDENT'))
            );
        """;

        String createQuizzes = """
            CREATE TABLE IF NOT EXISTS quizzes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT,
                created_by INTEGER,
                is_published INTEGER DEFAULT 0,
                time_limit_minutes INTEGER DEFAULT 0,
                FOREIGN KEY(created_by) REFERENCES users(id)
            );
        """;

        String createQuestions = """
            CREATE TABLE IF NOT EXISTS questions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                quiz_id INTEGER NOT NULL,
                question_text TEXT NOT NULL,
                option_a TEXT NOT NULL,
                option_b TEXT NOT NULL,
                option_c TEXT NOT NULL,
                option_d TEXT NOT NULL,
                correct_option TEXT NOT NULL,
                FOREIGN KEY(quiz_id) REFERENCES quizzes(id)
            );
        """;

        String createResults = """
            CREATE TABLE IF NOT EXISTS results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                student_id INTEGER NOT NULL,
                quiz_id INTEGER NOT NULL,
                score INTEGER NOT NULL,
                total INTEGER NOT NULL,
                attempted_at TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY(student_id) REFERENCES users(id),
                FOREIGN KEY(quiz_id) REFERENCES quizzes(id)
            );
        """;

        String insertAdmin = """
            INSERT OR IGNORE INTO users (username, password, role)
            VALUES ('admin', 'admin123', 'ADMIN');
        """;

        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createQuizzes);
            stmt.execute(createQuestions);
            stmt.execute(createResults);
            stmt.execute(insertAdmin);
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
