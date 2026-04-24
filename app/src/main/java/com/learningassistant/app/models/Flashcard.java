package com.learningassistant.app.models;

public class Flashcard {
    private String front;
    private String back;
    private boolean isFlipped = false;

    public Flashcard(String front, String back) {
        this.front = front;
        this.back  = back;
    }

    public String  getFront()    { return front; }
    public String  getBack()     { return back; }
    public boolean isFlipped()   { return isFlipped; }
    public void    flip()        { isFlipped = !isFlipped; }
}
