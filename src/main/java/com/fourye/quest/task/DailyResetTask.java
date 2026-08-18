package com.fourye.quest.task;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.storage.PlayerDataCache;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

import java.time.LocalDate;
import java.util.UUID;

public class DailyResetTask extends BukkitRunnable {

    private final QuestManager questManager;
    private final PlayerDataCache cache;
    private LocalDate lastCheckDate;

    public DailyResetTask(QuestManager questManager, PlayerDataCache cache) {
        this.questManager = questManager;
        this.cache = cache;
        this.lastCheckDate = LocalDate.now();
    }

    @Override
    public void run() {
        LocalDate today = LocalDate.now();
        if (today.equals(lastCheckDate)) return;

        for (String uuidStr : cache.getCache().keySet()) {
            var player = Bukkit.getPlayer(UUID.fromString(uuidStr));
            if (player != null) {
                questManager.resetDailyQuests(UUID.fromString(uuidStr));
                player.sendMessage("§6[任务] §a新一天的任务已刷新！请打开任务面板接取任务。");
            }
        }
        lastCheckDate = today;
    }
}
