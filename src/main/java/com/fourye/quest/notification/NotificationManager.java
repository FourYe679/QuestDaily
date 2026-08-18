package com.fourye.quest.notification;

import com.fourye.quest.quest.Quest;
import com.fourye.quest.quest.QuestLoader;
import com.fourye.quest.quest.QuestProgress;
import com.fourye.quest.util.MessageUtil;
import com.fourye.quest.util.TextCenterUtil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.*;

public class NotificationManager {

    private final QuestLoader questLoader;
    private final FileConfiguration lang;
    private final FileConfiguration config;

    public NotificationManager(QuestLoader questLoader, FileConfiguration lang, FileConfiguration config) {
        this.questLoader = questLoader;
        this.lang = lang;
        this.config = config;
    }

    private Map<String, String> buildPlaceholders(QuestProgress progress, Quest quest) {
        Map<String, String> ph = new HashMap<>();
        ph.put("quest_name", quest != null ? quest.displayName() : progress.getQuestId());
        ph.put("current", String.valueOf(progress.getCurrentAmount()));
        ph.put("required", String.valueOf(quest != null ? quest.requiredAmount() : 0));
        ph.put("reward_money", String.valueOf(quest != null ? quest.rewardMoney() : 0));
        ph.put("reward_exp", String.valueOf(quest != null ? quest.rewardExp() : 0));
        ph.put("reward_items", quest != null ? quest.getItemRewardsSummary() : "");
        ph.put("quest_type", quest != null ? quest.type().getDisplayName() : "");
        ph.put("target", getTargetDisplay(quest));
        ph.put("description", quest != null ? quest.description() : "");
        ph.put("progress_bar", "");
        return ph;
    }

    private String getTargetDisplay(Quest quest) {
        if (quest == null) return "";
        if (quest.targetEntity() != null) return quest.targetEntity().name();
        if (quest.targetItem() != null) return quest.targetItem().name();
        return "";
    }

    public void notifyAccept(Player player, QuestProgress progress) {
        Quest quest = questLoader.getQuestById(progress.getQuestId());
        if (quest == null) return;

        sendBorderedChat(player, lang.getStringList("quest-accept.chat"),
            buildPlaceholders(progress, quest));
        sendTitle(player, "quest-accept", buildPlaceholders(progress, quest));
        playSound(player, "quest-accept");
    }

    public void notifyComplete(Player player, QuestProgress progress) {
        Quest quest = questLoader.getQuestById(progress.getQuestId());
        if (quest == null) return;

        sendBorderedChat(player, lang.getStringList("quest-complete.chat"),
            buildPlaceholders(progress, quest));
        sendTitle(player, "quest-complete", buildPlaceholders(progress, quest));
        playSound(player, "quest-complete");
    }

    public void notifyAllComplete(Player player) {
        sendBorderedChat(player, lang.getStringList("quest-all-complete.chat"), Map.of());
        sendTitle(player, "quest-all-complete", Map.of());
        playSound(player, "quest-all-complete");
    }

    private void sendBorderedChat(Player player, List<String> lines, Map<String, String> placeholders) {
        for (String line : lines) {
            String replaced = MessageUtil.replacePlaceholders(line, placeholders);
            String centered = TextCenterUtil.center(replaced);
            player.sendMessage(MessageUtil.colorize(centered));
        }
    }

    private void sendTitle(Player player, String section, Map<String, String> placeholders) {
        if (!config.getBoolean("title.enabled", true)) return;
        String main = MessageUtil.colorize(
            MessageUtil.replacePlaceholders(lang.getString(section + ".title.main", ""), placeholders));
        String sub = MessageUtil.colorize(
            MessageUtil.replacePlaceholders(lang.getString(section + ".title.sub", ""), placeholders));

        int fadeIn = config.getInt("title.fade-in", 10);
        int stay = config.getInt("title.stay", 60);
        int fadeOut = config.getInt("title.fade-out", 10);

        player.sendTitle(main, sub, fadeIn, stay, fadeOut);
    }

    private void playSound(Player player, String section) {
        String soundName = lang.getString(section + ".sound");
        if (soundName != null && !soundName.isEmpty()) {
            try {
                Sound sound = Sound.valueOf(soundName);
                player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void removePlayer(UUID uuid) {
    }

    public void removeAll() {
    }
}
