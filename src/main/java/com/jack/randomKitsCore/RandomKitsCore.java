package com.jack.randomKitsCore;

import com.jack.randomKitsCore.core.BootstrapManager;
import com.jack.randomKitsCore.core.PluginConfig;
import com.jack.randomKitsCore.core.ServiceLocator;
import com.jack.randomKitsCore.database.DatabaseManager;
import com.jack.randomKitsCore.database.MigrationRunner;
import com.jack.randomKitsCore.database.QueryExecutor;
import com.jack.randomKitsCore.scheduler.SchedulerAdapter;
import org.bukkit.plugin.java.JavaPlugin;

public final class RandomKitsCore extends JavaPlugin {

    private static RandomKitsCore instance;

    private PluginConfig pluginConfig;
    private DatabaseManager databaseManager;
    private QueryExecutor queryExecutor;
    private SchedulerAdapter scheduler;
    private BootstrapManager bootstrapManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        pluginConfig = new PluginConfig(this);

        scheduler = SchedulerAdapter.create(this);

        if (!initDatabase()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        queryExecutor = new QueryExecutor(databaseManager.getDataSource());

        bootstrapManager = new BootstrapManager(
            this, databaseManager, queryExecutor, scheduler, pluginConfig);
        bootstrapManager.bootstrap();
    }

    private boolean initDatabase() {
        try {
            databaseManager = new DatabaseManager(this, pluginConfig);
            databaseManager.init();
            new MigrationRunner(databaseManager, this).migrate();
            return true;
        } catch (Exception e) {
            getSLF4JLogger().error("Database initialisation failed — disabling plugin.", e);
            return false;
        }
    }

    @Override
    public void onDisable() {
        if (bootstrapManager != null) bootstrapManager.shutdown();
        if (scheduler != null)        scheduler.cancelAll();
        if (queryExecutor != null)    queryExecutor.shutdown();
        if (databaseManager != null)  databaseManager.close();
        instance = null;
        getSLF4JLogger().info("RandomKitsCore disabled.");
    }

    public static RandomKitsCore getInstance() { return instance; }
    public PluginConfig getPluginConfig()      { return pluginConfig; }
    public DatabaseManager getDatabaseManager(){ return databaseManager; }
    public QueryExecutor getQueryExecutor()    { return queryExecutor; }
    public SchedulerAdapter getScheduler()     { return scheduler; }
}
