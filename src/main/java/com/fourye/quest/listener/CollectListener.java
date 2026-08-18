package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CollectListener extends QuestListener {

    public CollectListener(QuestManager questManager) {
        super(questManager);
    }

    public void checkInventory(Player player, Material targetMaterial) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == targetMaterial) {
                count += item.getAmount();
            }
        }
        questManager.updateProgress(player.getUniqueId(), QuestType.COLLECT_ITEMS, targetMaterial, count);
        checkAndNotify(player);
    }
}
