package com.obsydian.wakedSMP.listeners;

import com.obsydian.wakedSMP.libs.Keys;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class PickListeners implements Listener {
    // Use a map to track explosion locations with timestamps
    private final Map<String, Long> explosionLocations = new ConcurrentHashMap<>();
    private static final long EXPLOSION_TIMEOUT = 1000; // 1 second

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        // Check if the item has the OBSIDIAN_PICKAXE key
        if (item.getItemMeta() == null ||
                !item.getItemMeta().getPersistentDataContainer().has(Keys.OBSIDIAN_PICKAXE, PersistentDataType.BOOLEAN)) {
            return;
        }

        Block block = event.getBlock();
        Location loc = block.getLocation();

        // Register this explosion location
        String locationKey = getLocationKey(loc);
        explosionLocations.put(locationKey, System.currentTimeMillis());

        // Clean up old explosions
        cleanupOldExplosions();

        // Create the explosion
        block.getWorld().createExplosion(loc.getX(), loc.getY(), loc.getZ(), 2.0f, true);
        block.getLocation().getWorld().playSound(block.getLocation(), Sound.ENTITY_IRON_GOLEM_REPAIR, 1.1f, 1.0f);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        // Check if the damaged entity is a player
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getEntity();

        // Check if damage is from BLOCK explosion (world.createExplosion creates block explosions)
        if (event.getCause() != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) {
            return;
        }

        // Check if this damage is from one of our tracked explosions
        if (isCustomExplosion(player.getLocation())) {
            // Cancel the damage
            event.setCancelled(true);

            // Optional: Send message to player
            player.sendMessage("You were protected from a custom explosion!");
        }
    }

    private String getLocationKey(Location loc) {
        return loc.getWorld().getName() + ":" +
                (int)loc.getX() + ":" +
                (int)loc.getY() + ":" +
                (int)loc.getZ();
    }

    private boolean isCustomExplosion(Location playerLocation) {
        long currentTime = System.currentTimeMillis();

        // Check if player is near any recent explosion
        for (Map.Entry<String, Long> entry : explosionLocations.entrySet()) {
            long explosionTime = entry.getValue();

            // Skip if explosion is too old
            if (currentTime - explosionTime > EXPLOSION_TIMEOUT) {
                continue;
            }

            // Parse location from key
            String[] parts = entry.getKey().split(":");
            if (parts.length == 4 && parts[0].equals(playerLocation.getWorld().getName())) {
                int expX = Integer.parseInt(parts[1]);
                int expY = Integer.parseInt(parts[2]);
                int expZ = Integer.parseInt(parts[3]);

                // Check if player is within explosion radius (adjust as needed)
                double distance = playerLocation.distance(new Location(
                        playerLocation.getWorld(), expX, expY, expZ));

                if (distance <= 10) { // Within explosion radius
                    return true;
                }
            }
        }

        return false;
    }

    private void cleanupOldExplosions() {
        long currentTime = System.currentTimeMillis();
        explosionLocations.entrySet().removeIf(entry ->
                currentTime - entry.getValue() > EXPLOSION_TIMEOUT);
    }
}