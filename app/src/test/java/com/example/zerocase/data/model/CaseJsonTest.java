package com.example.zerocase.data.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Test;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

/** Checks that every case JSON parses and is internally consistent. */
public class CaseJsonTest {

    private static final String[] CASE_FILES = {
            "case_001.json", "case_002.json", "case_003.json"
    };

    private CaseFile load(String name) throws IOException {
        File file = new File("src/main/assets/cases/" + name);
        assertTrue("Missing file: " + file.getAbsolutePath(), file.exists());
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, CaseFile.class);
        }
    }

    @Test
    public void allCasesParseAndAreConsistent() throws IOException {
        for (String name : CASE_FILES) {
            CaseFile c = load(name);
            assertNotNull(name + " parsed to null", c);
            assertNotNull(name + ": missing id", c.getId());
            assertFalse(name + ": no evidence", c.getEvidence().isEmpty());
            assertFalse(name + ": no timeline", c.getTimeline().isEmpty());

            // 1. Every flaggable id is unique
            Set<String> evidenceIds = new HashSet<>();
            Set<String> allTargets = new HashSet<>();
            for (Evidence e : c.getEvidence()) {
                evidenceIds.add(e.getId());
                assertTrue(name + ": duplicate id " + e.getId(), allTargets.add(e.getId()));
            }
            for (LogEntry l : c.getLogs()) {
                assertTrue(name + ": duplicate id " + l.getId(), allTargets.add(l.getId()));
            }
            for (Message m : c.getMessages()) {
                assertTrue(name + ": duplicate id " + m.getId(), allTargets.add(m.getId()));
            }

            // 2. Every indicator points to something that exists
            for (Indicator i : c.getIndicators()) {
                assertTrue(name + ": indicator " + i.getId() + " targets unknown id " + i.getTargetId(),
                        allTargets.contains(i.getTargetId()));
            }

            // 3. Exactly one correct conclusion
            int correct = 0;
            for (Conclusion k : c.getConclusions()) {
                if (k.isCorrect()) correct++;
            }
            assertEquals(name + ": must have exactly one correct conclusion", 1, correct);

            // 4. Board strings connect existing evidence cards
            for (BoardLink link : c.getLinks()) {
                assertTrue(name + ": link from unknown card " + link.getFrom(), evidenceIds.contains(link.getFrom()));
                assertTrue(name + ": link to unknown card " + link.getTo(), evidenceIds.contains(link.getTo()));
            }
        }
    }
}