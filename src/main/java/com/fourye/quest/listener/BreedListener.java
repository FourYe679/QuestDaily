package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityBreedEvent;

public class BreedListener extends QuestListener {

    public BreedListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onBreed(EntityBreedEvent event) {
        EntityType entityType = event.getEntityType();
        if (event.getBreeder() instanceof Player player) {
            questManager.updateProgress(player.getUniqueId(), QuestType.BREED_ANIMALS, entityType, 1);
            checkAndNotify(player);
        }
    }
}
