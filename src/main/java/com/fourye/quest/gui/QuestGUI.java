package com.fourye.quest.gui;

import com.fourye.quest.notification.NotificationManager;
import com.fourye.quest.quest.*;
import com.fourye.quest.storage.PlayerDataCache;
import com.fourye.quest.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.net.URL;
import java.util.*;

public class QuestGUI {

    private final QuestManager questManager;
    private final QuestLoader questLoader;
    private final PlayerDataCache cache;
    private final FileConfiguration guiConfig;
    private final FileConfiguration lang;
    private final FileConfiguration config;
    private final NotificationManager notificationManager;
    private final Map<UUID, Integer> playerPages = new HashMap<>();
    private final Map<UUID, Inventory> openGUIs = new HashMap<>();

    public QuestGUI(QuestManager questManager, QuestLoader questLoader,
                    PlayerDataCache cache,
                    FileConfiguration guiConfig, FileConfiguration lang,
                    FileConfiguration config,
                    NotificationManager notificationManager) {
        this.questManager = questManager;
        this.questLoader = questLoader;
        this.cache = cache;
        this.guiConfig = guiConfig;
        this.lang = lang;
        this.config = config;
        this.notificationManager = notificationManager;
    }

    public void open(Player player) {
        int page = playerPages.getOrDefault(player.getUniqueId(), 0);
        open(player, page);
    }

