package com.fourye.quest.quest;

import com.fourye.quest.storage.PlayerData;
import com.fourye.quest.storage.PlayerDataCache;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class QuestManager {

    private final QuestLoader questLoader;
    private final PlayerDataCache cache;
    private final Map<UUID, List<QuestProgress>> recentlyCompleted = new ConcurrentHashMap<>();

    public QuestManager(QuestLoader questLoader, PlayerDataCache cache) {
        this.questLoader = questLoader;
        this.cache = cache;
    }

    public boolean acceptQuest(UUID playerUuid, String questId) {
        PlayerData data = cache.getOrLoad(playerUuid);
        if (data.getQuest(questId) != null) {
            return false;
        }
        Quest quest = questLoader.getQuestById(questId);
        if (quest == null) {
            return false;
        }
        data.addQuest(new QuestProgress(questId, 0, false, false));
        return true;
    }

    public void resetDailyQuests(UUID playerUuid) {
        PlayerData data = cache.getOrLoad(playerUuid);
        data.clearQuests();
        data.setLastReset(LocalDate.now().toString());
    }

    public void updateProgress(UUID playerUuid, QuestType type, Object target, int amount) {
        PlayerData data = cache.get(playerUuid);
        if (data == null) return;

        List<QuestProgress> completed = recentlyCompleted.computeIfAbsent(playerUuid, k -> new ArrayList<>());
        List<QuestProgress> quests = data.getQuestsCopy();
        for (QuestProgress progress : quests) {
            if (progress.isCompleted()) continue;

            Quest template = questLoader.getQuestById(progress.getQuestId());
            if (template == null || template.type() != type) continue;

            if (matchesTarget(template, target)) {
                if (type == QuestType.COLLECT_ITEMS) {
                    progress.setCurrentAmount(amount);
                } else {
                    progress.addProgress(amount);
                }

                if (progress.getCurrentAmount() >= template.requiredAmount()) {
                    progress.setCompleted(true);
                    data.setQuestProgress(progress);
                    data.incrementTotalCompleted();
                    completed.add(progress);
                } else {
                    data.setQuestProgress(progress);
                }
            }
        }
    }

    public List<QuestProgress> getAndClearRecentlyCompleted(UUID uuid) {
        List<QuestProgress> result = recentlyCompleted.remove(uuid);
        return result != null ? result : Collections.emptyList();
    }

    private boolean matchesTarget(Quest quest, Object target) {
        if (target instanceof org.bukkit.entity.EntityType entityType) {
            return quest.targetEntity() == null || quest.targetEntity() == entityType;
        }
        if (target instanceof org.bukkit.Material material) {
            return quest.targetItem() == null || quest.targetItem() == material;
        }
        return target == null;
    }

    public List<QuestProgress> getPlayerQuests(UUID playerUuid) {
        PlayerData data = cache.get(playerUuid);
        return data != null ? data.getQuestsCopy() : Collections.emptyList();
    }

    public boolean allCompleted(UUID playerUuid) {
        List<Quest> allQuests = questLoader.getQuestPool();
        if (allQuests.isEmpty()) return false;

        List<QuestProgress> playerQuests = getPlayerQuests(playerUuid);
        if (playerQuests.size() < allQuests.size()) return false;

        for (QuestProgress q : playerQuests) {
            if (!q.isCompleted()) return false;
        }
        return true;
    }

    public int getCompletedCount(UUID playerUuid) {
        int count = 0;
        for (QuestProgress q : getPlayerQuests(playerUuid)) {
            if (q.isCompleted()) count++;
        }
        return count;
    }

    public int getClaimedCount(UUID playerUuid) {
        int count = 0;
        for (QuestProgress q : getPlayerQuests(playerUuid)) {
            if (q.isClaimed()) count++;
        }
        return count;
    }

    public int getAcceptedCount(UUID playerUuid) {
        return getPlayerQuests(playerUuid).size();
    }

    public QuestProgress getQuestProgress(UUID playerUuid, String questId) {
        PlayerData data = cache.get(playerUuid);
        return data != null ? data.getQuest(questId) : null;
    }

    public Quest getQuest(String questId) {
        return questLoader.getQuestById(questId);
    }
}
