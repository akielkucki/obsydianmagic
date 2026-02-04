// Cooldowns.java
package com.obsydian.gungens.libs;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class Cooldowns {
    private Cooldowns() {}

    public static void markUsed(ItemStack item, long delayMs, NamespacedKey key) {
        if (item == null) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().set(key, PersistentDataType.LONG,
                System.currentTimeMillis() + delayMs);
        item.setItemMeta(meta);
    }

    public static boolean canUse(ItemStack item, NamespacedKey key) {
        if (item == null) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return true;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        Long readyAt = pdc.get(key, PersistentDataType.LONG);
        long now = System.currentTimeMillis();
        if (readyAt == null || now >= readyAt) {
            if (readyAt != null) { pdc.remove(key); item.setItemMeta(meta); }
            return true;
        }
        return false;
    }

    public static long remainingMs(ItemStack item, NamespacedKey key) {
        if (item == null) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        Long readyAt = meta.getPersistentDataContainer().get(key, PersistentDataType.LONG);
        long now = System.currentTimeMillis();
        return readyAt == null ? 0 : Math.max(0, readyAt - now);
    }
}
