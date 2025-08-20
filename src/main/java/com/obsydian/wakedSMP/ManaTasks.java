package com.obsydian.wakedSMP;

import com.obsydian.wakedSMP.libs.Keys;
import com.obsydian.wakedSMP.listeners.SwordListeners;
import com.obsydian.wakedSMP.mana.ManaUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class ManaTasks implements Runnable {


    private long lastDisplayUpdate = 0;

    @Override
    public void run() {
        long currentTime = System.currentTimeMillis();

        // Clean up disconnected players first
        ManaUtils.cleanupDisconnectedPlayers();

        // Process mana regeneration
        Iterator<Map.Entry<UUID, Long>> iterator = ManaUtils.lastHitTimes.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            UUID playerId = entry.getKey();
            long lastHitTime = entry.getValue();

            Player player = WakedSMP.instance.getServer().getPlayer(playerId);

            // Remove entry if player is offline
            if (player == null) {
                iterator.remove();
                ManaUtils.mana.remove(playerId);
                continue;
            }

            // Only process players with obsidian sword
            if (!hasManaItem(player)) {
                continue;
            }

            int currentMana = ManaUtils.mana.getOrDefault(playerId, ManaUtils.MAX_MANA);

            // Regenerate mana if enough time has passed and not at max
            if (currentTime - lastHitTime > ManaUtils.REGEN_DELAY && currentMana < ManaUtils.MAX_MANA) {
                int newMana = Math.min(ManaUtils.MAX_MANA, currentMana + ManaUtils.MANA_REGEN_AMOUNT);
                ManaUtils.mana.put(playerId, newMana);

                // Show regeneration effect
                ManaUtils.showManaRegeneration(player, newMana);
            }

            // Show periodic mana display (less frequent than regeneration)
            else if (currentTime - lastDisplayUpdate > ManaUtils.DISPLAY_INTERVAL) {
                ManaUtils.showManaDisplay(player, currentMana, false);
            }
        }

        // Update display timer
        if (currentTime - lastDisplayUpdate > ManaUtils.DISPLAY_INTERVAL) {
            lastDisplayUpdate = currentTime;
        }
    }



    private boolean hasManaItem(Player player) {
        if (!player.getInventory().getItemInMainHand().hasItemMeta()) return false;
        if (player.getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(Keys.GOLD_STAFF, org.bukkit.persistence.PersistentDataType.BOOLEAN)) return true;
        return player.getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(Keys.OBSIDIAN_SWORD, org.bukkit.persistence.PersistentDataType.BOOLEAN);
    }


}