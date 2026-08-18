package com.fourye.quest.quest;

public class QuestProgress {
    private final String questId;
    private int currentAmount;
    private boolean completed;
    private boolean claimed;

    public QuestProgress(String questId, int currentAmount, boolean completed, boolean claimed) {
        this.questId = questId;
        this.currentAmount = currentAmount;
        this.completed = completed;
        this.claimed = claimed;
    }

    public String getQuestId() { return questId; }

    public int getCurrentAmount() { return currentAmount; }

    public void setCurrentAmount(int amount) {
        this.currentAmount = Math.max(0, amount);
    }

    public void addProgress(int amount) {
        this.currentAmount += amount;
    }

    public boolean isCompleted() { return completed; }

    public void setCompleted(boolean completed) { this.completed = completed; }

    public boolean isClaimed() { return claimed; }

    public void setClaimed(boolean claimed) { this.claimed = claimed; }
}
