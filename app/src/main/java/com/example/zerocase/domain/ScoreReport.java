package com.example.zerocase.domain;

import com.example.zerocase.data.model.Conclusion;
import com.example.zerocase.data.model.Indicator;

import java.util.Collections;
import java.util.List;

/** Immutable result of ScoringEngine.score(): the total AND the details used by the debrief. */
public final class ScoreReport {

    private final int total;
    private final int conclusionPoints;
    private final int indicatorPoints;
    private final int timelinePoints;

    private final boolean conclusionCorrect;
    private final Conclusion chosenConclusion;    // may be null
    private final Conclusion correctConclusion;   // may be null if the JSON is broken

    private final List<Indicator> hits;            // real indicators the user flagged
    private final List<Indicator> missed;          // real indicators the user did not flag
    private final List<Indicator> falsePositives;  // decoys the user flagged

    private final int timelineCorrectPairs;
    private final int timelineTotalPairs;

    ScoreReport(int total, int conclusionPoints, int indicatorPoints, int timelinePoints,
                boolean conclusionCorrect, Conclusion chosenConclusion, Conclusion correctConclusion,
                List<Indicator> hits, List<Indicator> missed, List<Indicator> falsePositives,
                int timelineCorrectPairs, int timelineTotalPairs) {
        this.total = total;
        this.conclusionPoints = conclusionPoints;
        this.indicatorPoints = indicatorPoints;
        this.timelinePoints = timelinePoints;
        this.conclusionCorrect = conclusionCorrect;
        this.chosenConclusion = chosenConclusion;
        this.correctConclusion = correctConclusion;
        this.hits = Collections.unmodifiableList(hits);
        this.missed = Collections.unmodifiableList(missed);
        this.falsePositives = Collections.unmodifiableList(falsePositives);
        this.timelineCorrectPairs = timelineCorrectPairs;
        this.timelineTotalPairs = timelineTotalPairs;
    }

    public int getTotal() { return total; }
    public int getConclusionPoints() { return conclusionPoints; }
    public int getIndicatorPoints() { return indicatorPoints; }
    public int getTimelinePoints() { return timelinePoints; }
    public boolean isConclusionCorrect() { return conclusionCorrect; }
    public Conclusion getChosenConclusion() { return chosenConclusion; }
    public Conclusion getCorrectConclusion() { return correctConclusion; }
    public List<Indicator> getHits() { return hits; }
    public List<Indicator> getMissed() { return missed; }
    public List<Indicator> getFalsePositives() { return falsePositives; }
    public int getTimelineCorrectPairs() { return timelineCorrectPairs; }
    public int getTimelineTotalPairs() { return timelineTotalPairs; }
    public boolean isTimelinePerfect() { return timelineCorrectPairs == timelineTotalPairs; }
}