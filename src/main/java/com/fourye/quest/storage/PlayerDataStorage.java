package com.fourye.quest.storage;

import com.fourye.quest.quest.QuestProgress;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PlayerDataStorage {

    private final File dataFolder;

    public PlayerDataStorage(File pluginDataFolder) {
        this.dataFolder = new File(pluginDataFolder, "playerdata");
        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public PlayerData load(UUID uuid) {
        File file = new File(dataFolder, uuid + ".yml");
        if (!file.exists()) {
            return new PlayerData(uuid.toString());
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        PlayerData data = new PlayerData(uuid.toString());

        data.setLastReset(yaml.getString("last-reset", ""));
        data.clearDirty();

        ConfigurationSection statsSection = yaml.getConfigurationSection("stats");
        if (statsSection != null) {
            data.setStreak(statsSection.getInt("streak", 0));
            data.setLastCompleteDate(statsSection.getString("last-complete-date", ""));
        }

        ConfigurationSection questsSection = yaml.getConfigurationSection("quests");
        if (questsSection != null) {
            for (String key : questsSection.getKeys(false)) {
                ConfigurationSection questSection = questsSection.getConfigurationSection(key);
                if (questSection != null) {
                    QuestProgress progress = new QuestProgress(
                        questSection.getString("quest-id", ""),
                        questSection.getInt("current", 0),
                        questSection.getBoolean("completed", false),
                        questSection.getBoolean("claimed", false)
                    );
                    data.addQuest(progress);
                }
            }
        }

        data.clearDirty();
        return data;
    }

    public void save(UUID uuid, PlayerData data) {
        File file = new File(dataFolder, uuid + ".yml");
        YamlConfiguration yaml = new YamlConfiguration();

        yaml.set("uuid", data.getUuid());
        yaml.set("last-reset", data.getLastReset());

        List<QuestProgress> quests = data.getQuestsCopy();
        for (int i = 0; i < quests.size(); i++) {
            QuestProgress progress = quests.get(i);
            String path = "quests.q" + i;
            yaml.set(path + ".quest-id", progress.getQuestId());
            yaml.set(path + ".current", progress.getCurrentAmount());
            yaml.set(path + ".completed", progress.isCompleted());
            yaml.set(path + ".claimed", progress.isClaimed());
        }

        yaml.set("stats.total-completed", data.getTotalCompleted());
        yaml.set("stats.total-claimed", data.getTotalClaimed());
        yaml.set("stats.streak", data.getStreak());
        yaml.set("stats.last-complete-date", data.getLastCompleteDate());

        try {
            yaml.save(file);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save player data: " + uuid, e);
        }
    }
}
