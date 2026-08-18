package com.fourye.quest;

import com.fourye.quest.util.ProgressBarUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProgressBarUtilTest {

    @Test
    void testEmptyProgressBar() {
        String bar = ProgressBarUtil.render(0, 10, 20);
        assertTrue(bar.contains("░"));
        assertFalse(bar.contains("█"));
        assertTrue(bar.contains("0/10"));
    }

    @Test
    void testHalfProgressBar() {
        String bar = ProgressBarUtil.render(5, 10, 20);
        long filledCount = bar.chars().filter(c -> c == '█').count();
        long emptyCount = bar.chars().filter(c -> c == '░').count();
        assertEquals(10, filledCount);
        assertEquals(10, emptyCount);
        assertTrue(bar.contains("5/10"));
    }

    @Test
    void testFullProgressBar() {
        String bar = ProgressBarUtil.render(10, 10, 20);
        assertFalse(bar.contains("░"));
        assertTrue(bar.contains("10/10"));
    }

    @Test
    void testZeroDivision() {
        String bar = ProgressBarUtil.render(0, 0, 20);
        assertNotNull(bar);
    }

    @Test
    void testOverComplete() {
        String bar = ProgressBarUtil.render(15, 10, 20);
        long filledCount = bar.chars().filter(c -> c == '█').count();
        assertEquals(20, filledCount);
    }
}
