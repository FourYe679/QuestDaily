package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.inventory.ItemStack;

public class FishListener extends QuestListener {

    public FishListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        Player player = event.getPlayer();
        if (!(event.getCaught() instanceof Item caughtItem)) return;
        ItemStack caught = caughtItem.getItemStack();
        Material material = caught.getType();
        questManager.updateProgress(player.getUniqueId(), QuestType.FISH_ITEMS, material, 1);
        checkAndNotify(player);
    }
}
