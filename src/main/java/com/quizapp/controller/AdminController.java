package com.quizapp.controller;

import com.quizapp.dao.UserDAO;
import com.quizapp.model.User;

import java.util.List;

/**
 * AdminController - MVC Controller for admin operations.
 * Member 4 owns this controller.
 */
public class AdminController {

    private UserDAO userDAO = new UserDAO();

    /**
     * MAJOR USE CASE: Manage Users
     * Returns all users in the system.
     */
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    /**
     * Delete a user by ID.
     */
    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }

    /**
     * MINOR USE CASE: Get all students (for report filtering)
     */
    public List<User> getAllStudents() {
        return userDAO.getAllStudents();
    }
}
