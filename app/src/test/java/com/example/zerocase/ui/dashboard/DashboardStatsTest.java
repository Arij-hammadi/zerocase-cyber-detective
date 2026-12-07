package com.example.zerocase.ui.dashboard;

import static org.junit.Assert.assertEquals;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.CaseResult;
import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DashboardStatsTest {

    private static CaseFile caseWithId(String id) {
        // CaseFile has no public constructor: build it the same way the app does (Gson)
        return new Gson().fromJson("{\"id\":\"" + id + "\"}", CaseFile.class);
    }

    private static CaseResult result(String id, int score) {
        return new CaseResult(id, score, true, null, null);
    }

    private final List<CaseFile> cases =
            Arrays.asList(caseWithId("case_001"), caseWithId("case_002"), caseWithId("case_003"));

    @Test public void noResultsMeansRookieWithZero() {
        DashboardStats s = DashboardStats.from(cases, new HashMap<>());
        assertEquals(0, s.getSolved());
        assertEquals(3, s.getTotal());
        assertEquals(0, s.getTotalScore());
        assertEquals(DashboardStats.Rank.ROOKIE, s.getRank());
    }

    @Test public void sumsScoresAndRanks() {
        Map<String, CaseResult> r = new HashMap<>();
        r.put("case_001", result("case_001", 85));
        r.put("case_002", result("case_002", 70));
        DashboardStats s = DashboardStats.from(cases, r);
        assertEquals(2, s.getSolved());
        assertEquals(155, s.getTotalScore());
        assertEquals(DashboardStats.Rank.ANALYST, s.getRank());
    }

    @Test public void ignoresResultsOfUnknownCases() {
        Map<String, CaseResult> r = new HashMap<>();
        r.put("case_999", result("case_999", 100));
        assertEquals(0, DashboardStats.from(cases, r).getSolved());
    }
}