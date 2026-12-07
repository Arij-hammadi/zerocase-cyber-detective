package com.example.zerocase.data.model;

import java.util.ArrayList;
import java.util.List;

/** Root object of one investigation (one JSON file in assets/cases/). */
public class CaseFile {
    private String id;
    private String title;
    private String difficulty;   // BEGINNER, INTERMEDIATE
    private String category;
    private String briefing;
    private String objective;
    private String debrief;      // final lesson shown after submission

    private List<Evidence> evidence = new ArrayList<>();
    private List<BoardLink> links = new ArrayList<>();
    private List<LogEntry> logs = new ArrayList<>();
    private List<Message> messages = new ArrayList<>();
    private List<Indicator> indicators = new ArrayList<>();
    private List<TimelineEvent> timeline = new ArrayList<>();
    private List<Conclusion> conclusions = new ArrayList<>();

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDifficulty() { return difficulty; }
    public String getCategory() { return category; }
    public String getBriefing() { return briefing; }
    public String getObjective() { return objective; }
    public String getDebrief() { return debrief; }
    public List<Evidence> getEvidence() { return evidence; }
    public List<BoardLink> getLinks() { return links; }
    public List<LogEntry> getLogs() { return logs; }
    public List<Message> getMessages() { return messages; }
    public List<Indicator> getIndicators() { return indicators; }
    public List<TimelineEvent> getTimeline() { return timeline; }
    public List<Conclusion> getConclusions() { return conclusions; }

    /** Indicators that can be flagged on a given evidence / log / message. */
    public List<Indicator> getIndicatorsFor(String targetId) {
        List<Indicator> result = new ArrayList<>();
        for (Indicator i : indicators) {
            if (i.getTargetId().equals(targetId)) result.add(i);
        }
        return result;
    }

    /** The single correct verdict, or null if the JSON is broken. */
    public Conclusion getCorrectConclusion() {
        for (Conclusion c : conclusions) {
            if (c.isCorrect()) return c;
        }
        return null;
    }
}