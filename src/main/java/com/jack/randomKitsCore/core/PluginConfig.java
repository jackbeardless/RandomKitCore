package com.jack.randomKitsCore.core;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;

/**
 * Typed wrapper around config.yml.
 * Always reads live from the FileConfiguration so hot-reloads are reflected
 * without restarting services.
 */
public final class PluginConfig {

    private final Plugin plugin;

    public PluginConfig(Plugin plugin) {
        this.plugin = plugin;
    }

    // ── Database ──────────────────────────────────────────────────────────

    public String getDbHost()     { return cfg().getString("database.host", "localhost"); }
    public int    getDbPort()     { return cfg().getInt("database.port", 3306); }
    public String getDbName()     { return cfg().getString("database.database", "randomkits"); }
    public String getDbUsername() { return cfg().getString("database.username", "rk_user"); }
    public String getDbPassword() { return cfg().getString("database.password", ""); }

    public int  getMaxPoolSize()       { return cfg().getInt("database.pool.maximum-pool-size", 20); }
    public int  getMinIdle()           { return cfg().getInt("database.pool.minimum-idle", 5); }
    public long getConnectionTimeout() { return cfg().getLong("database.pool.connection-timeout", 30000); }
    public long getIdleTimeout()       { return cfg().getLong("database.pool.idle-timeout", 600000); }
    public long getMaxLifetime()       { return cfg().getLong("database.pool.max-lifetime", 1800000); }

    // ── Economy ───────────────────────────────────────────────────────────

    public double getKillReward()      { return cfg().getDouble("economy.kill-reward", 1.0); }
    public double getStartingBalance() { return cfg().getDouble("economy.starting-balance", 0.0); }

    // ── Leveling ──────────────────────────────────────────────────────────

    public double getBaseXp()       { return cfg().getDouble("leveling.base-xp", 500); }
    public double getXpMultiplier() { return cfg().getDouble("leveling.multiplier", 1.15); }
    public int    getMaxLevel()     { return cfg().getInt("leveling.max-level", 100); }
    public int    getMaxPrestige()  { return cfg().getInt("leveling.max-prestige", 10); }
    public long   getKillXp()      { return cfg().getLong("leveling.kill-xp", 100); }

    // ── Performance ───────────────────────────────────────────────────────

    public int getAsyncDbThreads()          { return cfg().getInt("performance.async-db-threads", 4); }
    public int getDirtyWriteIntervalTicks() { return cfg().getInt("performance.dirty-write-interval-ticks", 200); }

    // ── Arena ─────────────────────────────────────────────────────────────

    public String getArenaWorld() { return cfg().getString("arena.world", "world"); }
    public int    getRespawnDelayTicks() { return cfg().getInt("respawn.delay-ticks", 0); }

    // ── Auction House ─────────────────────────────────────────────────────

    public int    getMaxListingsPerPlayer()   { return cfg().getInt("auction-house.max-active-listings-per-player", 10); }
    public double getListingFeePercent()      { return cfg().getDouble("auction-house.listing-fee-percent", 5.0); }
    public int    getDefaultListingDurationHours() { return cfg().getInt("auction-house.default-duration-hours", 24); }

    // ── Internal ─────────────────────────────────────────────────────────

    private FileConfiguration cfg() {
        return plugin.getConfig();
    }
}
