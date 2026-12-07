package com.example.zerocase.data.model;

/**
 * Something the investigator can flag as suspicious.
 * targetId points to an Evidence, LogEntry or Message id.
 * correct == false means it is a decoy (flagging it costs points).
 */
public class Indicator {
    private String id;
    private String targetId;
    private String label;
    private boolean correct;
    private String explanation;

    public String getId() { return id; }
    public String getTargetId() { return targetId; }
    public String getLabel() { return label; }
    public boolean isCorrect() { return correct; }
    public String getExplanation() { return explanation; }
}