package com.example.zerocase.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.zerocase.data.model.CaseFile;
import com.example.zerocase.data.model.Indicator;
import com.example.zerocase.data.model.TimelineEvent;
import com.google.gson.Gson;

import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ScoringEngineTest {

    // 4 real indicators (i1..i4), 1 decoy (d1), 4 timeline events, 2 conclusions
    private static final String FIXTURE = "{\"id\":\"t\","
            + "\"indicators\":["
            + "{\"id\":\"i1\",\"targetId\":\"x\",\"correct\":true},"
            + "{\"id\":\"i2\",\"targetId\":\"x\",\"correct\":true},"
            + "{\"id\":\"i3\",\"targetId\":\"x\",\"correct\":true},"
            + "{\"id\":\"i4\",\"targetId\":\"x\",\"correct\":true},"
            + "{\"id\":\"d1\",\"targetId\":\"x\",\"correct\":false}],"
            + "\"timeline\":[{\"id\":\"a\"},{\"id\":\"b\"},{\"id\":\"c\"},{\"id\":\"d\"}],"
            + "\"conclusions\":[{\"id\":\"ok\",\"correct\":true},{\"id\":\"bad\",\"correct\":false}]}";

    private final CaseFile fixture = new Gson().fromJson(FIXTURE, CaseFile.class);
    private final List<String> allReal = Arrays.asList("i1", "i2", "i3", "i4");
    private final List<String> rightOrder = Arrays.asList("a", "b", "c", "d");

    @Test public void perfectAnswerScores100() {
        ScoreReport r = ScoringEngine.score(fixture, allReal, rightOrder, "ok");
        assertEquals(100, r.getTotal());
        assertTrue(r.isConclusionCorrect());
        assertTrue(r.isTimelinePerfect());
        assertEquals(4, r.getHits().size());
        assertEquals(0, r.getMissed().size());
    }

    @Test public void wrongConclusionLoses40() {
        assertEquals(60, ScoringEngine.score(fixture, allReal, rightOrder, "bad").getTotal());
    }

    @Test public void noFlagsGivesZeroIndicatorPoints() {
        ScoreReport r = ScoringEngine.score(fixture, Collections.<String>emptyList(), rightOrder, "ok");
        assertEquals(0, r.getIndicatorPoints());
        assertEquals(4, r.getMissed().size());
        assertEquals(60, r.getTotal());
    }

    @Test public void eachDecoyCancelsTwoGoodFlags() {
        List<String> flags = new ArrayList<>(allReal);
        flags.add("d1");
        ScoreReport r = ScoringEngine.score(fixture, flags, rightOrder, "ok");
        // net = 4 - 2*1 = 2 -> 40 * 2 / 4 = 20
        assertEquals(20, r.getIndicatorPoints());
        assertEquals(1, r.getFalsePositives().size());
        assertEquals(80, r.getTotal());
    }

    @Test public void flaggingOnlyADecoyNeverGoesNegative() {
        ScoreReport r = ScoringEngine.score(fixture, Collections.singletonList("d1"), rightOrder, "ok");
        assertEquals(0, r.getIndicatorPoints());
    }

    @Test public void reversedTimelineScoresZeroOnTimeline() {
        ScoreReport r = ScoringEngine.score(fixture, allReal, Arrays.asList("d", "c", "b", "a"), "ok");
        assertEquals(0, r.getTimelinePoints());
        assertFalse(r.isTimelinePerfect());
    }

    @Test public void oneSwapGivesPartialCredit() {
        ScoreReport r = ScoringEngine.score(fixture, allReal, Arrays.asList("a", "b", "d", "c"), "ok");
        assertEquals(5, r.getTimelineCorrectPairs());   // 5 of 6 pairs still in order
        assertEquals(17, r.getTimelinePoints());        // round(20 * 5 / 6)
    }

    @Test public void unknownConclusionScoresZeroForConclusion() {
        ScoreReport r = ScoringEngine.score(fixture, allReal, rightOrder, "does_not_exist");
        assertEquals(0, r.getConclusionPoints());
        assertEquals(null, r.getChosenConclusion());
    }

    /** Integration: the perfect answer of every REAL case must give exactly 100. */
    @Test public void realCasesPerfectAnswerGives100() throws IOException {
        for (String name : new String[]{"case_001.json", "case_002.json", "case_003.json"}) {
            CaseFile c;
            try (Reader reader = new InputStreamReader(
                    new FileInputStream(new File("src/main/assets/cases/" + name)), StandardCharsets.UTF_8)) {
                c = new Gson().fromJson(reader, CaseFile.class);
            }
            List<String> flags = new ArrayList<>();
            for (Indicator i : c.getIndicators()) if (i.isCorrect()) flags.add(i.getId());
            List<String> order = new ArrayList<>();
            for (TimelineEvent e : c.getTimeline()) order.add(e.getId());

            ScoreReport r = ScoringEngine.score(c, flags, order, c.getCorrectConclusion().getId());
            assertEquals(name, 100, r.getTotal());
        }
    }
}