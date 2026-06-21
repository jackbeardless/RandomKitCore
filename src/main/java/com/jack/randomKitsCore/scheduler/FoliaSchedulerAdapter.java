package com.jack.randomKitsCore.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;

/**
 * Folia-specific scheduler adapter.
 * This class is only loaded on Folia servers — never on standard Paper.
 */
public final class FoliaSchedulerAdapter extends SchedulerAdapter {

    public FoliaSchedulerAdapter(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void runSync(Runnable task) {
        Bukkit.getGlobalRegionScheduler().run(plugin, t -> task.run());
    }

    @Override
    public void runAsync(Runnable task) {
        Bukkit.getAsyncScheduler().runNow(plugin, t -> task.run());
    }

    @Override
    public void runLater(Runnable task, long delayTicks) {
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, t -> task.run(), delayTicks);
    }

    @Override
    public TaskHandle runRepeating(Runnable task, long delayTicks, long periodTicks) {
        ScheduledTask t = Bukkit.getGlobalRegionScheduler()
            .runAtFixedRate(plugin, st -> task.run(), delayTicks, periodTicks);
        return t::cancel;
    }

    @Override
    public void runAsyncLater(Runnable task, long delay, TimeUnit unit) {
        Bukkit.getAsyncScheduler().runDelayed(plugin, t -> task.run(), delay, unit);
    }

    @Override
    public TaskHandle runAsyncRepeating(Runnable task, long delay, long period, TimeUnit unit) {
        ScheduledTask t = Bukkit.getAsyncScheduler()
            .runAtFixedRate(plugin, st -> task.run(), delay, period, unit);
        return t::cancel;
    }

    @Override
    public void runForEntity(Entity entity, Runnable task) {
        entity.getScheduler().run(plugin, t -> task.run(), null);
    }

    @Override
    public void cancelAll() {
        Bukkit.getGlobalRegionScheduler().cancelTasks(plugin);
        Bukkit.getAsyncScheduler().cancelTasks(plugin);
    }
}
