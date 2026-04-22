package com.quizapp.view;

import com.quizapp.controller.QuizController;
import com.quizapp.model.Question;
import com.quizapp.model.Quiz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * AddQuestionsView - Dialog for teacher to add MCQ questions to a quiz.
 * Member 2 owns this view.
 */
public class AddQuestionsView extends JDialog {

    private Quiz quiz;
    private QuizController quizController;
    private JPanel questionListPanel;

    public AddQuestionsView(JFrame parent, Quiz quiz, QuizController quizController) {
        super(parent, "Add Questions - " + quiz.getTitle(), true);
        this.quiz = quiz;
        this.quizController = quizController;
        setSize(600, 500);
        setLocationRelativeTo(parent);
        buildUI();
        loadExistingQuestions();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UIHelper.BG);
        main.setBorder(new EmptyBorder(15, 15, 15, 15));

        main.add(UIHelper.titleLabel("Questions for: " + quiz.getTitle()), BorderLayout.NORTH);

        questionListPanel = new JPanel();
        questionListPanel.setLayout(new BoxLayout(questionListPanel, BoxLayout.Y_AXIS));
        questionListPanel.setBackground(UIHelper.BG);
        main.add(new JScrollPane(questionListPanel), BorderLayout.CENTER);

        JButton addBtn = UIHelper.primaryButton("+ Add New Question");
        addBtn.addActionListener(e -> showAddQuestionDialog());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(UIHelper.BG);
        btnPanel.add(addBtn);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void loadExistingQuestions() {
        questionListPanel.removeAll();
        List<Question> questions = quizController.getQuestions(quiz.getId());
        if (questions.isEmpty()) {
            questionListPanel.add(UIHelper.subtitleLabel("No questions yet. Add some!"));
        }
        int i = 1;
        for (Question q : questions) {
            JPanel card = UIHelper.card();
            card.setLayout(new BorderLayout());
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            JLabel ql = new JLabel("<html><b>Q" + i + ":</b> " + q.getQuestionText() +
                "<br>A: " + q.getOptionA() + " &nbsp; B: " + q.getOptionB() +
                " &nbsp; C: " + q.getOptionC() + " &nbsp; D: " + q.getOptionD() +
                " &nbsp; <font color='green'>✓ " + q.getCorrectOption() + "</font></html>");
            ql.setFont(new Font("SansSerif", Font.PLAIN, 12));
            card.add(ql, BorderLayout.CENTER);
            questionListPanel.add(card);
            questionListPanel.add(Box.createVerticalStrut(6));
            i++;
        }
        questionListPanel.revalidate();
        questionListPanel.repaint();
    }

    private void showAddQuestionDialog() {
        JTextField qText = UIHelper.textField();
        JTextField optA = UIHelper.textField();
        JTextField optB = UIHelper.textField();
        JTextField optC = UIHelper.textField();
        JTextField optD = UIHelper.textField();
        JComboBox<String> correct = new JComboBox<>(new String[]{"A", "B", "C", "D"});

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 5));
        panel.add(new JLabel("Question:")); panel.add(qText);
        panel.add(new JLabel("Option A:")); panel.add(optA);
        panel.add(new JLabel("Option B:")); panel.add(optB);
        panel.add(new JLabel("Option C:")); panel.add(optC);
        panel.add(new JLabel("Option D:")); panel.add(optD);
        panel.add(new JLabel("Correct Answer:")); panel.add(correct);

        int res = JOptionPane.showConfirmDialog(this, panel, "Add Question", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            if (qText.getText().isBlank() || optA.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Fill in all fields.");
                return;
            }
            quizController.addQuestion(
                quiz.getId(),
                qText.getText().trim(),
                optA.getText().trim(),
                optB.getText().trim(),
                optC.getText().trim(),
                optD.getText().trim(),
                (String) correct.getSelectedItem()
            );
            loadExistingQuestions();
        }
    }
}
