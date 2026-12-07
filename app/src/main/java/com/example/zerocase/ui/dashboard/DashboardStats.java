package com.example.zerocase.ui.dashboard;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.CaseResult;

import java.util.List;
import java.util.Map;

/** Pure calculation of the dashboard header (no Android, unit-testable). */
public final class DashboardStats {

    public enum Rank { ROOKIE, ANALYST, DETECTIVE }

    private final int solved;
    private final int total;
    private final int totalScore;

    private DashboardStats(int solved, int total, int totalScore) {
        this.solved = solved;
        this.total = total;
        this.totalScore = totalScore;
    }

    /** Only results whose case still exists are counted. */
    public static DashboardStats from(List<CaseFile> cases, Map<String, CaseResult> results) {
        int solved = 0;
        int score = 0;
        for (CaseFile c : cases) {
            CaseResult r = results.get(c.getId());
            if (r != null) {
                solved++;
                score += r.getScore();
            }
        }
        return new DashboardStats(solved, cases.size(), score);
    }

    public int getSolved() { return solved; }
    public int getTotal() { return total; }
    public int getTotalScore() { return totalScore; }

    public Rank getRank() {
        if (totalScore >= 200) return Rank.DETECTIVE;
        if (totalScore >= 100) return Rank.ANALYST;
        return Rank.ROOKIE;
    }
}