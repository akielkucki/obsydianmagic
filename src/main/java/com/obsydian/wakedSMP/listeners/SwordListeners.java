package com.obsydian.wakedSMP.listeners;

import com.obsydian.wakedSMP.WakedSMP;
import com.obsydian.wakedSMP.ManaTasks;
import com.obsydian.wakedSMP.libs.Keys;
import com.obsydian.wakedSMP.mana.ManaUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SwordListeners implements Listener {
    // Mana system constants
    private static final int MAX_MANA = 100;
    private static final int FIRE_COLUMN_COST = 25;
    private static final int WIND_CHARGE_COST = 35;
    private static final long ABILITY_COOLDOWN = 800; // 0.8 seconds

    // Public maps for ManaTasks access


    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        LivingEntity entity = event.getEntity() instanceof LivingEntity ? (LivingEntity) event.getEntity() : null;
        if (!(event.getDamager() instanceof Player damager)) return;
        if (entity == null) return;

        if (damager.getInventory().getItemInMainHand().getPersistentDataContainer().has(Keys.OBSIDIAN_SWORD, PersistentDataType.BOOLEAN)) {
            createFlameCirculation(entity);
            entity.setFireTicks(300);
            entity.setVelocity(damager.getEyeLocation().getDirection().multiply(1.5).normalize());
            entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_BLAZE_HURT, 1.0f, 1.0f);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getPlayer().getInventory().getItemInMainHand().getPersistentDataContainer().has(Keys.OBSIDIAN_SWORD, PersistentDataType.BOOLEAN))
            return;

        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        // Initialize mana if not present
        ManaUtils.mana.putIfAbsent(playerId, MAX_MANA);

        if (event.getAction() == Action.LEFT_CLICK_AIR) {
            if (canUseAbility(player, FIRE_COLUMN_COST)) {
                useMana(player, FIRE_COLUMN_COST);
                createFireColumn(player);
                ManaUtils.showManaUsage(player, FIRE_COLUMN_COST);
            } else {
                ManaUtils.showInsufficientMana(player, FIRE_COLUMN_COST);
            }
            event.setCancelled(true);

        } else if (event.getAction().toString().contains("RIGHT_CLICK")) {
            if (canUseAbility(player, WIND_CHARGE_COST)) {
                useMana(player, WIND_CHARGE_COST);
                createWindCharge(player);
                ManaUtils.showManaUsage(player, WIND_CHARGE_COST);
            } else {
                ManaUtils.showInsufficientMana(player, WIND_CHARGE_COST);
            }
            event.setCancelled(true);
        }
    }

    private boolean canUseAbility(Player player, int cost) {
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();

        // Check mana
        int currentMana = ManaUtils.mana.getOrDefault(playerId, MAX_MANA);
        if (currentMana < cost) {
            return false;
        }

        // Check cooldown
        Long lastUse = ManaUtils.lastHitTimes.get(playerId);
        if (lastUse != null && (currentTime - lastUse) < ABILITY_COOLDOWN) {
            return false;
        }

        return true;
    }

    private void useMana(Player player, int cost) {
        UUID playerId = player.getUniqueId();
        long currentTime = System.currentTimeMillis();

        // Subtract mana
        ManaUtils.mana.compute(playerId, (uuid, currentMana) -> {
            if (currentMana == null) currentMana = MAX_MANA;
            return Math.max(0, currentMana - cost);
        });

        // Update last hit time
        ManaUtils.lastHitTimes.put(playerId, currentTime);
    }

    private void createWindCharge(Player player) {
        // Launch player upward
        player.setVelocity(player.getVelocity().clone().add(new Vector(0, 1.5, 0)).multiply(1.5).normalize());

        // Create wind charge after delay
        Bukkit.getScheduler().runTaskLater(WakedSMP.instance, () -> {
            BreezeWindCharge wc = (BreezeWindCharge) player.getWorld().spawnEntity(
                    player.getLocation().clone().subtract(0, 0.8, 0),
                    EntityType.BREEZE_WIND_CHARGE
            );
            wc.setYield(4);
            wc.explode();

            // Play explosion sound
            player.getWorld().playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.2f);
        }, 4L);

        // Play initial wind sound
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BREEZE_SHOOT, 1.0f, 0.8f);
    }

    private void createFlameCirculation(LivingEntity entity) {
        var cos = Math.cos(entity.getLocation().getYaw() * Math.PI / 180.0);
        var sin = Math.sin(entity.getLocation().getYaw() * Math.PI / 180.0);
        entity.getWorld().spawnParticle(
                Particle.FLAME,
                entity.getLocation().add(cos * 0.5, 1, sin * 0.5),
                10,
                cos, 1, sin,
                0.0
        );
    }

    private void createFireColumn(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.0f);

        Vector direction = player.getEyeLocation().getDirection();
        direction.normalize();

        Location startLocation = player.getLocation().add(0, 0.6, 0);

        for (int i = 1; i <= 8; i++) {
            Location fireLocation = startLocation.clone().add(direction.clone().multiply(i));

            // Create fire particles
            fireLocation.getWorld().spawnParticle(
                    Particle.FLAME,
                    fireLocation.add(0, 1, 0),
                    5,
                    0.4, 0.6, 0.4,
                    0.08
            );

            // Create smoke particles
            fireLocation.getWorld().spawnParticle(
                    Particle.SMOKE,
                    fireLocation.add(0, 1.5, 0),
                    8,
                    0.3, 0.3, 0.3,
                    0.02
            );

            // Add some lava particles for extra effect
            fireLocation.getWorld().spawnParticle(
                    Particle.LAVA,
                    fireLocation,
                    2,
                    0.2, 0.2, 0.2,
                    0.0
            );

            // Damage entities at this location
            for (Entity entity : fireLocation.getWorld().getNearbyEntities(fireLocation, 1.2, 2, 1.2)) {
                if (entity instanceof LivingEntity livingEntity && entity != player) {
                    livingEntity.setFireTicks(120); // 6 seconds of fire
                    livingEntity.damage(4.5, player);
                    createFlameCirculation(livingEntity);
                    entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_GENERIC_BURN, 0.8f, 1.2f);
                }
            }
        }

        // Play additional sound effects
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_FIRE_AMBIENT, 1.5f, 0.8f);
    }


}