package com.learningassistant.app.models;

public class QuizResult {
    private Question question;
    private int      userAnswerIndex;   // -1 = not answered
    private String   aiExplanation;
    private String   promptUsed;
    private boolean  isLoadingExplanation;
    private boolean  hasExplanation;

    public QuizResult(Question question, int userAnswerIndex) {
        this.question        = question;
        this.userAnswerIndex = userAnswerIndex;
    }

    public Question getQuestion()          { return question; }
    public int      getUserAnswerIndex()   { return userAnswerIndex; }
    public boolean  isCorrect() {
        return userAnswerIndex == question.getCorrectIndex();
    }
    public String  getAiExplanation()      { return aiExplanation; }
    public void    setAiExplanation(String e) { aiExplanation = e; }
    public String  getPromptUsed()         { return promptUsed; }
    public void    setPromptUsed(String p) { promptUsed = p; }
    public boolean isLoadingExplanation()  { return isLoadingExplanation; }
    public void    setLoadingExplanation(boolean b) { isLoadingExplanation = b; }
    public boolean hasExplanation()        { return hasExplanation; }
    public void    setHasExplanation(boolean b) { hasExplanation = b; }
}
