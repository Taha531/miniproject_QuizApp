package com.quizapp.controller;

import com.quizapp.dao.QuizDAO;
import com.quizapp.decorator.BasicQuiz;
import com.quizapp.decorator.QuizInterface;
import com.quizapp.decorator.TimedQuizDecorator;
import com.quizapp.model.Question;
import com.quizapp.model.Quiz;
import com.quizapp.observer.QuizPublisher;

import java.util.List;

/**
 * QuizController - MVC Controller for quiz management.
 *
 * Uses Decorator Pattern when creating timed quizzes.
 * Uses Observer Pattern when publishing quizzes.
 *
 * Member 2 owns this controller.
 */
public class QuizController {

    private QuizDAO quizDAO = new QuizDAO();

    /**
     * MAJOR USE CASE: Create Quiz
     * Uses Decorator pattern to optionally add a time limit.
     */
    public int createQuiz(String title, String description, int teacherId, int timeLimitMinutes) {
        // Decorator Pattern: wrap BasicQuiz with TimedQuizDecorator if time limit set
        QuizInterface quizInfo;
        if (timeLimitMinutes > 0) {
            quizInfo = new TimedQuizDecorator(new BasicQuiz(title, description), timeLimitMinutes);
        } else {
            quizInfo = new BasicQuiz(title, description);
        }
        System.out.println("Creating: " + quizInfo.getDisplayInfo());

        Quiz quiz = new Quiz();
        quiz.setTitle(quizInfo.getTitle());
        quiz.setDescription(quizInfo.getDescription());
        quiz.setCreatedBy(teacherId);
        quiz.setPublished(false);
        quiz.setTimeLimitMinutes(quizInfo.getTimeLimitMinutes());

        return quizDAO.createQuiz(quiz);
    }

    /** Add a question to a quiz */
    public void addQuestion(int quizId, String questionText, String a, String b, String c, String d, String correct) {
        Question q = new Question();
        q.setQuizId(quizId);
        q.setQuestionText(questionText);
        q.setOptionA(a);
        q.setOptionB(b);
        q.setOptionC(c);
        q.setOptionD(d);
        q.setCorrectOption(correct);
        quizDAO.addQuestion(q);
    }

    /**
     * MAJOR USE CASE: Publish Quiz
     * Uses Observer Pattern to notify all registered student dashboards.
     */
    public void publishQuiz(int quizId, String quizTitle) {
        quizDAO.setPublished(quizId, true);
        // Observer Pattern: notify all students watching for new quizzes
        QuizPublisher.getInstance().notifyObservers(quizTitle);
    }

    public void unpublishQuiz(int quizId) {
        quizDAO.setPublished(quizId, false);
    }

    public void deleteQuiz(int quizId) {
        quizDAO.deleteQuiz(quizId);
    }

    public List<Quiz> getTeacherQuizzes(int teacherId) {
        return quizDAO.getQuizzesByTeacher(teacherId);
    }

    public List<Quiz> getPublishedQuizzes() {
        return quizDAO.getPublishedQuizzes();
    }

    public List<Quiz> getAllQuizzes() {
        return quizDAO.getAllQuizzes();
    }

    public List<Question> getQuestions(int quizId) {
        return quizDAO.getQuestionsByQuizId(quizId);
    }
}
