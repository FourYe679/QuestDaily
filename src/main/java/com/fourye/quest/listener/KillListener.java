package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;

public class KillListener extends QuestListener {

    public KillListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;
        EntityType entityType = event.getEntityType();
        questManager.updateProgress(killer.getUniqueId(), QuestType.KILL_MOBS, entityType, 1);
        checkAndNotify(killer);
    }
}
