package com.fourye.quest.async;

import java.util.concurrent.*;
import java.util.function.Supplier;

public class AsyncManager {

    private final ExecutorService asyncExecutor;
    private final PerformanceMonitor monitor;

    public AsyncManager(int poolSize) {
        this.asyncExecutor = Executors.newFixedThreadPool(poolSize, r -> {
            Thread t = new Thread(r, "QuestDaily-Async");
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        });
        this.monitor = new PerformanceMonitor();
    }

    public <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        long start = System.currentTimeMillis();
        return CompletableFuture.supplyAsync(() -> {
            try {
                T result = supplier.get();
                monitor.recordAsyncTask(System.currentTimeMillis() - start, true);
                return result;
            } catch (Exception e) {
                monitor.recordAsyncTask(System.currentTimeMillis() - start, false);
                throw e;
            }
        }, asyncExecutor);
    }

    public CompletableFuture<Void> runAsync(Runnable runnable) {
        long start = System.currentTimeMillis();
        return CompletableFuture.runAsync(() -> {
            try {
                runnable.run();
                monitor.recordAsyncTask(System.currentTimeMillis() - start, true);
            } catch (Exception e) {
                monitor.recordAsyncTask(System.currentTimeMillis() - start, false);
                throw e;
            }
        }, asyncExecutor);
    }

    public <T> CompletableFuture<T> supplyAsyncWithTimeout(Supplier<T> supplier, long timeoutMs) {
        CompletableFuture<T> future = new CompletableFuture<>();
        CompletableFuture.supplyAsync(supplier, asyncExecutor)
            .thenAccept(future::complete)
            .exceptionally(ex -> {
                future.completeExceptionally(ex);
                return null;
            });
        asyncExecutor.execute(() -> {
            try {
                Thread.sleep(timeoutMs);
                if (!future.isDone()) {
                    future.completeExceptionally(new TimeoutException(
                        "Async operation timed out: " + timeoutMs + "ms"));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        return future;
    }

    public void shutdown() {
        asyncExecutor.shutdown();
        try {
            if (!asyncExecutor.awaitTermination(10, TimeUnit.SECONDS)) {
                asyncExecutor.shutdownNow();
                asyncExecutor.awaitTermination(5, TimeUnit.SECONDS);
            }
        } catch (InterruptedException e) {
            asyncExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public PerformanceMonitor getMonitor() {
        return monitor;
    }

    public int getActiveThreadCount() {
        if (asyncExecutor instanceof ThreadPoolExecutor tpe) {
            return tpe.getActiveCount();
        }
        return -1;
    }

    public int getQueueSize() {
        if (asyncExecutor instanceof ThreadPoolExecutor tpe) {
            return tpe.getQueue().size();
        }
        return -1;
    }
}
