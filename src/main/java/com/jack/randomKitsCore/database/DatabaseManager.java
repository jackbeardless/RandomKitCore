package com.jack.randomKitsCore.database;

import com.jack.randomKitsCore.core.PluginConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.plugin.Plugin;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseManager {

    private final PluginConfig config;
    private final Plugin plugin;
    private HikariDataSource dataSource;

    public DatabaseManager(Plugin plugin, PluginConfig config) {
        this.plugin = plugin;
        this.config = config;
    }

    public void init() {
        HikariConfig hikari = new HikariConfig();

        hikari.setJdbcUrl(String.format(
            "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=utf8",
            config.getDbHost(), config.getDbPort(), config.getDbName()
        ));
        hikari.setUsername(config.getDbUsername());
        hikari.setPassword(config.getDbPassword());

        hikari.setMaximumPoolSize(config.getMaxPoolSize());
        hikari.setMinimumIdle(config.getMinIdle());
        hikari.setConnectionTimeout(config.getConnectionTimeout());
        hikari.setIdleTimeout(config.getIdleTimeout());
        hikari.setMaxLifetime(config.getMaxLifetime());

        hikari.setPoolName("RandomKitsCore-Pool");

        // Performance tuning for MySQL
        hikari.addDataSourceProperty("cachePrepStmts", "true");
        hikari.addDataSourceProperty("prepStmtCacheSize", "250");
        hikari.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        hikari.addDataSourceProperty("useServerPrepStmts", "true");
        hikari.addDataSourceProperty("useLocalSessionState", "true");
        hikari.addDataSourceProperty("rewriteBatchedStatements", "true");
        hikari.addDataSourceProperty("cacheResultSetMetadata", "true");
        hikari.addDataSourceProperty("cacheServerConfiguration", "true");
        hikari.addDataSourceProperty("elideSetAutoCommits", "true");
        hikari.addDataSourceProperty("maintainTimeStats", "false");

        dataSource = new HikariDataSource(hikari);
        plugin.getSLF4JLogger().info("Database pool initialised (max={}, idle={})",
            config.getMaxPoolSize(), config.getMinIdle());
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public boolean isInitialised() {
        return dataSource != null && !dataSource.isClosed();
    }

    public void close() {
        if (isInitialised()) {
            dataSource.close();
            plugin.getSLF4JLogger().info("Database pool closed.");
        }
    }
}
