package com.jack.randomKitsCore.core;

import com.jack.randomKitsCore.database.DatabaseManager;
import com.jack.randomKitsCore.database.QueryExecutor;
import com.jack.randomKitsCore.scheduler.SchedulerAdapter;
import org.bukkit.plugin.Plugin;

/**
 * Wires together all services and registers them in the ServiceLocator.
 * Each stage of development adds more registrations here.
 *
 * Stage 1: infrastructure only — DB, scheduler, config.
 * Stage 2+: player service, economy, combat, kits, ...
 */
public final class BootstrapManager {

    private final Plugin plugin;
    private final DatabaseManager databaseManager;
    private final QueryExecutor queryExecutor;
    private final SchedulerAdapter scheduler;
    private final PluginConfig pluginConfig;

    public BootstrapManager(Plugin plugin,
                            DatabaseManager databaseManager,
                            QueryExecutor queryExecutor,
                            SchedulerAdapter scheduler,
                            PluginConfig pluginConfig) {
        this.plugin = plugin;
        this.databaseManager = databaseManager;
        this.queryExecutor = queryExecutor;
        this.scheduler = scheduler;
        this.pluginConfig = pluginConfig;
    }

    public void bootstrap() {
        // Stage 1: register infrastructure in the locator so subsystems can
        // retrieve them without holding direct references to the plugin class.
        ServiceLocator.register(DatabaseManager.class, databaseManager);
        ServiceLocator.register(QueryExecutor.class, queryExecutor);
        ServiceLocator.register(SchedulerAdapter.class, scheduler);
        ServiceLocator.register(PluginConfig.class, pluginConfig);

        plugin.getSLF4JLogger().info(
            "Bootstrap complete — Stage 1 (infrastructure). {} service(s) registered.",
            ServiceLocator.size()
        );
    }

    public void shutdown() {
        // Future stages will call service.shutdown() here before clearing the locator
        ServiceLocator.clear();
    }
}
