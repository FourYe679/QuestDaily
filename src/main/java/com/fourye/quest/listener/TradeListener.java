package com.fourye.quest.listener;

import com.fourye.quest.quest.QuestManager;
import com.fourye.quest.quest.QuestType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import io.papermc.paper.event.player.PlayerTradeEvent;

public class TradeListener extends QuestListener {

    public TradeListener(QuestManager questManager) {
        super(questManager);
    }

    @EventHandler
    public void onTrade(PlayerTradeEvent event) {
        Player player = event.getPlayer();
        questManager.updateProgress(player.getUniqueId(), QuestType.TRADE, null, 1);
        checkAndNotify(player);
    }
}
