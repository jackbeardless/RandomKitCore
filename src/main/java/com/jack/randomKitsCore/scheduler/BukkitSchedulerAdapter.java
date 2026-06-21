package com.jack.randomKitsCore.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.concurrent.TimeUnit;

public final class BukkitSchedulerAdapter extends SchedulerAdapter {

    public BukkitSchedulerAdapter(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void runSync(Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    @Override
    public void runAsync(Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
    }

    @Override
    public void runLater(Runnable task, long delayTicks) {
        Bukkit.getScheduler().runTaskLater(plugin, task, delayTicks);
    }

    @Override
    public TaskHandle runRepeating(Runnable task, long delayTicks, long periodTicks) {
        BukkitTask t = Bukkit.getScheduler().runTaskTimer(plugin, task, delayTicks, periodTicks);
        return t::cancel;
    }

    @Override
    public void runAsyncLater(Runnable task, long delay, TimeUnit unit) {
        long ticks = unit.toMillis(delay) / 50;
        Bukkit.getScheduler().runTaskLaterAsynchronously(plugin, task, ticks);
    }

    @Override
    public TaskHandle runAsyncRepeating(Runnable task, long delay, long period, TimeUnit unit) {
        long delayTicks  = unit.toMillis(delay) / 50;
        long periodTicks = unit.toMillis(period) / 50;
        BukkitTask t = Bukkit.getScheduler()
            .runTaskTimerAsynchronously(plugin, task, delayTicks, periodTicks);
        return t::cancel;
    }

    @Override
    public void runForEntity(Entity entity, Runnable task) {
        // On standard Paper, entity tasks just run sync
        Bukkit.getScheduler().runTask(plugin, task);
    }

    @Override
    public void cancelAll() {
        Bukkit.getScheduler().cancelTasks(plugin);
    }
}
