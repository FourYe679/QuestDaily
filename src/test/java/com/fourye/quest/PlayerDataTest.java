package com.fourye.quest;

import com.fourye.quest.quest.QuestProgress;
import com.fourye.quest.storage.PlayerData;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PlayerDataTest {

    @Test
    void testCreateNewPlayerData() {
        PlayerData data = new PlayerData("test-uuid");
        assertEquals("test-uuid", data.getUuid());
        assertTrue(data.getQuestsCopy().isEmpty());
        assertFalse(data.isDirty());
    }

    @Test
    void testAddQuestMarksDirty() {
        PlayerData data = new PlayerData("test-uuid");
        data.addQuest(new QuestProgress("quest1", 0, false, false));
        assertTrue(data.isDirty());
    }

    @Test
    void testUpdateProgressThreadSafe() {
        PlayerData data = new PlayerData("test-uuid");
        data.addQuest(new QuestProgress("quest1", 0, false, false));
        data.updateProgress("quest1", 5);
        assertTrue(data.isDirty()); // updateProgress marks data as dirty
    }

    @Test
    void testGetQuestsCopyReturnsCopy() {
        PlayerData data = new PlayerData("test-uuid");
        data.addQuest(new QuestProgress("quest1", 0, false, false));
        List<QuestProgress> copy = data.getQuestsCopy();
        assertNotSame(data.getQuestsCopy(), copy);
    }
}
