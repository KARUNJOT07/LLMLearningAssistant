package com.learningassistant.app.models;

import java.io.Serializable;
import java.util.List;

public class Quiz implements Serializable {
    private int    id;
    private String title;
    private String description;
    private String topicTag;
    private List<Question> questions;

    public Quiz(int id, String title, String description,
                String topicTag, List<Question> questions) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.topicTag    = topicTag;
        this.questions   = questions;
    }

    public int            getId()          { return id; }
    public String         getTitle()       { return title; }
    public String         getDescription() { return description; }
    public String         getTopicTag()    { return topicTag; }
    public List<Question> getQuestions()   { return questions; }
}
