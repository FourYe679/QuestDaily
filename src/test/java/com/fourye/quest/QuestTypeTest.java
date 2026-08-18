package com.fourye.quest;

import com.fourye.quest.quest.QuestType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuestTypeTest {

    @Test
    void testEnumHas16Types() {
        assertEquals(16, QuestType.values().length);
    }

    @Test
    void testDisplayName() {
        assertEquals("击杀怪物", QuestType.KILL_MOBS.getDisplayName());
        assertEquals("收集物品", QuestType.COLLECT_ITEMS.getDisplayName());
        assertEquals("钓鱼", QuestType.FISH_ITEMS.getDisplayName());
    }

    @Test
    void testFromString() {
        assertEquals(QuestType.KILL_MOBS, QuestType.fromString("KILL_MOBS"));
        assertEquals(QuestType.BREAK_BLOCKS, QuestType.fromString("BREAK_BLOCKS"));
        assertThrows(IllegalArgumentException.class, () -> QuestType.fromString("INVALID"));
    }
}
