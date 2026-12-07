package com.example.zerocase.data.model;

import java.util.ArrayList;
import java.util.List;

/** The user's submitted result for one case (Firestore: users/{uid}/results/{caseId}). */
public class CaseResult {
    private final String caseId;
    private final int score;                    // 0..100
    private final boolean conclusionCorrect;
    private final List<String> flaggedIds;      // Indicator ids flagged by the user
    private final List<String> timelineOrder;   // TimelineEvent ids in the user's order

    public CaseResult(String caseId, int score, boolean conclusionCorrect,
                      List<String> flaggedIds, List<String> timelineOrder) {
        this.caseId = caseId;
        this.score = score;
        this.conclusionCorrect = conclusionCorrect;
        this.flaggedIds = flaggedIds != null ? flaggedIds : new ArrayList<>();
        this.timelineOrder = timelineOrder != null ? timelineOrder : new ArrayList<>();
    }

    public String getCaseId() { return caseId; }
    public int getScore() { return score; }
    public boolean isConclusionCorrect() { return conclusionCorrect; }
    public List<String> getFlaggedIds() { return flaggedIds; }
    public List<String> getTimelineOrder() { return timelineOrder; }
}