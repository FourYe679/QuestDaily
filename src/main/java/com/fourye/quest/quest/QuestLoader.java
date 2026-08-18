package com.fourye.quest.quest;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class QuestLoader {

    private final CopyOnWriteArrayList<Quest> questPool = new CopyOnWriteArrayList<>();
    private final File questsFolder;
    private final Plugin plugin;

    public QuestLoader(File pluginDataFolder, Plugin plugin) {
        this.questsFolder = new File(pluginDataFolder, "quests");
        this.plugin = plugin;
    }

    public void loadAll() {
        questPool.clear();
        extractQuestsToDisk();
        loadFromJar();
        loadFromDisk();
    }

    private void extractQuestsToDisk() {
        if (!questsFolder.exists()) {
            questsFolder.mkdirs();
        }

        try (InputStream manifest = plugin.getResource("quests/_manifest.txt")) {
            if (manifest == null) return;
            BufferedReader reader = new BufferedReader(new InputStreamReader(manifest, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                File target = new File(questsFolder, line);
                if (!target.exists()) {
                    plugin.saveResource("quests/" + line, false);
                }
            }
        } catch (Exception e) {
            System.err.println("[QuestDaily] Failed to extract quests to disk: " + e.getMessage());
        }
    }

    private void loadFromJar() {
        try (InputStream manifest = plugin.getResource("quests/_manifest.txt")) {
            if (manifest == null) return;
            BufferedReader reader = new BufferedReader(new InputStreamReader(manifest, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                try (InputStream is = plugin.getResource("quests/" + line)) {
                    if (is != null) {
                        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(
                            new InputStreamReader(is, StandardCharsets.UTF_8));
                        Quest quest = loadQuestFromYaml(yaml);
                        if (quest != null) questPool.add(quest);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[QuestDaily] Failed to load quest manifest: " + e.getMessage());
        }
    }

    private void loadFromDisk() {
        if (!questsFolder.exists()) return;
        File[] files = questsFolder.listFiles((dir, name) -> name.endsWith(".yml") && !name.startsWith("_"));
        if (files == null) return;

        for (File file : files) {
            try {
                YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
                Quest quest = loadQuestFromYaml(yaml);
                if (quest != null) {
                    questPool.removeIf(q -> q.id().equals(quest.id()));
                    questPool.add(quest);
                }
            } catch (Exception e) {
                System.err.println("[QuestDaily] Failed to load quest: " + file.getName() + " - " + e.getMessage());
            }
        }
    }

    private Quest loadQuestFromYaml(YamlConfiguration yaml) {
        String id = yaml.getString("id");
        if (id == null) return null;
        String displayName = yaml.getString("display-name", id);
        String description = yaml.getString("description", "");
        QuestType type = QuestType.fromString(yaml.getString("type", "KILL_MOBS"));
        int requiredAmount = yaml.getInt("required-amount", 1);
        double weight = yaml.getDouble("weight", 10.0);

        Material targetItem = null;
        if (yaml.contains("target-item")) {
            targetItem = parseMaterial(yaml.getString("target-item"));
        }

        org.bukkit.entity.EntityType targetEntity = null;
        if (yaml.contains("target-entity")) {
            targetEntity = parseEntityType(yaml.getString("target-entity"));
        }

        Material guiMaterial = null;
        if (yaml.contains("gui-material")) {
            guiMaterial = parseMaterial(yaml.getString("gui-material"));
        }

        String headTexture = yaml.getString("head-texture", null);

        String targetWorld = yaml.getString("target-location.world", "world");
        double targetX = yaml.getDouble("target-location.x", 0);
        double targetY = yaml.getDouble("target-location.y", 64);
        double targetZ = yaml.getDouble("target-location.z", 0);
        double targetRadius = yaml.getDouble("target-location.radius", 10);

        double rewardMoney = yaml.getDouble("rewards.money", 0);
        int rewardExp = yaml.getInt("rewards.exp", 0);
        List<ItemStack> rewardItems = new ArrayList<>();

        ConfigurationSection itemsSection = yaml.getConfigurationSection("rewards.items");
        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
                if (itemSection != null) {
                    rewardItems.add(deserializeItem(itemSection));
                }
            }
        }

        return new Quest(id, displayName, description, type, requiredAmount,
            targetItem, targetEntity, targetWorld, targetX, targetY, targetZ,
            targetRadius, weight, rewardMoney, rewardExp, rewardItems, guiMaterial, headTexture);
    }

    private Material parseMaterial(String name) {
        if (name == null) return null;
        Material mat = Material.matchMaterial(name);
        if (mat == null) {
            mat = Material.matchMaterial(name.toUpperCase());
        }
        if (mat == null) {
            throw new IllegalArgumentException("Unknown material: " + name + " (支持大小写)");
        }
        return mat;
    }

    private org.bukkit.entity.EntityType parseEntityType(String name) {
        if (name == null) return null;
        try {
            return org.bukkit.entity.EntityType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown entity type: " + name + " (支持大小写)");
        }
    }

    private ItemStack deserializeItem(ConfigurationSection section) {
        Material material = parseMaterial(section.getString("material", "STONE"));
        int amount = section.getInt("amount", 1);
        ItemStack item = new ItemStack(material, amount);

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (section.contains("name")) {
                meta.setDisplayName(org.bukkit.ChatColor.translateAlternateColorCodes(
                    '&', section.getString("name")));
            }
            if (section.contains("lore")) {
                List<String> lore = new ArrayList<>();
                for (String line : section.getStringList("lore")) {
                    lore.add(org.bukkit.ChatColor.translateAlternateColorCodes('&', line));
                }
                meta.setLore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public List<Quest> getQuestPool() {
        return new ArrayList<>(questPool);
    }

    public Quest getQuestById(String id) {
        for (Quest quest : questPool) {
            if (quest.id().equals(id)) {
                return quest;
            }
        }
        return null;
    }
}
