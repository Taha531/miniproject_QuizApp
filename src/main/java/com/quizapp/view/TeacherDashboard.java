package com.quizapp.view;

import com.quizapp.controller.QuizController;
import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * TeacherDashboard - Teacher's main screen.
 * Member 2 owns this view.
 * Major Use Case: Create & Manage Quizzes
 * Minor Use Case: View all quizzes
 */
public class TeacherDashboard extends JFrame {

    private User teacher;
    private QuizController quizController = new QuizController();
    private JTable quizTable;
    private DefaultTableModel tableModel;

    public TeacherDashboard(User teacher) {
        this.teacher = teacher;
        setTitle("Teacher Dashboard - " + teacher.getUsername());
        setSize(750, 520);
        setLocationRelativeTo(null);
        UIHelper.applyFrame(this);
        buildUI();
        loadQuizzes();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIHelper.BG);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIHelper.BG);
        JLabel title = UIHelper.titleLabel("📋 My Quizzes");
        topBar.add(title, BorderLayout.WEST);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(UIHelper.BG);
        JButton createBtn = UIHelper.primaryButton("+ New Quiz");
        createBtn.addActionListener(e -> openCreateQuiz());
        JButton logoutBtn = UIHelper.dangerButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        btnPanel.add(createBtn);
        btnPanel.add(logoutBtn);
        topBar.add(btnPanel, BorderLayout.EAST);
        main.add(topBar, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Title", "Questions", "Status", "Time Limit"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        quizTable = new JTable(tableModel);
        quizTable.setRowHeight(28);
        quizTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        quizTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        quizTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        main.add(new JScrollPane(quizTable), BorderLayout.CENTER);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setBackground(UIHelper.BG);

        JButton addQBtn = UIHelper.primaryButton("+ Add Questions");
        addQBtn.addActionListener(e -> openAddQuestions());
        actions.add(addQBtn);

        JButton publishBtn = UIHelper.successButton("Publish / Unpublish");
        publishBtn.addActionListener(e -> togglePublish());
        actions.add(publishBtn);

        JButton deleteBtn = UIHelper.dangerButton("Delete Quiz");
        deleteBtn.addActionListener(e -> deleteQuiz());
        actions.add(deleteBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadQuizzes());
        actions.add(refreshBtn);

        main.add(actions, BorderLayout.SOUTH);
        setContentPane(main);
    }

    private void loadQuizzes() {
        tableModel.setRowCount(0);
        List<Quiz> quizzes = quizController.getTeacherQuizzes(teacher.getId());
        for (Quiz q : quizzes) {
            int qCount = quizController.getQuestions(q.getId()).size();
            tableModel.addRow(new Object[]{
                q.getId(),
                q.getTitle(),
                qCount + " questions",
                q.isPublished() ? "Published" : "Draft",
                q.getTimeLimitMinutes() > 0 ? q.getTimeLimitMinutes() + " min" : "No limit"
            });
        }
    }

    private Quiz getSelectedQuiz() {
        int row = quizTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a quiz first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int quizId = (int) tableModel.getValueAt(row, 0);
        List<Quiz> quizzes = quizController.getTeacherQuizzes(teacher.getId());
        return quizzes.stream().filter(q -> q.getId() == quizId).findFirst().orElse(null);
    }

    private void openCreateQuiz() {
        // Dialog to create quiz
        JTextField titleField = UIHelper.textField();
        JTextField descField = UIHelper.textField();
        JTextField timeField = UIHelper.textField();
        timeField.setText("0");

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.add(new JLabel("Quiz Title:")); panel.add(titleField);
        panel.add(new JLabel("Description:")); panel.add(descField);
        panel.add(new JLabel("Time Limit (minutes, 0 = no limit):")); panel.add(timeField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create New Quiz", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText().trim();
            String desc = descField.getText().trim();
            if (title.isEmpty()) { JOptionPane.showMessageDialog(this, "Title is required."); return; }
            int timeLimit = 0;
            try { timeLimit = Integer.parseInt(timeField.getText().trim()); } catch (Exception ignored) {}

            int newId = quizController.createQuiz(title, desc, teacher.getId(), timeLimit);
            if (newId > 0) {
                JOptionPane.showMessageDialog(this, "Quiz created! Now add questions to it.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadQuizzes();
            }
        }
    }

    private void openAddQuestions() {
        Quiz quiz = getSelectedQuiz();
        if (quiz == null) return;
        new AddQuestionsView(this, quiz, quizController).setVisible(true);
        loadQuizzes();
    }

    private void togglePublish() {
        Quiz quiz = getSelectedQuiz();
        if (quiz == null) return;
        List<Question> questions = quizController.getQuestions(quiz.getId());
        if (!quiz.isPublished() && questions.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add at least one question before publishing.", "Cannot Publish", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!quiz.isPublished()) {
            quizController.publishQuiz(quiz.getId(), quiz.getTitle());
            JOptionPane.showMessageDialog(this, "Quiz published! Students can now take it.", "Published", JOptionPane.INFORMATION_MESSAGE);
        } else {
            quizController.unpublishQuiz(quiz.getId());
            JOptionPane.showMessageDialog(this, "Quiz unpublished (set back to Draft).", "Unpublished", JOptionPane.INFORMATION_MESSAGE);
        }
        loadQuizzes();
    }

    private void deleteQuiz() {
        Quiz quiz = getSelectedQuiz();
        if (quiz == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete quiz \"" + quiz.getTitle() + "\"?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            quizController.deleteQuiz(quiz.getId());
            loadQuizzes();
        }
    }

    private void logout() {
        new LoginView().setVisible(true);
        dispose();
    }
}
