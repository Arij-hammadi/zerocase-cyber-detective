package com.example.zerocase.data.model;

/** One line of an authentication / access / system log. */
public class LogEntry {
    private String id;
    private String timestamp;
    private String actor;    // user or system account
    private String ip;
    private String action;   // LOGIN, FILE_DELETE, MAIL_RECEIVED...
    private String status;   // OK, INFO, WARN, FAIL
    private String detail;

    public String getId() { return id; }
    public String getTimestamp() { return timestamp; }
    public String getActor() { return actor; }
    public String getIp() { return ip; }
    public String getAction() { return action; }
    public String getStatus() { return status; }
    public String getDetail() { return detail; }
}