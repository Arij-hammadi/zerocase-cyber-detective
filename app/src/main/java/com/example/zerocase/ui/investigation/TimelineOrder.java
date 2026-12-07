package com.example.zerocase.ui.investigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Pure-Java helper: shuffles the timeline so it never starts in the correct order. */
public final class TimelineOrder {

    private TimelineOrder() { }

    /**
     * Returns a shuffled COPY that is guaranteed to differ from the original order
     * (for 2+ items). The original list is never modified.
     */
    public static <T> List<T> shuffledDifferent(List<T> items, Random random) {
        List<T> copy = new ArrayList<>(items);
        if (copy.size() < 2) return copy;
        for (int attempt = 0; attempt < 10; attempt++) {
            Collections.shuffle(copy, random);
            if (!copy.equals(items)) return copy;
        }
        // Extremely unlikely fallback: reversing distinct items always changes the order
        Collections.reverse(copy);
        return copy;
    }
}