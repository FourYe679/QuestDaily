package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityTameEvent;

public class TameListener extends QuestListener {

    public TameListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onTame(EntityTameEvent event) {
        if (!(event.getOwner() instanceof Player player)) return;
        EntityType entityType = event.getEntityType();
        questManager.updateProgress(player.getUniqueId(), QuestType.TAME_ANIMALS, entityType, 1);
        checkAndNotify(player);
    }
}
