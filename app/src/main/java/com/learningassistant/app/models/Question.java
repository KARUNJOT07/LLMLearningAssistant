package com.learningassistant.app.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Question implements Serializable {
    private int    id;
    private String text;
    private List<String> options;
    private int    correctIndex;   // 0-based

    public Question(int id, String text, List<String> options, int correctIndex) {
        this.id           = id;
        this.text         = text;
        this.options      = options;
        this.correctIndex = correctIndex;
    }

    public int         getId()           { return id; }
    public String      getText()         { return text; }
    public List<String> getOptions()     { return options; }
    public int         getCorrectIndex() { return correctIndex; }
    public String      getCorrectAnswer(){ return options.get(correctIndex); }
}
