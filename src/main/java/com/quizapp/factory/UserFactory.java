package com.quizapp.factory;

import com.quizapp.model.User;

/**
 * UserFactory - Factory Pattern (Creational)
 *
 * Instead of creating User objects with 'new User()' everywhere,
 * we use this factory to centralize object creation.
 *
 * Design Principle Applied: Open/Closed Principle (OCP)
 * - You can add new user types (e.g., MODERATOR) without changing existing code,
 *   just by adding a new case here.
 *
 * HOW IT'S USED:
 *   User teacher = UserFactory.createUser("john", "pass123", "TEACHER");
 */
public class UserFactory {

    /**
     * Creates and returns a User object based on the given role.
     * @param username the login username
     * @param password the login password
     * @param role     one of "ADMIN", "TEACHER", "STUDENT"
     * @return a configured User object
     */
    public static User createUser(String username, String password, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);

        switch (role.toUpperCase()) {
            case "ADMIN":
                user.setRole("ADMIN");
                break;
            case "TEACHER":
                user.setRole("TEACHER");
                break;
            case "STUDENT":
            default:
                user.setRole("STUDENT");
                break;
        }

        return user;
    }
}
