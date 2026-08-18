package com.fourye.quest.listener;

import com.fourye.quest.notification.NotificationManager;
import com.fourye.quest.quest.Quest;
import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestProgress;
import com.fourye.quest.reward.RewardManager;
import com.fourye.quest.storage.PlayerData;
import com.fourye.quest.storage.PlayerDataCache;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

import java.util.List;
import java.util.UUID;

public abstract class QuestListener implements Listener {

    protected final QuestManager questManager;
    protected NotificationManager notificationManager;
    protected PlayerDataCache cache;
    protected RewardManager rewardManager;

    public QuestListener(QuestManager questManager) {
        this.questManager = questManager;
    }

    public void setNotificationManager(NotificationManager notificationManager) {
        this.notificationManager = notificationManager;
    }

    public void setCache(PlayerDataCache cache) {
        this.cache = cache;
    }

    public void setRewardManager(RewardManager rewardManager) {
        this.rewardManager = rewardManager;
    }

    protected void checkAndNotify(Player player) {
        if (notificationManager == null) return;
        UUID uuid = player.getUniqueId();

        List<QuestProgress> newlyCompleted = questManager.getAndClearRecentlyCompleted(uuid);
        for (QuestProgress progress : newlyCompleted) {
            notificationManager.notifyComplete(player, progress);

            if (rewardManager != null) {
                Quest quest = questManager.getQuest(progress.getQuestId());
                if (quest != null) {
                    rewardManager.giveReward(player, quest);
                    progress.setClaimed(true);
                    PlayerData data = cache.get(uuid);
                    if (data != null) {
                        data.setQuestProgress(progress);
                        data.setDirty(true);
                    }
                }
            }
        }

        if (!newlyCompleted.isEmpty() && questManager.allCompleted(uuid)) {
            notificationManager.notifyAllComplete(player);
        }
    }
}
