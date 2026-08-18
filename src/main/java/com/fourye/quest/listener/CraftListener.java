package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.CraftItemEvent;

public class CraftListener extends QuestListener {

    public CraftListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        Material material = event.getRecipe().getResult().getType();
        int amount = event.getRecipe().getResult().getAmount();
        questManager.updateProgress(player.getUniqueId(), QuestType.CRAFT_ITEMS, material, amount);
        checkAndNotify(player);
    }
}
