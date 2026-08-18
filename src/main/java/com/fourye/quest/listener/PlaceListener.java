package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;

public class PlaceListener extends QuestListener {

    public PlaceListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Material material = event.getBlockPlaced().getType();
        questManager.updateProgress(player.getUniqueId(), QuestType.PLACE_BLOCKS, material, 1);
        checkAndNotify(player);
    }
}
