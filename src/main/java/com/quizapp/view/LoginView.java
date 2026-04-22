package com.quizapp.view;

import com.quizapp.controller.AuthController;
import com.quizapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * LoginView - The login screen.
 * VIEW layer in MVC — only displays UI and calls controller.
 * Member 1 owns this view.
 */
public class LoginView extends JFrame {

    private AuthController authController = new AuthController();
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginView() {
        setTitle("QuizApp - Login");
        pack();
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        UIHelper.applyFrame(this);
        setResizable(false);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UIHelper.BG);
        main.setBorder(new EmptyBorder(40, 50, 40, 50));

        // Header
        JPanel header = new JPanel(new GridLayout(3, 1, 0, 5));
        header.setBackground(UIHelper.BG);
        JLabel icon = new JLabel("📝", SwingConstants.CENTER);
        icon.setFont(new Font("SansSerif", Font.PLAIN, 48));
        header.add(icon);
        header.add(center(UIHelper.titleLabel("QuizApp")));
        header.add(center(UIHelper.subtitleLabel("Student Quiz & Exam Management")));
        main.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 12));
        form.setBackground(UIHelper.BG);
        form.setBorder(new EmptyBorder(30, 0, 20, 0));

        form.add(label("Username"));
        usernameField = UIHelper.textField();
        form.add(usernameField);

        form.add(label("Password"));
        passwordField = UIHelper.passwordField();
        form.add(passwordField);

        JButton loginBtn = UIHelper.primaryButton("Login");
        loginBtn.addActionListener(e -> doLogin());
        // Allow pressing Enter to login
        getRootPane().setDefaultButton(loginBtn);
        form.add(loginBtn);

        JButton registerBtn = new JButton("Don't have an account? Register");
        registerBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        registerBtn.setForeground(UIHelper.PRIMARY);
        registerBtn.setBorderPainted(false);
        registerBtn.setContentAreaFilled(false);
        registerBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        registerBtn.addActionListener(e -> openRegister());
        form.add(center(registerBtn));

        main.add(form, BorderLayout.CENTER);

        // Hint label
        JLabel hint = UIHelper.subtitleLabel("Default admin: admin / admin123");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        main.add(hint, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        User user = authController.login(username, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Route to the correct dashboard based on role
        JFrame dashboard;
        switch (user.getRole()) {
            case "ADMIN":   dashboard = new AdminDashboard(user); break;
            case "TEACHER": dashboard = new TeacherDashboard(user); break;
            default:        dashboard = new StudentDashboard(user); break;
        }
        dashboard.setVisible(true);
        dispose();
    }

    private void openRegister() {
        new RegisterView(this).setVisible(true);
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(UIHelper.TEXT_DARK);
        return l;
    }

    private JPanel center(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        p.setBackground(UIHelper.BG);
        p.add(c);
        return p;
    }
}
