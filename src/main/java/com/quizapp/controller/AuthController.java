package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.factory.UserFactory;
import com.quizapp.model.User;

/**
 * AuthController - MVC Controller for authentication.
 *
 * Design Principle: Dependency Inversion Principle (DIP)
 * - This controller depends on UserDAO (an abstraction layer),
 *   not on raw SQL directly.
 *
 * Member 1 owns this controller.
 */
public class AuthController {

    private UserDAO userDAO = new UserDAO();

    /**
     * MAJOR USE CASE: Login
     * Validates credentials and returns the logged-in User.
     * Returns null if credentials are wrong.
     */
    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        return userDAO.authenticate(username, password);
    }

    /**
     * MAJOR USE CASE: Register
     * Creates a new user account using the Factory pattern.
     * @return true if registered successfully, false if username taken.
     */
    public boolean register(String username, String password, String role) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        // Factory Pattern used here to create the user object
        User newUser = UserFactory.createUser(username, password, role);
        return userDAO.registerUser(newUser);
    }
}
