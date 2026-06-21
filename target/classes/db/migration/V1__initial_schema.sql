-- RandomKitsCore V1 — Full initial schema
-- All UUIDs stored as BINARY(16) for index efficiency

-- ─── Players ───────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS players (
    uuid          BINARY(16)        NOT NULL,
    username      VARCHAR(16)       NOT NULL,
    balance       DECIMAL(15, 2)    NOT NULL DEFAULT 0.00,
    kills         INT UNSIGNED      NOT NULL DEFAULT 0,
    deaths        INT UNSIGNED      NOT NULL DEFAULT 0,
    level         SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    prestige      TINYINT UNSIGNED  NOT NULL DEFAULT 0,
    xp            BIGINT UNSIGNED   NOT NULL DEFAULT 0,
    total_xp      BIGINT UNSIGNED   NOT NULL DEFAULT 0,
    first_join    DATETIME          NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_seen     DATETIME          NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (uuid),
    INDEX idx_kills (kills DESC),
    INDEX idx_level_prestige (prestige DESC, level DESC),
    INDEX idx_balance (balance DESC)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Kill Streaks ──────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS kill_streaks (
    player_uuid BINARY(16)        NOT NULL,
    current     SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    best        SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (player_uuid),
    FOREIGN KEY (player_uuid) REFERENCES players (uuid) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS kill_events (
    id          BIGINT UNSIGNED   NOT NULL AUTO_INCREMENT,
    killer_uuid BINARY(16)        NOT NULL,
    victim_uuid BINARY(16)        NOT NULL,
    kit_id      SMALLINT UNSIGNED NULL,
    streak_at   SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    reward      DECIMAL(10, 2)    NOT NULL DEFAULT 0.00,
    killed_at   DATETIME(3)       NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    INDEX idx_killer (killer_uuid, killed_at),
    INDEX idx_victim (victim_uuid, killed_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Kits ──────────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS kits (
    id           SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name         VARCHAR(64)       NOT NULL UNIQUE,
    display_name VARCHAR(128)      NOT NULL,
    rarity       ENUM ('COMMON','UNCOMMON','RARE','EPIC','LEGENDARY') NOT NULL DEFAULT 'COMMON',
    weight       FLOAT             NOT NULL DEFAULT 1.0,
    items_json   JSON              NOT NULL,
    effects_json JSON              NOT NULL,
    enabled      BOOLEAN           NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS player_kit_stats (
    player_uuid    BINARY(16)        NOT NULL,
    kit_id         SMALLINT UNSIGNED NOT NULL,
    times_assigned INT UNSIGNED      NOT NULL DEFAULT 0,
    kills_with     INT UNSIGNED      NOT NULL DEFAULT 0,
    PRIMARY KEY (player_uuid, kit_id),
    FOREIGN KEY (player_uuid) REFERENCES players (uuid) ON DELETE CASCADE,
    FOREIGN KEY (kit_id) REFERENCES kits (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Power Items ───────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS power_items (
    id            SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name          VARCHAR(64)       NOT NULL UNIQUE,
    display_name  VARCHAR(128)      NOT NULL,
    cooldown_ms   INT UNSIGNED      NOT NULL DEFAULT 30000,
    handler_class VARCHAR(256)      NOT NULL,
    config_json   JSON              NOT NULL,
    enabled       BOOLEAN           NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Crates ────────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS crate_types (
    id           TINYINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name         VARCHAR(64)      NOT NULL UNIQUE,
    display_name VARCHAR(128)     NOT NULL,
    animation    VARCHAR(64)      NOT NULL DEFAULT 'SPIN',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crate_rewards (
    id            INT UNSIGNED     NOT NULL AUTO_INCREMENT,
    crate_type_id TINYINT UNSIGNED NOT NULL,
    reward_type   ENUM ('ITEM','CURRENCY','COSMETIC','POWER_ITEM') NOT NULL,
    reward_ref    VARCHAR(256)     NOT NULL,
    weight        FLOAT            NOT NULL DEFAULT 1.0,
    display_name  VARCHAR(128)     NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_crate (crate_type_id),
    FOREIGN KEY (crate_type_id) REFERENCES crate_types (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS player_crates (
    player_uuid   BINARY(16)       NOT NULL,
    crate_type_id TINYINT UNSIGNED NOT NULL,
    quantity      SMALLINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (player_uuid, crate_type_id),
    FOREIGN KEY (player_uuid) REFERENCES players (uuid) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS crate_open_history (
    id            BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT,
    player_uuid   BINARY(16)       NOT NULL,
    crate_type_id TINYINT UNSIGNED NOT NULL,
    reward_id     INT UNSIGNED     NOT NULL,
    opened_at     DATETIME(3)      NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    INDEX idx_player (player_uuid, opened_at)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Auction House ─────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS auction_listings (
    id           BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT,
    seller_uuid  BINARY(16)       NOT NULL,
    item_json    JSON             NOT NULL,
    start_price  DECIMAL(15, 2)   NOT NULL,
    buyout_price DECIMAL(15, 2)   NULL,
    current_bid  DECIMAL(15, 2)   NULL,
    bidder_uuid  BINARY(16)       NULL,
    status       ENUM ('ACTIVE','SOLD','EXPIRED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
    expires_at   DATETIME         NOT NULL,
    created_at   DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_status_expires (status, expires_at),
    INDEX idx_seller (seller_uuid),
    FOREIGN KEY (seller_uuid) REFERENCES players (uuid) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS auction_bid_history (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    listing_id BIGINT UNSIGNED NOT NULL,
    bidder_uuid BINARY(16)     NOT NULL,
    amount     DECIMAL(15, 2)  NOT NULL,
    bid_at     DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    INDEX idx_listing (listing_id),
    FOREIGN KEY (listing_id) REFERENCES auction_listings (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Cosmetics ─────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS cosmetics (
    id           SMALLINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name         VARCHAR(64)       NOT NULL UNIQUE,
    display_name VARCHAR(128)      NOT NULL,
    type         ENUM ('KILL_EFFECT','DEATH_EFFECT','TRAIL','CHAT_PREFIX','ARMOR_COLOR') NOT NULL,
    config_json  JSON              NOT NULL,
    unlock_cost  DECIMAL(10, 2)    NOT NULL DEFAULT 0.00,
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS player_cosmetics (
    player_uuid  BINARY(16)        NOT NULL,
    cosmetic_id  SMALLINT UNSIGNED NOT NULL,
    active       BOOLEAN           NOT NULL DEFAULT FALSE,
    unlocked_at  DATETIME          NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (player_uuid, cosmetic_id),
    FOREIGN KEY (player_uuid) REFERENCES players (uuid) ON DELETE CASCADE,
    FOREIGN KEY (cosmetic_id) REFERENCES cosmetics (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Arena Events ──────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS arena_event_log (
    id            INT UNSIGNED NOT NULL AUTO_INCREMENT,
    event_type    VARCHAR(64)  NOT NULL,
    started_at    DATETIME     NOT NULL,
    ended_at      DATETIME     NULL,
    winner_uuid   BINARY(16)   NULL,
    metadata_json JSON         NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

-- ─── Leaderboard Snapshots ─────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS leaderboard_snapshots (
    type        VARCHAR(32)       NOT NULL,
    rank        SMALLINT UNSIGNED NOT NULL,
    player_uuid BINARY(16)        NOT NULL,
    username    VARCHAR(16)       NOT NULL,
    value       BIGINT            NOT NULL,
    snapshot_at DATETIME          NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (type, rank)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;
