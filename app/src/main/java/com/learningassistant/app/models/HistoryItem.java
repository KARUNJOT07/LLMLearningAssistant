package com.learningassistant.app.models;

import java.io.Serializable;

public class HistoryItem implements Serializable {
    private int id;
    private String questionText;
    private String userAnswer;
    private String correctAnswer;
    private boolean isCorrect;
    private long timestamp;
    private String subject;

    // Empty constructor
    public HistoryItem() {
    }

    // Full constructor
    public HistoryItem(int id, String questionText, String userAnswer,
                       String correctAnswer, boolean isCorrect, long timestamp, String subject) {
        this.id = id;
        this.questionText = questionText;
        this.userAnswer = userAnswer;
        this.correctAnswer = correctAnswer;
        this.isCorrect = isCorrect;
        this.timestamp = timestamp;
        this.subject = subject;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getSubject() {
        return subject;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public void setCorrect(boolean correct) {
        isCorrect = correct;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }
}