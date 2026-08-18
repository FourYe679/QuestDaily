package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerMoveEvent;

public class ReachListener extends QuestListener {

    public ReachListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
            && event.getFrom().getBlockY() == event.getTo().getBlockY()
            && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }
        Player player = event.getPlayer();
        questManager.updateProgress(player.getUniqueId(), QuestType.REACH_LOCATION, null, 1);
        checkAndNotify(player);
    }
}
