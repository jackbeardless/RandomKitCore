package com.jack.randomKitsCore.database;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.bukkit.plugin.Plugin;

public final class MigrationRunner {

    private final DatabaseManager databaseManager;
    private final Plugin plugin;

    public MigrationRunner(DatabaseManager databaseManager, Plugin plugin) {
        this.databaseManager = databaseManager;
        this.plugin = plugin;
    }

    public void migrate() {
        Flyway flyway = Flyway.configure(getClass().getClassLoader())
            .dataSource(databaseManager.getDataSource())
            .locations("classpath:db/migration")
            .baselineOnMigrate(true)
            .baselineVersion("0")
            .validateOnMigrate(true)
            .load();

        MigrateResult result = flyway.migrate();
        plugin.getSLF4JLogger().info(
            "Flyway: {} migration(s) applied (schema now at v{})",
            result.migrationsExecuted,
            result.targetSchemaVersion != null ? result.targetSchemaVersion : "baseline"
        );
    }
}
