package com.fourye.quest.async;

import com.fourye.quest.storage.PlayerDataCache;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.UUID;

public class AutoSaveTask extends BukkitRunnable {

    private final PlayerDataCache cache;
    private final AsyncManager asyncManager;

    public AutoSaveTask(PlayerDataCache cache, AsyncManager asyncManager) {
        this.cache = cache;
        this.asyncManager = asyncManager;
    }

    @Override
    public void run() {
        for (var entry : cache.getCache().entrySet()) {
            var data = entry.getValue();
            if (data != null && data.isDirty()) {
                asyncManager.runAsync(() -> {
                    cache.getStorage().save(UUID.fromString(entry.getKey()), data);
                    data.clearDirty();
                });
            }
        }
    }
}
