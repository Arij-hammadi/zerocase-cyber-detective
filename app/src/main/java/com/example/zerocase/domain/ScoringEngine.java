package com.example.zerocase.domain;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.Conclusion;
import com.example.zerocase.data.model.Indicator;
import com.example.zerocase.data.model.TimelineEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pure scoring logic (no Android, no Firebase).
 * Conclusion 40 + Indicators 40 + Timeline 20 = 100.
 */
public final class ScoringEngine {

    public static final int CONCLUSION_POINTS = 40;
    public static final int INDICATOR_POINTS = 40;
    public static final int TIMELINE_POINTS = 20;
    /** Each decoy flagged cancels this many correct flags: "flag everything" does not pay. */
    public static final int DECOY_PENALTY_WEIGHT = 2;

    private ScoringEngine() { }

    public static ScoreReport score(CaseFile caseFile, Collection<String> flaggedIds,
                                    List<String> timelineOrder, String conclusionId) {
        Set<String> flagged = new HashSet<>(flaggedIds);

        // ---- 1. Indicators: hits, misses, decoys ----
        List<Indicator> hits = new ArrayList<>();
        List<Indicator> missed = new ArrayList<>();
        List<Indicator> falsePositives = new ArrayList<>();
        for (Indicator i : caseFile.getIndicators()) {
            boolean isFlagged = flagged.contains(i.getId());
            if (i.isCorrect()) {
                if (isFlagged) hits.add(i); else missed.add(i);
            } else if (isFlagged) {
                falsePositives.add(i);
            }
        }
        int totalCorrect = hits.size() + missed.size();
        int net = Math.max(0, hits.size() - DECOY_PENALTY_WEIGHT * falsePositives.size());
        int indicatorPoints = totalCorrect == 0
                ? INDICATOR_POINTS
                : Math.round(INDICATOR_POINTS * net / (float) totalCorrect);

        // ---- 2. Timeline: share of event pairs in the correct relative order ----
        List<String> correctOrder = new ArrayList<>();
        for (TimelineEvent e : caseFile.getTimeline()) correctOrder.add(e.getId());
        int n = correctOrder.size();
        int totalPairs = n * (n - 1) / 2;
        int correctPairs = correctPairs(correctOrder, timelineOrder);
        int timelinePoints = totalPairs == 0
                ? TIMELINE_POINTS
                : Math.round(TIMELINE_POINTS * correctPairs / (float) totalPairs);

        // ---- 3. Conclusion ----
        Conclusion correct = caseFile.getCorrectConclusion();
        Conclusion chosen = null;
        for (Conclusion c : caseFile.getConclusions()) {
            if (c.getId().equals(conclusionId)) chosen = c;
        }
        boolean conclusionCorrect = correct != null && correct.getId().equals(conclusionId);
        int conclusionPoints = conclusionCorrect ? CONCLUSION_POINTS : 0;

        int total = Math.max(0, Math.min(100, conclusionPoints + indicatorPoints + timelinePoints));
        return new ScoreReport(total, conclusionPoints, indicatorPoints, timelinePoints,
                conclusionCorrect, chosen, correct, hits, missed, falsePositives,
                correctPairs, totalPairs);
    }

    /** Pairs (a, b) with a before b in the correct order AND in the user's order. */
    static int correctPairs(List<String> correctOrder, List<String> userOrder) {
        Map<String, Integer> userPosition = new HashMap<>();
        for (int i = 0; i < userOrder.size(); i++) userPosition.put(userOrder.get(i), i);

        int count = 0;
        for (int i = 0; i < correctOrder.size(); i++) {
            for (int j = i + 1; j < correctOrder.size(); j++) {
                Integer pi = userPosition.get(correctOrder.get(i));
                Integer pj = userPosition.get(correctOrder.get(j));
                if (pi != null && pj != null && pi < pj) count++;
            }
        }
        return count;
    }
}