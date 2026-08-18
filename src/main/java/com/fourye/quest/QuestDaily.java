package com.fourye.quest;

import com.fourye.quest.async.AsyncManager;
import com.fourye.quest.async.AutoSaveTask;
import com.fourye.quest.async.PerformanceMonitor;
import com.fourye.quest.command.QuestCommand;
import com.fourye.quest.gui.QuestGUI;
import com.fourye.quest.hook.PlaceholderHook;
import com.fourye.quest.hook.VaultHook;
import com.fourye.quest.listener.*;
import com.fourye.quest.notification.NotificationManager;
import com.fourye.quest.quest.QuestLoader;
import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.reward.RewardManager;
import com.fourye.quest.storage.PlayerDataCache;
import com.fourye.quest.storage.PlayerDataStorage;
import com.fourye.quest.task.CollectCheckTask;
import com.fourye.quest.task.DailyResetTask;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;

public class QuestDaily extends JavaPlugin implements Listener {

    private AsyncManager asyncManager;
    private PlayerDataStorage storage;
    private PlayerDataCache cache;
    private QuestLoader questLoader;
    private QuestManager questManager;
    private VaultHook vaultHook;
    private RewardManager rewardManager;
    private NotificationManager notificationManager;
    private QuestGUI gui;
    private DailyResetTask dailyResetTask;
    private CollectCheckTask collectCheckTask;
    private AutoSaveTask autoSaveTask;
    private FileConfiguration lang;
    private FileConfiguration guiConfig;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResourceFiles();

        int poolSize = getConfig().getInt("async.thread-pool-size", 4);
        asyncManager = new AsyncManager(poolSize);

        storage = new PlayerDataStorage(getDataFolder());
        cache = new PlayerDataCache(storage, asyncManager);

        questLoader = new QuestLoader(getDataFolder(), this);
        questLoader.loadAll();

        questManager = new QuestManager(questLoader, cache);

        vaultHook = new VaultHook();
        vaultHook.setup(this);

        rewardManager = new RewardManager(vaultHook, getConfig());
        notificationManager = new NotificationManager(questLoader, lang, getConfig());
        gui = new QuestGUI(questManager, questLoader, cache,
            guiConfig, lang, getConfig(), notificationManager);

        registerListeners();
        registerTasks();
        registerCommand();

        if (vaultHook.isEnabled()) {
            getLogger().info("Vault economy hooked.");
        }
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderHook(questManager).register();
            getLogger().info("PlaceholderAPI hooked.");
        }

        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("QuestDaily enabled!");
    }

    private void saveResourceFiles() {
        saveResource("lang.yml", true);
        saveResource("gui.yml", true);
        saveResource("quests/_template.yml", false);

        lang = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "lang.yml"));
        guiConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "gui.yml"));
    }

    private void registerListeners() {
        QuestListener[] listeners = {
            new KillListener(questManager),
            new CollectListener(questManager),
            new FishListener(questManager),
            new BreakListener(questManager),
            new PlaceListener(questManager),
            new ReachListener(questManager),
            new CraftListener(questManager),
            new EnchantListener(questManager),
            new TradeListener(questManager),
            new EatListener(questManager),
            new TameListener(questManager),
            new BreedListener(questManager),
            new SmeltListener(questManager),
            new BrewListener(questManager),
            new PlantListener(questManager),
            new WalkListener(questManager)
        };

        for (QuestListener listener : listeners) {
            listener.setNotificationManager(notificationManager);
            listener.setCache(cache);
            listener.setRewardManager(rewardManager);
            getServer().getPluginManager().registerEvents(listener, this);
        }

        collectCheckTask = new CollectCheckTask(questLoader, cache,
            (CollectListener) listeners[1]);
    }

    private void registerTasks() {
        int collectInterval = getConfig().getInt("tasks.collect-check-interval", 100);
        int autoSaveInterval = getConfig().getInt("async.auto-save-interval", 30) * 20;

        collectCheckTask.runTaskTimer(this, 100L, collectInterval);

        dailyResetTask = new DailyResetTask(questManager, cache);
        dailyResetTask.runTaskTimer(this, 1200L, 1200L);

        autoSaveTask = new AutoSaveTask(cache, asyncManager);
        autoSaveTask.runTaskTimer(this, autoSaveInterval, autoSaveInterval);
    }

    private void registerCommand() {
        QuestCommand cmd = new QuestCommand(questManager, questLoader, gui,
            cache, asyncManager, this::reloadAll);
        getCommand("quest").setExecutor(cmd);
        getCommand("quest").setTabCompleter(cmd);
    }

    public void reloadAll() {
        reloadConfig();
        saveResource("lang.yml", true);
        saveResource("gui.yml", true);
        lang = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "lang.yml"));
        guiConfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "gui.yml"));
        questLoader.loadAll();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("questdaily.bypass")) return;

        cache.loadToCache(player.getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        var uuid = player.getUniqueId();
        cache.removeAndSave(uuid);
        notificationManager.removePlayer(uuid);
        gui.closeGUI(uuid);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals(
                org.bukkit.ChatColor.translateAlternateColorCodes('&',
                    guiConfig.getString("title", "&8&l每日任务")))) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player player) {
                gui.handleClick(player, event.getRawSlot(), event.getInventory());
            }
        }
    }

    @Override
    public void onDisable() {
        if (dailyResetTask != null) dailyResetTask.cancel();
        if (collectCheckTask != null) collectCheckTask.cancel();
        if (autoSaveTask != null) autoSaveTask.cancel();

        org.bukkit.event.HandlerList.unregisterAll((org.bukkit.plugin.Plugin) this);

        if (cache != null) cache.saveAll();
        if (asyncManager != null) asyncManager.shutdown();
        if (notificationManager != null) notificationManager.removeAll();
        if (cache != null) cache.clear();

        getLogger().info("QuestDaily disabled.");
    }
}
