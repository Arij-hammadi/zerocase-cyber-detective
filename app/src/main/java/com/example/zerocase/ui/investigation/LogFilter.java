package com.example.zerocase.ui.investigation;

import com.example.zerocase.data.model.LogEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Pure-Java log search: case-insensitive match on every column. Unit-testable. */
public final class LogFilter {

    private LogFilter() { }

    public static List<LogEntry> filter(List<LogEntry> logs, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<LogEntry> result = new ArrayList<>();
        for (LogEntry l : logs) {
            if (q.isEmpty() || searchableText(l).contains(q)) result.add(l);
        }
        return result;
    }

    private static String searchableText(LogEntry l) {
        return (nz(l.getTimestamp()) + " " + nz(l.getActor()) + " " + nz(l.getIp()) + " "
                + nz(l.getAction()) + " " + nz(l.getStatus()) + " " + nz(l.getDetail()))
                .toLowerCase(Locale.ROOT);
    }

    /** A missing field must not match the query "null". */
    private static String nz(String s) {
        return s == null ? "" : s;
    }
}