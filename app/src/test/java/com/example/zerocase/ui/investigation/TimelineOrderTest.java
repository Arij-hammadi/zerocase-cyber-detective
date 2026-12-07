package com.example.zerocase.ui.investigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TimelineOrderTest {

    @Test public void neverReturnsTheCorrectOrder() {
        for (int size = 2; size <= 6; size++) {
            List<Integer> correct = new ArrayList<>();
            for (int i = 0; i < size; i++) correct.add(i);

            for (long seed = 0; seed < 50; seed++) {
                List<Integer> shuffled = TimelineOrder.shuffledDifferent(correct, new Random(seed));
                assertEquals(size, shuffled.size());
                assertTrue(shuffled.containsAll(correct));
                assertNotEquals("size " + size + ", seed " + seed, correct, shuffled);
            }
        }
    }

    @Test public void doesNotModifyTheOriginal() {
        List<Integer> correct = new ArrayList<>();
        correct.add(1); correct.add(2); correct.add(3);
        TimelineOrder.shuffledDifferent(correct, new Random(42));
        assertEquals("[1, 2, 3]", correct.toString());
    }
}