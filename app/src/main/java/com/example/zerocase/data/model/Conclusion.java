package com.example.zerocase.data.model;

/** A possible final verdict. Exactly one per case is correct. */
public class Conclusion {
    private String id;
    private String label;
    private boolean correct;
    private String explanation;

    public String getId() { return id; }
    public String getLabel() { return label; }
    public boolean isCorrect() { return correct; }
    public String getExplanation() { return explanation; }
}