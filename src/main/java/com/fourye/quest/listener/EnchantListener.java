package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.enchantment.EnchantItemEvent;

public class EnchantListener extends QuestListener {

    public EnchantListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onEnchant(EnchantItemEvent event) {
        Player player = event.getEnchanter();
        questManager.updateProgress(player.getUniqueId(), QuestType.ENCHANT_ITEMS, null, 1);
        checkAndNotify(player);
    }
}
