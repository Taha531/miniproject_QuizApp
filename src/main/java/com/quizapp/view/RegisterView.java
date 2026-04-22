package com.quizapp.view;

import com.quizapp.controller.AuthController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * RegisterView - Registration screen for new students/teachers.
 * Member 1 owns this view (minor use case).
 */
public class RegisterView extends JDialog {

    private AuthController authController = new AuthController();
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;

    public RegisterView(JFrame parent) {
        super(parent, "Register New Account", true);
        setSize(380, 380);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new GridLayout(0, 1, 0, 12));
        main.setBackground(UIHelper.BG);
        main.setBorder(new EmptyBorder(25, 35, 25, 35));

        main.add(UIHelper.titleLabel("Create Account"));

        main.add(bold("Username"));
        usernameField = UIHelper.textField();
        main.add(usernameField);

        main.add(bold("Password"));
        passwordField = UIHelper.passwordField();
        main.add(passwordField);

        main.add(bold("Register As"));
        roleCombo = new JComboBox<>(new String[]{"STUDENT", "TEACHER"});
        roleCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        main.add(roleCombo);

        JButton registerBtn = UIHelper.successButton("Create Account");
        registerBtn.addActionListener(e -> doRegister());
        main.add(registerBtn);

        setContentPane(main);
    }

    private void doRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        AuthController ctrl = new AuthController();
        boolean success = ctrl.register(username, password, role);
        if (success) {
            JOptionPane.showMessageDialog(this, "Account created! You can now login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Username already taken. Try another.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel bold(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(UIHelper.TEXT_DARK);
        return l;
    }
}