    public void open(Player player, int page) {
        int size = guiConfig.getInt("size", 54);
        String title = MessageUtil.colorize(guiConfig.getString("title", "&8&l每日任务"));
        Inventory inv = Bukkit.createInventory(null, size, title);

        if (guiConfig.getBoolean("filler.enabled", true)) {
            Material fillerMaterial = Material.matchMaterial(
                guiConfig.getString("filler.material", "GRAY_STAINED_GLASS_PANE"));
            if (fillerMaterial == null) fillerMaterial = Material.GRAY_STAINED_GLASS_PANE;
            String fillerName = guiConfig.getString("filler.name", " ");
            ItemStack filler = createItem(fillerMaterial, fillerName, List.of());
            for (int i = 0; i < size; i++) {
                inv.setItem(i, filler);
            }
        }

        List<Integer> questSlots = guiConfig.getIntegerList("quest-slots");
        if (questSlots.isEmpty()) {
            questSlots = List.of(10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43);
        }

        List<Quest> allQuests = getSortedQuests();
        int questsPerPage = questSlots.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) allQuests.size() / questsPerPage));

        if (page < 0) page = 0;
        if (page >= totalPages) page = totalPages - 1;
        playerPages.put(player.getUniqueId(), page);

        int startIndex = page * questsPerPage;
        int endIndex = Math.min(startIndex + questsPerPage, allQuests.size());

        Map<String, QuestProgress> playerQuests = new HashMap<>();
        for (QuestProgress qp : questManager.getPlayerQuests(player.getUniqueId())) {
            playerQuests.put(qp.getQuestId(), qp);
        }

        for (int i = startIndex, slotIdx = 0; i < endIndex && slotIdx < questSlots.size(); i++, slotIdx++) {
            Quest quest = allQuests.get(i);
            QuestProgress progress = playerQuests.get(quest.id());
            inv.setItem(questSlots.get(slotIdx), createQuestItem(quest, progress));
        }

        Map<String, String> infoPh = buildInfoPlaceholders(player);
        infoPh.put("page", String.valueOf(page + 1));
        infoPh.put("max_page", String.valueOf(totalPages));

        renderButtons(inv, player, infoPh, page, totalPages);

        player.openInventory(inv);
        openGUIs.put(player.getUniqueId(), inv);
    }

    private void renderButtons(Inventory inv, Player player, Map<String, String> ph, int page, int totalPages) {
        ConfigurationSection buttons = guiConfig.getConfigurationSection("buttons");
        if (buttons == null) return;

        for (String key : buttons.getKeys(false)) {
            ConfigurationSection btn = buttons.getConfigurationSection(key);
            if (btn == null || !btn.getBoolean("enabled", true)) continue;
            int slot = btn.getInt("slot", 0);

            ItemStack item = createButtonItem(btn, ph);

            if (key.equals("prev-page") && page == 0) {
                continue;
            }
            if (key.equals("next-page") && page >= totalPages - 1) {
                continue;
            }

            inv.setItem(slot, item);
        }
    }

    private ItemStack createButtonItem(ConfigurationSection btn, Map<String, String> ph) {
        String materialStr = btn.getString("material", "PAPER");
        Material material = Material.matchMaterial(materialStr);
        if (material == null) material = Material.PAPER;

        String name = MessageUtil.replacePlaceholders(btn.getString("name", ""), ph);
        List<String> lore = MessageUtil.replacePlaceholdersInList(btn.getStringList("lore"), ph);

        String headTexture = btn.getString("head-texture", "");
        if (material == Material.PLAYER_HEAD && headTexture != null && !headTexture.isEmpty()) {
            return createHeadItem(headTexture, name, lore);
        }
        return createItem(material, name, lore);
    }

    private ItemStack createHeadItem(String base64Texture, String name, List<String> lore) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        if (meta != null) {
            setHeadTexture(meta, base64Texture);
            meta.setDisplayName(MessageUtil.colorize(name));
            meta.setLore(MessageUtil.colorizeList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    private void setHeadTexture(SkullMeta meta, String base64Texture) {
        if (base64Texture == null || base64Texture.isEmpty()) return;

        try {
            String decoded = new String(Base64.getDecoder().decode(base64Texture));
            int idx = decoded.indexOf("https://");
            if (idx < 0) idx = decoded.indexOf("http://");
            if (idx < 0) return;
            int end = decoded.indexOf("\"", idx);
            if (end < 0) return;
            String urlStr = decoded.substring(idx, end);

            var profile = Bukkit.createPlayerProfile(UUID.randomUUID(), "");
            var textures = profile.getTextures();
            textures.setSkin(new URL(urlStr));
            profile.setTextures(textures);
            meta.setPlayerProfile((com.destroystokyo.paper.profile.PlayerProfile) profile);
        } catch (Exception e) {
            Bukkit.getLogger().warning("[QuestDaily] Failed to set head texture: " + e.getMessage());
        }
    }

    private ItemStack createQuestItem(Quest quest, QuestProgress progress) {
        String stateKey;
        if (progress == null) {
            stateKey = "unaccepted";
        } else if (progress.isCompleted()) {
            stateKey = "completed";
        } else {
            stateKey = "uncompleted";
        }

        ConfigurationSection stateConfig = guiConfig.getConfigurationSection(
            "quest-item." + stateKey);
        if (stateConfig == null) stateConfig = guiConfig.getConfigurationSection("quest-item.unaccepted");

        Material material = getDisplayMaterial(quest);
        Map<String, String> ph = buildPlaceholders(quest, progress);
        String name = MessageUtil.replacePlaceholders(stateConfig.getString("name", ""), ph);
        List<String> lore = MessageUtil.replacePlaceholdersInList(stateConfig.getStringList("lore"), ph);

        ItemStack item;
        if (quest.headTexture() != null && !quest.headTexture().isEmpty()) {
            item = createHeadItem(quest.headTexture(), name, lore);
        } else {
            item = createItem(material, name, lore);
        }

        if (stateKey.equals("uncompleted") || stateKey.equals("completed")) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
                item.setItemMeta(meta);
            }
        }

        return item;
    }

    private Material getDisplayMaterial(Quest quest) {
        if (quest.guiMaterial() != null) {
            return quest.guiMaterial();
        }
        if (quest.targetItem() != null) {
            return quest.targetItem();
        }
        if (quest.targetEntity() != null) {
            return switch (quest.type()) {
                case KILL_MOBS -> getSpawnEgg(quest.targetEntity());
                case TAME_ANIMALS -> Material.BONE;
                case BREED_ANIMALS -> Material.WHEAT;
                default -> Material.BOOK;
            };
        }
        return switch (quest.type()) {
            case REACH_LOCATION -> Material.COMPASS;
            case TRADE -> Material.EMERALD;
            case ENCHANT_ITEMS -> Material.ENCHANTING_TABLE;
            case BREW_POTIONS -> Material.POTION;
            case PLANT_CROPS -> Material.WOODEN_HOE;
            case WALK_DISTANCE -> Material.LEATHER_BOOTS;
            default -> Material.BOOK;
        };
    }

    private Material getSpawnEgg(EntityType entity) {
        if (entity == null) return Material.BOOK;
        String eggName = entity.name() + "_SPAWN_EGG";
        Material mat = Material.matchMaterial(eggName);
        return mat != null ? mat : Material.BOOK;
    }

    private List<Quest> getSortedQuests() {
        List<Quest> quests = new ArrayList<>(questLoader.getQuestPool());
        quests.sort(Comparator
            .comparing(Quest::type)
            .thenComparing(q -> {
                if (q.targetItem() != null) return q.targetItem().name();
                if (q.targetEntity() != null) return q.targetEntity().name();
                return q.displayName();
            }));
        return quests;
    }

    private Map<String, String> buildPlaceholders(Quest quest, QuestProgress progress) {
        Map<String, String> ph = new HashMap<>();
        ph.put("quest_name", quest.displayName());
        ph.put("quest_type", quest.type().getDisplayName());
        ph.put("current", String.valueOf(progress != null ? progress.getCurrentAmount() : 0));
        ph.put("required", String.valueOf(quest.requiredAmount()));
        ph.put("reward_money", String.valueOf(quest.rewardMoney()));
        ph.put("reward_exp", String.valueOf(quest.rewardExp()));
        ph.put("reward_items", quest.getItemRewardsSummary());
        ph.put("target", getTargetDisplay(quest));
        ph.put("description", quest.description());
        ph.put("progress_bar", "");
        return ph;
    }

    private Map<String, String> buildInfoPlaceholders(Player player) {
        Map<String, String> ph = new HashMap<>();
        UUID uuid = player.getUniqueId();
        List<Quest> allQuests = questLoader.getQuestPool();
        int accepted = questManager.getAcceptedCount(uuid);
        int completed = questManager.getCompletedCount(uuid);
        int uncompleted = accepted - completed;
        ph.put("total", String.valueOf(allQuests.size()));
        ph.put("accepted", String.valueOf(accepted));
        ph.put("completed", String.valueOf(completed));
        ph.put("uncompleted", String.valueOf(uncompleted));
        ph.put("reset_time", config.getString("reset-time", "00:00"));
        ph.put("page", "1");
        ph.put("max_page", "1");
        return ph;
    }

    private String getTargetDisplay(Quest quest) {
        if (quest.targetEntity() != null) return quest.targetEntity().name();
        if (quest.targetItem() != null) return quest.targetItem().name();
        return "";
    }

    private ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(MessageUtil.colorize(name));
            meta.setLore(MessageUtil.colorizeList(lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    public void handleClick(Player player, int slot, Inventory inv) {
        List<Integer> questSlots = guiConfig.getIntegerList("quest-slots");
        if (questSlots.isEmpty()) {
            questSlots = List.of(10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34,
                37, 38, 39, 40, 41, 42, 43);
        }

        if (questSlots.contains(slot)) {
            int page = playerPages.getOrDefault(player.getUniqueId(), 0);
            int questsPerPage = questSlots.size();
            int questIndex = page * questsPerPage + questSlots.indexOf(slot);
            List<Quest> allQuests = getSortedQuests();
            if (questIndex < allQuests.size()) {
                Quest quest = allQuests.get(questIndex);
                QuestProgress progress = questManager.getQuestProgress(player.getUniqueId(), quest.id());

                if (progress == null) {
                    if (questManager.acceptQuest(player.getUniqueId(), quest.id())) {
                        QuestProgress newProgress = questManager.getQuestProgress(
                            player.getUniqueId(), quest.id());
                        if (newProgress != null) {
                            notificationManager.notifyAccept(player, newProgress);
                        }
                        cache.get(player.getUniqueId()).setDirty(true);
                        open(player);
                    }
                }
            }
            return;
        }

        ConfigurationSection prevBtn = guiConfig.getConfigurationSection("buttons.prev-page");
        if (prevBtn != null && prevBtn.getBoolean("enabled", true) && slot == prevBtn.getInt("slot", 45)) {
            int page = playerPages.getOrDefault(player.getUniqueId(), 0);
            if (page > 0) {
                open(player, page - 1);
            }
            return;
        }

        ConfigurationSection nextBtn = guiConfig.getConfigurationSection("buttons.next-page");
        if (nextBtn != null && nextBtn.getBoolean("enabled", true) && slot == nextBtn.getInt("slot", 53)) {
            int page = playerPages.getOrDefault(player.getUniqueId(), 0);
            List<Quest> allQuests = getSortedQuests();
            int totalPages = Math.max(1, (int) Math.ceil((double) allQuests.size() / questSlots.size()));
            if (page < totalPages - 1) {
                open(player, page + 1);
            }
            return;
        }

        ConfigurationSection close = guiConfig.getConfigurationSection("buttons.close");
        if (close != null && close.getBoolean("enabled", true) && slot == close.getInt("slot", 49)) {
            player.closeInventory();
        }
    }

    public void closeGUI(UUID uuid) {
        openGUIs.remove(uuid);
        playerPages.remove(uuid);
    }
}
