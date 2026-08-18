package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public class BreakListener extends QuestListener {

    public BreakListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Material blockType = event.getBlock().getType();

        questManager.updateProgress(player.getUniqueId(), QuestType.BREAK_BLOCKS, blockType, 1);

        ItemStack tool = player.getInventory().getItemInMainHand();
        Collection<ItemStack> drops = event.getBlock().getDrops(tool);
        for (ItemStack drop : drops) {
            if (drop.getType() != blockType) {
                questManager.updateProgress(player.getUniqueId(), QuestType.BREAK_BLOCKS,
                    drop.getType(), drop.getAmount());
            }
        }

        checkAndNotify(player);
    }
}
