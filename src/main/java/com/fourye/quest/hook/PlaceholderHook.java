package com.fourye.quest.hook;

import com.fourye.quest.quest.QuestManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;

public class PlaceholderHook extends PlaceholderExpansion {

    private final QuestManager questManager;

    public PlaceholderHook(QuestManager questManager) {
        this.questManager = questManager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "questdaily";
    }

    @Override
    public @NotNull String getAuthor() {
        return "FourYe";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) return "";

        return switch (params.toLowerCase()) {
            case "total" -> String.valueOf(questManager.getPlayerQuests(player.getUniqueId()).size());
            case "completed" -> String.valueOf(questManager.getCompletedCount(player.getUniqueId()));
            case "uncompleted" -> String.valueOf(
                questManager.getPlayerQuests(player.getUniqueId()).size()
                - questManager.getCompletedCount(player.getUniqueId()));
            case "claimed" -> String.valueOf(questManager.getClaimedCount(player.getUniqueId()));
            default -> null;
        };
    }
}
