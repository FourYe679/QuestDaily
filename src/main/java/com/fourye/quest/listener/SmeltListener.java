package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.FurnaceExtractEvent;

public class SmeltListener extends QuestListener {

    public SmeltListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onFurnaceExtract(FurnaceExtractEvent event) {
        Player player = event.getPlayer();
        Material material = event.getItemType();
        int amount = event.getItemAmount();
        questManager.updateProgress(player.getUniqueId(), QuestType.SMELT_ITEMS, material, amount);
        checkAndNotify(player);
    }
}
