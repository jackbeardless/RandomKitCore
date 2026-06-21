package com.jack.randomKitsCore.util;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

public final class PdcUtil {

    private PdcUtil() {}

    public static Optional<String> getString(ItemStack item, Plugin plugin, String key) {
        if (item == null || !item.hasItemMeta()) return Optional.empty();
        ItemMeta meta = item.getItemMeta();
        NamespacedKey nk = new NamespacedKey(plugin, key);
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (!pdc.has(nk, PersistentDataType.STRING)) return Optional.empty();
        return Optional.ofNullable(pdc.get(nk, PersistentDataType.STRING));
    }

    public static void setString(ItemStack item, Plugin plugin, String key, String value) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(
            new NamespacedKey(plugin, key), PersistentDataType.STRING, value);
        item.setItemMeta(meta);
    }

    public static Optional<Integer> getInt(ItemStack item, Plugin plugin, String key) {
        if (item == null || !item.hasItemMeta()) return Optional.empty();
        ItemMeta meta = item.getItemMeta();
        NamespacedKey nk = new NamespacedKey(plugin, key);
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (!pdc.has(nk, PersistentDataType.INTEGER)) return Optional.empty();
        return Optional.ofNullable(pdc.get(nk, PersistentDataType.INTEGER));
    }

    public static void setInt(ItemStack item, Plugin plugin, String key, int value) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(
            new NamespacedKey(plugin, key), PersistentDataType.INTEGER, value);
        item.setItemMeta(meta);
    }
}
