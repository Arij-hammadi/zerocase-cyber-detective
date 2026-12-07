package com.example.zerocase.data.model;

/** A visual connection ("string") between two evidence cards. */
public class BoardLink {
    private String from;   // Evidence id
    private String to;     // Evidence id

    public String getFrom() { return from; }
    public String getTo() { return to; }
}