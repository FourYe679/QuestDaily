package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerItemConsumeEvent;

public class EatListener extends QuestListener {

    public EatListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        Material material = event.getItem().getType();
        questManager.updateProgress(player.getUniqueId(), QuestType.EAT_FOOD, material, 1);
        checkAndNotify(player);
    }
}
