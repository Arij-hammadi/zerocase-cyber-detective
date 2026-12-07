package com.example.zerocase.data.model;

/** An event to place on the timeline. The JSON order is the correct order. */
public class TimelineEvent {
    private String id;
    private String time;
    private String label;

    public String getId() { return id; }
    public String getTime() { return time; }
    public String getLabel() { return label; }
}