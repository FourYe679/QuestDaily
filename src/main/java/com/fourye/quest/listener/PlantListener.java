package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

public class PlantListener extends QuestListener {

    public PlantListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null) return;

        Player player = event.getPlayer();
        Material blockType = clickedBlock.getType();
        Material itemType = event.getMaterial();

        boolean isHoe = itemType.name().endsWith("_HOE");
        boolean isSeed = isSeedMaterial(itemType);
        boolean isFarmlandBlock = blockType == Material.FARMLAND;
        boolean isTillable = blockType == Material.DIRT || blockType == Material.GRASS_BLOCK
            || blockType == Material.COARSE_DIRT || blockType == Material.ROOTED_DIRT;

        if ((isHoe && isTillable) || (isSeed && isFarmlandBlock)) {
            questManager.updateProgress(player.getUniqueId(), QuestType.PLANT_CROPS, null, 1);
            checkAndNotify(player);
        }
    }

    private boolean isSeedMaterial(Material material) {
        return switch (material) {
            case WHEAT_SEEDS, BEETROOT_SEEDS, MELON_SEEDS, PUMPKIN_SEEDS,
                 TORCHFLOWER_SEEDS, PITCHER_POD, CARROT, POTATO,
                 NETHER_WART, SUGAR_CANE, GLOW_BERRIES, SWEET_BERRIES -> true;
            default -> false;
        };
    }
}
