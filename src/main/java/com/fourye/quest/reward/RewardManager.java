package com.fourye.quest.reward;

import com.fourye.quest.hook.VaultHook;
import com.fourye.quest.quest.Quest;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;

public class RewardManager {

    private final VaultHook vaultHook;
    private final FileConfiguration config;

    public RewardManager(VaultHook vaultHook, FileConfiguration config) {
        this.vaultHook = vaultHook;
        this.config = config;
    }

    public void giveReward(Player player, Quest quest) {
        if (quest.rewardMoney() > 0 && vaultHook.isEnabled()) {
            vaultHook.deposit(player, quest.rewardMoney());
        }

        if (quest.rewardExp() > 0) {
            player.giveExp(quest.rewardExp());
            if (config.getBoolean("reward.play-effect-on-reward", true)) {
                player.spawnParticle(Particle.EXPLOSION, player.getLocation(), 10);
            }
        }

        if (quest.rewardItems() != null) {
            boolean dropOnFull = config.getBoolean("reward.drop-on-full-inv", true);
            for (ItemStack item : quest.rewardItems()) {
                HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item);
                if (dropOnFull) {
                    for (ItemStack drop : leftover.values()) {
                        player.getWorld().dropItemNaturally(player.getLocation(), drop);
                    }
                }
            }
        }

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
    }

    public void giveAllRewards(Player player, List<Quest> quests) {
        for (Quest quest : quests) {
            giveReward(player, quest);
        }
    }
}
