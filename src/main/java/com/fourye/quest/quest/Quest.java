package com.fourye.quest.quest;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import java.util.List;

public record Quest(
    String id,
    String displayName,
    String description,
    QuestType type,
    int requiredAmount,
    Material targetItem,
    EntityType targetEntity,
    String targetWorld,
    double targetX,
    double targetY,
    double targetZ,
    double targetRadius,
    double weight,
    double rewardMoney,
    int rewardExp,
    List<ItemStack> rewardItems,
    Material guiMaterial,
    String headTexture
) {
    public boolean matchesEntity(EntityType type) {
        return this.type == QuestType.KILL_MOBS && this.targetEntity == type;
    }

    public boolean matchesItem(Material material) {
        return this.targetItem == material;
    }

    public String getRewardSummary() {
        StringBuilder sb = new StringBuilder();
        if (rewardMoney > 0) sb.append(rewardMoney).append("金币");
        if (rewardExp > 0) {
            if (!sb.isEmpty()) sb.append(" + ");
            sb.append(rewardExp).append("经验");
        }
        if (rewardItems != null && !rewardItems.isEmpty()) {
            if (!sb.isEmpty()) sb.append(" + ");
            for (int i = 0; i < rewardItems.size(); i++) {
                ItemStack item = rewardItems.get(i);
                sb.append(item.getType().name()).append("x").append(item.getAmount());
                if (i < rewardItems.size() - 1) sb.append(" + ");
            }
        }
        return sb.toString();
    }

    public String getItemRewardsSummary() {
        if (rewardItems == null || rewardItems.isEmpty()) return "无";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rewardItems.size(); i++) {
            ItemStack item = rewardItems.get(i);
            sb.append(item.getType().name()).append("x").append(item.getAmount());
            if (i < rewardItems.size() - 1) sb.append(" + ");
        }
        return sb.toString();
    }
}
