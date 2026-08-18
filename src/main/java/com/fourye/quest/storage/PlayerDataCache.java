package com.fourye.quest.storage;

import com.fourye.quest.async.AsyncManager;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataCache {

    private final ConcurrentHashMap<String, PlayerData> cache = new ConcurrentHashMap<>();
    private final PlayerDataStorage storage;
    private final AsyncManager asyncManager;

    public PlayerDataCache(PlayerDataStorage storage, AsyncManager asyncManager) {
        this.storage = storage;
        this.asyncManager = asyncManager;
    }

    public void loadToCache(UUID uuid) {
        asyncManager.supplyAsync(() -> storage.load(uuid))
            .thenAccept(data -> cache.put(uuid.toString(), data));
    }

    public PlayerData get(UUID uuid) {
        return cache.get(uuid.toString());
    }

    public PlayerData getOrLoad(UUID uuid) {
        PlayerData data = cache.get(uuid.toString());
        if (data == null) {
            data = storage.load(uuid);
            cache.put(uuid.toString(), data);
        }
        return data;
    }

    public void removeAndSave(UUID uuid) {
        PlayerData data = cache.remove(uuid.toString());
        if (data != null) {
            asyncManager.runAsync(() -> storage.save(uuid, data));
        }
    }

    public void saveAll() {
        for (var entry : cache.entrySet()) {
            storage.save(UUID.fromString(entry.getKey()), entry.getValue());
        }
    }

    public void clear() {
        cache.clear();
    }

    public int size() {
        return cache.size();
    }

    public ConcurrentHashMap<String, PlayerData> getCache() {
        return cache;
    }

    public PlayerDataStorage getStorage() {
        return storage;
    }
}
