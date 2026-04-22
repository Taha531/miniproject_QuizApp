package com.quizapp.view;

import com.quizapp.controller.AdminController;
import com.quizapp.controller.QuizController;
import com.quizapp.controller.ResultController;
import com.quizapp.model.Quiz;
import com.quizapp.model.Result;
import com.quizapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * AdminDashboard - Admin's control panel.
 * Member 4 owns this view.
 * Major Use Case: Manage Users
 * Minor Use Case: View Reports & Leaderboard
 */
public class AdminDashboard extends JFrame {

    private User admin;
    private AdminController adminController = new AdminController();
    private QuizController quizController = new QuizController();
    private ResultController resultController = new ResultController();

    private JTable userTable;
    private DefaultTableModel userTableModel;

    public AdminDashboard(User admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - " + admin.getUsername());
        setSize(850, 580);
        setLocationRelativeTo(null);
        UIHelper.applyFrame(this);
        buildUI();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIHelper.BG);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIHelper.BG);
        topBar.add(UIHelper.titleLabel("⚙️ Admin Panel"), BorderLayout.WEST);
        JButton logoutBtn = UIHelper.dangerButton("Logout");
        logoutBtn.addActionListener(e -> { new LoginView().setVisible(true); dispose(); });
        topBar.add(logoutBtn, BorderLayout.EAST);
        main.add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.addTab("👥 Manage Users", buildUsersTab());
        tabs.addTab("📋 All Quizzes", buildQuizzesTab());
        tabs.addTab("📊 Results Report", buildReportTab());
        tabs.addTab("🏆 Leaderboard", buildLeaderboardTab());
        main.add(tabs, BorderLayout.CENTER);

        setContentPane(main);
    }

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UIHelper.BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"ID", "Username", "Role"};
        userTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        userTable = new JTable(userTableModel);
        userTable.setRowHeight(28);
        userTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        userTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);
        loadUsers();

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(UIHelper.BG);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadUsers());

        JButton deleteBtn = UIHelper.dangerButton("Delete Selected User");
        deleteBtn.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
            int userId = (int) userTableModel.getValueAt(row, 0);
            String username = (String) userTableModel.getValueAt(row, 1);
            if ("admin".equals(username)) { JOptionPane.showMessageDialog(this, "Cannot delete the admin account."); return; }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete user \"" + username + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { adminController.deleteUser(userId); loadUsers(); }
        });

        btnRow.add(refreshBtn);
        btnRow.add(deleteBtn);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildQuizzesTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"ID", "Title", "Status", "Time Limit"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        List<Quiz> quizzes = quizController.getAllQuizzes();
        for (Quiz q : quizzes) {
            model.addRow(new Object[]{
                q.getId(), q.getTitle(),
                q.isPublished() ? "Published" : "Draft",
                q.getTimeLimitMinutes() > 0 ? q.getTimeLimitMinutes() + " min" : "No limit"
            });
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"Student", "Quiz", "Score", "Out Of", "Percentage", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        List<Result> results = resultController.getAllResults();
        for (Result r : results) {
            model.addRow(new Object[]{
                r.getStudentName(), r.getQuizTitle(),
                r.getScore(), r.getTotal(), r.getPercentage(), r.getAttemptedAt()
            });
        }
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildLeaderboardTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"Rank", "Student", "Quizzes Taken", "Average Score"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        for (String[] row : resultController.getLeaderboard()) model.addRow(row);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadUsers() {
        userTableModel.setRowCount(0);
        for (User u : adminController.getAllUsers()) {
            userTableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole()});
        }
    }
}
