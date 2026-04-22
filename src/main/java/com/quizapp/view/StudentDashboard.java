package com.quizapp.view;

import com.quizapp.controller.QuizController;
import com.quizapp.controller.ResultController;
import com.quizapp.model.Quiz;
import com.quizapp.model.Result;
import com.quizapp.model.User;
import com.quizapp.observer.QuizObserver;
import com.quizapp.observer.QuizPublisher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * StudentDashboard - Student's main screen.
 * Implements QuizObserver to get notified when quizzes are published (Observer Pattern).
 * Member 3 owns this view.
 * Major Use Case: Take Quiz & Submit
 * Minor Use Case: View Score History
 */
public class StudentDashboard extends JFrame implements QuizObserver {

    private User student;
    private QuizController quizController = new QuizController();
    private ResultController resultController = new ResultController();
    private JTable quizTable;
    private DefaultTableModel quizTableModel;
    private JTable historyTable;
    private DefaultTableModel historyTableModel;

    public StudentDashboard(User student) {
        this.student = student;
        setTitle("Student Dashboard - " + student.getUsername());
        setSize(800, 560);
        setLocationRelativeTo(null);
        UIHelper.applyFrame(this);

        // Observer Pattern: register this dashboard to receive quiz notifications
        QuizPublisher.getInstance().addObserver(this);

        // Unregister when window closes
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                QuizPublisher.getInstance().removeObserver(StudentDashboard.this);
            }
        });

        buildUI();
        loadData();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIHelper.BG);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIHelper.BG);
        topBar.add(UIHelper.titleLabel("👋 Welcome, " + student.getUsername()), BorderLayout.WEST);
        JButton logoutBtn = UIHelper.dangerButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        topBar.add(logoutBtn, BorderLayout.EAST);
        main.add(topBar, BorderLayout.NORTH);

        // Tabbed pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));

        // Tab 1: Available Quizzes
        tabs.addTab("📝 Available Quizzes", buildQuizTab());

        // Tab 2: My Score History
        tabs.addTab("📊 My Scores", buildHistoryTab());

        // Tab 3: Leaderboard
        tabs.addTab("🏆 Leaderboard", buildLeaderboardTab());

        main.add(tabs, BorderLayout.CENTER);
        setContentPane(main);
    }

    private JPanel buildQuizTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UIHelper.BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"ID", "Title", "Description", "Questions", "Time Limit", "Status"};
        quizTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        quizTable = new JTable(quizTableModel);
        quizTable.setRowHeight(28);
        quizTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        quizTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        quizTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(quizTable), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(UIHelper.BG);
        JButton takeBtn = UIHelper.successButton("Take Selected Quiz");
        takeBtn.addActionListener(e -> startQuiz());
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadData());
        btnRow.add(takeBtn);
        btnRow.add(refreshBtn);
        panel.add(btnRow, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"Quiz Title", "Score", "Out Of", "Percentage", "Date"};
        historyTableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(historyTableModel);
        historyTable.setRowHeight(28);
        historyTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        historyTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildLeaderboardTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIHelper.BG);
        panel.setBorder(new EmptyBorder(10, 0, 0, 0));

        String[] cols = {"Rank", "Student", "Quizzes Taken", "Average Score"};
        DefaultTableModel lbModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable lbTable = new JTable(lbModel);
        lbTable.setRowHeight(28);
        lbTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lbTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        List<String[]> leaderboard = resultController.getLeaderboard();
        for (String[] row : leaderboard) lbModel.addRow(row);

        panel.add(new JScrollPane(lbTable), BorderLayout.CENTER);
        JButton refreshLb = new JButton("Refresh Leaderboard");
        refreshLb.addActionListener(e -> {
            lbModel.setRowCount(0);
            for (String[] row : resultController.getLeaderboard()) lbModel.addRow(row);
        });
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btn.setBackground(UIHelper.BG);
        btn.add(refreshLb);
        panel.add(btn, BorderLayout.SOUTH);

        return panel;
    }

    private void loadData() {
        // Load available quizzes
        quizTableModel.setRowCount(0);
        List<Quiz> quizzes = quizController.getPublishedQuizzes();
        for (Quiz q : quizzes) {
            int qCount = quizController.getQuestions(q.getId()).size();
            boolean attempted = resultController.hasAttempted(student.getId(), q.getId());
            quizTableModel.addRow(new Object[]{
                q.getId(),
                q.getTitle(),
                q.getDescription(),
                qCount,
                q.getTimeLimitMinutes() > 0 ? q.getTimeLimitMinutes() + " min" : "No limit",
                attempted ? "✅ Attempted" : "Not Attempted"
            });
        }

        // Load score history
        historyTableModel.setRowCount(0);
        List<Result> history = resultController.getStudentHistory(student.getId());
        for (Result r : history) {
            historyTableModel.addRow(new Object[]{
                r.getQuizTitle(), r.getScore(), r.getTotal(),
                r.getPercentage(), r.getAttemptedAt()
            });
        }
    }

    private void startQuiz() {
        int row = quizTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a quiz to take.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int quizId = (int) quizTableModel.getValueAt(row, 0);
        String status = (String) quizTableModel.getValueAt(row, 5);

        if (status.contains("Attempted")) {
            JOptionPane.showMessageDialog(this, "You have already attempted this quiz.", "Already Attempted", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Quiz> quizzes = quizController.getPublishedQuizzes();
        Quiz selected = quizzes.stream().filter(q -> q.getId() == quizId).findFirst().orElse(null);
        if (selected == null) return;

        if (quizController.getQuestions(quizId).isEmpty()) {
            JOptionPane.showMessageDialog(this, "This quiz has no questions yet.", "Empty Quiz", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new TakeQuizView(this, selected, student, quizController, resultController).setVisible(true);
        loadData();
    }

    /**
     * Observer Pattern callback - called when a teacher publishes a quiz.
     */
    @Override
    public void onQuizPublished(String quizTitle) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "New quiz available: \"" + quizTitle + "\"",
                "New Quiz Published!", JOptionPane.INFORMATION_MESSAGE);
            loadData();
        });
    }

    private void logout() {
        QuizPublisher.getInstance().removeObserver(this);
        new LoginView().setVisible(true);
        dispose();
    }
}
