package com.fourye.quest.command;

import com.fourye.quest.gui.QuestGUI;
import com.fourye.quest.quest.Quest;
import com.fourye.quest.quest.QuestLoader;
import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestProgress;
import com.fourye.quest.storage.PlayerDataCache;
import com.fourye.quest.async.AsyncManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class QuestCommand implements CommandExecutor, TabCompleter {

    private final QuestManager questManager;
    private final QuestLoader questLoader;
    private final QuestGUI gui;
    private final PlayerDataCache cache;
    private final AsyncManager asyncManager;
    private final Runnable reloadCallback;

    public QuestCommand(QuestManager questManager, QuestLoader questLoader,
                        QuestGUI gui, PlayerDataCache cache, AsyncManager asyncManager,
                        Runnable reloadCallback) {
        this.questManager = questManager;
        this.questLoader = questLoader;
        this.gui = gui;
        this.cache = cache;
        this.asyncManager = asyncManager;
        this.reloadCallback = reloadCallback;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("§c此命令只能由玩家执行");
                return true;
            }
            gui.open(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> handleList(sender);
            case "info" -> handleInfo(sender, args);
            case "reload" -> handleReload(sender);
            case "reset" -> handleReset(sender, args);
            case "give" -> handleGive(sender, args);
            case "status" -> handleStatus(sender);
            default -> sender.sendMessage("§7用法: /quest [list|info|reload|reset|give|status]");
        }
        return true;
    }

    private void handleList(CommandSender sender) {
        if (!(sender instanceof Player player)) return;
        List<QuestProgress> quests = questManager.getPlayerQuests(player.getUniqueId());
        if (quests.isEmpty()) {
            player.sendMessage("§7你还没有接取任何任务，请使用 §e/quest §7打开任务面板接取");
            return;
        }
        player.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━");
        for (QuestProgress progress : quests) {
            Quest quest = questLoader.getQuestById(progress.getQuestId());
            if (quest == null) continue;
            String status = progress.isClaimed() ? "§7✔" :
                (progress.isCompleted() ? "§a✔" : "§c" + progress.getCurrentAmount() + "/" + quest.requiredAmount());
            player.sendMessage("§e" + quest.displayName() + " §7- " + status);
        }
        player.sendMessage("§8§m━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§7用法: /quest info <任务ID>");
            return;
        }
        Quest quest = questLoader.getQuestById(args[1]);
        if (quest == null) {
            sender.sendMessage("§c任务不存在: " + args[1]);
            return;
        }
        sender.sendMessage("§6=== " + quest.displayName() + " ===");
        sender.sendMessage("§7类型: " + quest.type().getDisplayName());
        sender.sendMessage("§7目标: " + quest.requiredAmount());
        sender.sendMessage("§7奖励: " + quest.getRewardSummary());
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("questdaily.admin")) {
            sender.sendMessage("§c你没有权限执行此操作");
            return;
        }
        reloadCallback.run();
        sender.sendMessage("§a配置已重新加载");
    }

    private void handleReset(CommandSender sender, String[] args) {
        if (!sender.hasPermission("questdaily.admin")) {
            sender.sendMessage("§c你没有权限执行此操作");
            return;
        }
        Player target = args.length > 1 ? Bukkit.getPlayer(args[1]) : (Player) sender;
        if (target == null) {
            sender.sendMessage("§c玩家不在线");
            return;
        }
        questManager.resetDailyQuests(target.getUniqueId());
        sender.sendMessage("§a已重置 " + target.getName() + " 的每日任务");
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("questdaily.admin")) {
            sender.sendMessage("§c你没有权限执行此操作");
            return;
        }
        if (args.length < 3) {
            sender.sendMessage("§7用法: /quest give <玩家> <任务ID>");
            return;
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage("§c玩家不在线");
            return;
        }
        Quest quest = questLoader.getQuestById(args[2]);
        if (quest == null) {
            sender.sendMessage("§c任务不存在: " + args[2]);
            return;
        }
        var data = cache.get(target.getUniqueId());
        if (data != null) {
            data.addQuest(new QuestProgress(quest.id(), 0, false, false));
        }
        sender.sendMessage("§a已给 " + target.getName() + " 分配任务: " + quest.displayName());
    }

    private void handleStatus(CommandSender sender) {
        if (!sender.hasPermission("questdaily.admin")) {
            sender.sendMessage("§c你没有权限执行此操作");
            return;
        }
        String stats = asyncManager.getMonitor().getStats(
            cache.size(), asyncManager.getActiveThreadCount(), asyncManager.getQueueSize());
        for (String line : stats.split("\n")) {
            sender.sendMessage(line);
        }
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            return Arrays.asList("list", "info", "reload", "reset", "give", "status")
                .stream().filter(s -> s.startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("reset") || args[0].equalsIgnoreCase("give"))) {
            return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                .collect(Collectors.toList());
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return questLoader.getQuestPool().stream()
                .map(Quest::id)
                .filter(id -> id.toLowerCase().startsWith(args[2].toLowerCase()))
                .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
