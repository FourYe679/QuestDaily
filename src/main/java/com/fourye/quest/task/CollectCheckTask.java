package com.fourye.quest.task;

import com.fourye.quest.listener.CollectListener;
import com.fourye.quest.quest.QuestLoader;
import com.fourye.quest.quest.QuestType;
import com.fourye.quest.storage.PlayerDataCache;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class CollectCheckTask extends BukkitRunnable {

    private final QuestLoader questLoader;
    private final PlayerDataCache cache;
    private final CollectListener collectListener;

    public CollectCheckTask(QuestLoader questLoader, PlayerDataCache cache,
                            CollectListener collectListener) {
        this.questLoader = questLoader;
        this.cache = cache;
        this.collectListener = collectListener;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            var data = cache.get(player.getUniqueId());
            if (data == null) continue;
            var quests = data.getQuestsCopy();
            for (var progress : quests) {
                if (progress.isCompleted()) continue;
                var quest = questLoader.getQuestById(progress.getQuestId());
                if (quest == null || quest.type() != QuestType.COLLECT_ITEMS) continue;
                if (quest.targetItem() == null) continue;
                collectListener.checkInventory(player, quest.targetItem());
            }
        }
    }
}
