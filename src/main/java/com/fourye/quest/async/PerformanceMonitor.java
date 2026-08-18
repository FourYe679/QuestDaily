package com.fourye.quest.async;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

public class PerformanceMonitor {
    private final AtomicInteger asyncTaskCount = new AtomicInteger(0);
    private final AtomicInteger asyncTaskFailCount = new AtomicInteger(0);
    private final LongAdder totalAsyncTime = new LongAdder();

    public void recordAsyncTask(long durationMs, boolean success) {
        asyncTaskCount.incrementAndGet();
        totalAsyncTime.add(durationMs);
        if (!success) {
            asyncTaskFailCount.incrementAndGet();
        }
    }

    public int getAsyncTaskCount() { return asyncTaskCount.get(); }

    public int getAsyncTaskFailCount() { return asyncTaskFailCount.get(); }

    public long getTotalAsyncTime() { return totalAsyncTime.sum(); }

    public long getAverageAsyncTime() {
        int count = asyncTaskCount.get();
        return count > 0 ? totalAsyncTime.sum() / count : 0;
    }

    public String getStats(int cacheSize, int activeThreads, int queueSize) {
        return String.format(
            "§6=== QuestDaily 状态 ===\n" +
            "§7异步任务: §f%d §7(失败: §c%d§7)\n" +
            "§7平均耗时: §f%dms\n" +
            "§7缓存大小: §f%d\n" +
            "§7活跃线程: §f%d\n" +
            "§7队列大小: §f%d",
            getAsyncTaskCount(), getAsyncTaskFailCount(),
            getAverageAsyncTime(),
            cacheSize, activeThreads, queueSize
        );
    }
}
