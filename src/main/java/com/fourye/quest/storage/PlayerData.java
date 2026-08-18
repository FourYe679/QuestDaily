package com.fourye.quest.storage;

import com.fourye.quest.quest.QuestProgress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerData {
    private final String uuid;
    private final List<QuestProgress> quests = new ArrayList<>();
    private volatile boolean dirty = false;
    private String lastReset = "";
    private int totalCompleted = 0;
    private int totalClaimed = 0;
    private int streak = 0;
    private String lastCompleteDate = "";
    private final Object lock = new Object();

    public PlayerData(String uuid) {
        this.uuid = uuid;
    }

    public String getUuid() { return uuid; }

    public boolean isDirty() { return dirty; }

    public void setDirty(boolean dirty) { this.dirty = dirty; }

    public void clearDirty() { this.dirty = false; }

    public String getLastReset() { return lastReset; }

    public void setLastReset(String lastReset) {
        this.lastReset = lastReset;
        this.dirty = true;
    }

    public int getTotalCompleted() { return totalCompleted; }

    public void incrementTotalCompleted() {
        synchronized (lock) {
            this.totalCompleted++;
            this.dirty = true;
        }
    }

    public int getTotalClaimed() { return totalClaimed; }

    public void incrementTotalClaimed() {
        synchronized (lock) {
            this.totalClaimed++;
            this.dirty = true;
        }
    }

    public int getStreak() { return streak; }

    public void setStreak(int streak) {
        synchronized (lock) {
            this.streak = streak;
            this.dirty = true;
        }
    }

    public String getLastCompleteDate() { return lastCompleteDate; }

    public void setLastCompleteDate(String date) {
        synchronized (lock) {
            this.lastCompleteDate = date;
            this.dirty = true;
        }
    }

    public void addQuest(QuestProgress quest) {
        synchronized (lock) {
            quests.add(quest);
            this.dirty = true;
        }
    }

    public void setQuests(List<QuestProgress> newQuests) {
        synchronized (lock) {
            quests.clear();
            quests.addAll(newQuests);
            this.dirty = true;
        }
    }

    public void clearQuests() {
        synchronized (lock) {
            quests.clear();
            this.dirty = true;
        }
    }

    public List<QuestProgress> getQuestsCopy() {
        synchronized (lock) {
            return new ArrayList<>(quests);
        }
    }

    public void updateProgress(String questId, int amount) {
        synchronized (lock) {
            for (QuestProgress quest : quests) {
                if (quest.getQuestId().equals(questId)) {
                    quest.addProgress(amount);
                    this.dirty = true;
                    break;
                }
            }
        }
    }

    public void setProgress(String questId, int amount) {
        synchronized (lock) {
            for (QuestProgress quest : quests) {
                if (quest.getQuestId().equals(questId)) {
                    quest.setCurrentAmount(amount);
                    this.dirty = true;
                    break;
                }
            }
        }
    }

    public QuestProgress getQuest(String questId) {
        synchronized (lock) {
            for (QuestProgress quest : quests) {
                if (quest.getQuestId().equals(questId)) {
                    return quest;
                }
            }
            return null;
        }
    }

    public void setQuestProgress(QuestProgress updated) {
        synchronized (lock) {
            for (int i = 0; i < quests.size(); i++) {
                if (quests.get(i).getQuestId().equals(updated.getQuestId())) {
                    quests.set(i, updated);
                    this.dirty = true;
                    return;
                }
            }
        }
    }
}
