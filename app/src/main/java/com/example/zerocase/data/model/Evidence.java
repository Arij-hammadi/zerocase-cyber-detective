package com.example.zerocase.data.model;

/** A clue card displayed on the Evidence Board. */
public class Evidence {
    private String id;
    private String type;     // EMAIL_HEADER, URL, ATTACHMENT, GEOIP, HR_RECORD...
    private String title;
    private String content;
    private int x;           // position on the board, in dp
    private int y;

    public String getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public int getX() { return x; }
    public int getY() { return y; }
}