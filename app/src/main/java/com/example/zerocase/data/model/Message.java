package com.example.zerocase.data.model;

import java.util.ArrayList;
import java.util.List;

/** An email or internal message linked to the case. */
public class Message {
    private String id;
    private String from;
    private String to;
    private String date;
    private String subject;
    private String body;
    private List<String> urls = new ArrayList<>();

    public String getId() { return id; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getDate() { return date; }
    public String getSubject() { return subject; }
    public String getBody() { return body; }
    public List<String> getUrls() { return urls; }
}