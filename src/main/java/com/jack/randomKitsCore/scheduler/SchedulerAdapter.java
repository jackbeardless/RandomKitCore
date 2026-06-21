package com.jack.randomKitsCore.scheduler;

import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

/**
 * Abstracts Bukkit and Folia scheduling behind a single interface.
 * Create via {@link #create(Plugin)} — detects Folia at runtime.
 */
public abstract class SchedulerAdapter {

    protected final Plugin plugin;

    protected SchedulerAdapter(Plugin plugin) {
        this.plugin = plugin;
    }

    public static SchedulerAdapter create(Plugin plugin) {
        if (isFolia()) {
            plugin.getSLF4JLogger().info("Folia detected — using FoliaSchedulerAdapter");
            return new FoliaSchedulerAdapter(plugin);
        }
        plugin.getSLF4JLogger().info("Using BukkitSchedulerAdapter");
        return new BukkitSchedulerAdapter(plugin);
    }

    private static boolean isFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /** Run on the main/global thread. */
    public abstract void runSync(Runnable task);

    /** Run asynchronously off the main thread. */
    public abstract void runAsync(Runnable task);

    /** Run on the main/global thread after a delay. */
    public abstract void runLater(Runnable task, long delayTicks);

    /** Run on the main/global thread repeatedly. Returns a cancellable handle. */
    public abstract TaskHandle runRepeating(Runnable task, long delayTicks, long periodTicks);

    /** Run asynchronously after a delay. */
    public abstract void runAsyncLater(Runnable task, long delay, TimeUnit unit);

    /** Run asynchronously on a fixed interval. Returns a cancellable handle. */
    public abstract TaskHandle runAsyncRepeating(Runnable task, long delay, long period, TimeUnit unit);

    /**
     * Run a task in the correct thread context for the given entity.
     * On Folia this uses the entity's region scheduler; on Bukkit it's just sync.
     */
    public abstract void runForEntity(Entity entity, Runnable task);

    /** Cancel all tasks registered by this plugin. */
    public abstract void cancelAll();

    @FunctionalInterface
    public interface TaskHandle {
        void cancel();
    }
}
