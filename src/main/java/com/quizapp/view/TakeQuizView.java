package com.quizapp.view;

import com.quizapp.controller.QuizController;
import com.quizapp.controller.ResultController;
import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.model.Result;
import com.quizapp.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TakeQuizView - Screen where students answer quiz questions.
 * Member 3 owns this view.
 * Major Use Case: Take Quiz & Submit
 */
public class TakeQuizView extends JDialog {

    private Quiz quiz;
    private User student;
    private QuizController quizController;
    private ResultController resultController;
    private List<Question> questions;
    private Map<Integer, String> answers = new HashMap<>();

    private int currentIndex = 0;
    private JLabel questionLabel;
    private ButtonGroup optionsGroup;
    private JRadioButton btnA, btnB, btnC, btnD;
    private JLabel progressLabel;
    private JButton prevBtn, nextBtn, submitBtn;
    private JLabel timerLabel;
    private Timer countdownTimer;
    private int secondsLeft;

    public TakeQuizView(JFrame parent, Quiz quiz, User student,
                        QuizController qc, ResultController rc) {
        super(parent, "Taking Quiz: " + quiz.getTitle(), true);
        this.quiz = quiz;
        this.student = student;
        this.quizController = qc;
        this.resultController = rc;
        this.questions = qc.getQuestions(quiz.getId());
        setSize(620, 450);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        buildUI();
        showQuestion(0);
        if (quiz.getTimeLimitMinutes() > 0) startTimer();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIHelper.BG);
        main.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIHelper.BG);
        header.add(UIHelper.titleLabel(quiz.getTitle()), BorderLayout.WEST);
        timerLabel = new JLabel("");
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        timerLabel.setForeground(UIHelper.DANGER);
        header.add(timerLabel, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        // Question area
        JPanel qPanel = UIHelper.card();
        qPanel.setLayout(new BoxLayout(qPanel, BoxLayout.Y_AXIS));

        progressLabel = new JLabel("Question 1 of " + questions.size());
        progressLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        progressLabel.setForeground(UIHelper.TEXT_MID);
        progressLabel.setAlignmentX(LEFT_ALIGNMENT);
        qPanel.add(progressLabel);
        qPanel.add(Box.createVerticalStrut(10));

        questionLabel = new JLabel("<html><b>Question text</b></html>");
        questionLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        questionLabel.setAlignmentX(LEFT_ALIGNMENT);
        qPanel.add(questionLabel);
        qPanel.add(Box.createVerticalStrut(15));

        optionsGroup = new ButtonGroup();
        btnA = radioBtn("A");
        btnB = radioBtn("B");
        btnC = radioBtn("C");
        btnD = radioBtn("D");
        optionsGroup.add(btnA); optionsGroup.add(btnB);
        optionsGroup.add(btnC); optionsGroup.add(btnD);

        for (JRadioButton rb : new JRadioButton[]{btnA, btnB, btnC, btnD}) {
            rb.setAlignmentX(LEFT_ALIGNMENT);
            qPanel.add(rb);
            qPanel.add(Box.createVerticalStrut(5));
        }

        main.add(qPanel, BorderLayout.CENTER);

        // Navigation
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        nav.setBackground(UIHelper.BG);
        prevBtn = new JButton("← Previous");
        prevBtn.addActionListener(e -> navigate(-1));
        nextBtn = UIHelper.primaryButton("Next →");
        nextBtn.addActionListener(e -> navigate(1));
        submitBtn = UIHelper.successButton("Submit Quiz");
        submitBtn.addActionListener(e -> submitQuiz());

        nav.add(prevBtn);
        nav.add(nextBtn);
        nav.add(submitBtn);
        main.add(nav, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private JRadioButton radioBtn(String option) {
        JRadioButton rb = new JRadioButton();
        rb.setFont(new Font("SansSerif", Font.PLAIN, 14));
        rb.setBackground(UIHelper.CARD_BG);
        rb.addActionListener(e -> answers.put(questions.get(currentIndex).getId(), option));
        return rb;
    }

    private void showQuestion(int index) {
        if (index < 0 || index >= questions.size()) return;
        currentIndex = index;
        Question q = questions.get(index);

        progressLabel.setText("Question " + (index + 1) + " of " + questions.size());
        questionLabel.setText("<html><b>" + q.getQuestionText() + "</b></html>");
        btnA.setText("A:  " + q.getOptionA());
        btnB.setText("B:  " + q.getOptionB());
        btnC.setText("C:  " + q.getOptionC());
        btnD.setText("D:  " + q.getOptionD());

        // Restore previously selected answer
        optionsGroup.clearSelection();
        String prev = answers.get(q.getId());
        if ("A".equals(prev)) btnA.setSelected(true);
        else if ("B".equals(prev)) btnB.setSelected(true);
        else if ("C".equals(prev)) btnC.setSelected(true);
        else if ("D".equals(prev)) btnD.setSelected(true);

        prevBtn.setEnabled(index > 0);
        nextBtn.setEnabled(index < questions.size() - 1);
        submitBtn.setVisible(index == questions.size() - 1);
    }

    private void navigate(int direction) {
        showQuestion(currentIndex + direction);
    }

    private void submitQuiz() {
        int answered = answers.size();
        if (answered < questions.size()) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "You answered " + answered + " of " + questions.size() + " questions.\nSubmit anyway?",
                "Unanswered Questions", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        if (countdownTimer != null) countdownTimer.stop();

        Result result = resultController.submitQuiz(student.getId(), quiz.getId(), questions, answers);
        JOptionPane.showMessageDialog(this,
            "Quiz submitted!\nYour score: " + result.getScore() + "/" + result.getTotal() +
            " (" + result.getPercentage() + ")",
            "Result", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private void startTimer() {
        secondsLeft = quiz.getTimeLimitMinutes() * 60;
        countdownTimer = new Timer(1000, e -> {
            secondsLeft--;
            int min = secondsLeft / 60;
            int sec = secondsLeft % 60;
            timerLabel.setText(String.format("⏱ %02d:%02d", min, sec));
            if (secondsLeft <= 0) {
                countdownTimer.stop();
                JOptionPane.showMessageDialog(this, "Time's up! Submitting automatically.");
                submitQuiz();
            }
        });
        countdownTimer.start();
    }
}
