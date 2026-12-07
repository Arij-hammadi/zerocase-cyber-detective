package com.example.zerocase.ui.investigation;

import static org.junit.Assert.assertEquals;

import com.example.zerocase.data.model.LogEntry;
import com.google.gson.Gson;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class LogFilterTest {

    private static LogEntry log(String json) {
        return new Gson().fromJson(json, LogEntry.class);
    }

    private final List<LogEntry> logs = Arrays.asList(
            log("{\"id\":\"l1\",\"actor\":\"n.karim\",\"ip\":\"10.10.2.15\",\"action\":\"LOGOUT\",\"status\":\"OK\"}"),
            log("{\"id\":\"l2\",\"actor\":\"n.karim\",\"ip\":\"185.220.101.4\",\"action\":\"LOGIN\",\"status\":\"FAIL\"}"),
            log("{\"id\":\"l3\",\"actor\":\"svc-backup\",\"ip\":\"10.20.0.2\",\"action\":\"BACKUP_JOB\"}"));

    @Test public void emptyQueryKeepsEverything() {
        assertEquals(3, LogFilter.filter(logs, "  ").size());
    }

    @Test public void filtersByIp() {
        assertEquals(1, LogFilter.filter(logs, "185.220").size());
    }

    @Test public void isCaseInsensitive() {
        assertEquals(1, LogFilter.filter(logs, "fail").size());
    }

    @Test public void missingFieldDoesNotMatchNull() {
        // l3 has no status: it must NOT match the word "null"
        assertEquals(0, LogFilter.filter(logs, "null").size());
    }
}